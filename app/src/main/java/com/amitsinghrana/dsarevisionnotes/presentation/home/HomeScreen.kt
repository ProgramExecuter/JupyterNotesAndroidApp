package com.amitsinghrana.dsarevisionnotes.presentation.home

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amitsinghrana.dsarevisionnotes.domain.model.Note
import com.amitsinghrana.dsarevisionnotes.presentation.components.MarkdownText
import com.google.accompanist.placeholder.PlaceholderHighlight
import com.google.accompanist.placeholder.material.placeholder
import com.google.accompanist.placeholder.material.shimmer
import kotlinx.coroutines.launch

object HomeScreen {
    @Composable
    fun RowScope.TopBarActions(viewModel: HomeViewModel) {
        val state by viewModel.uiState.collectAsStateWithLifecycle()

        TagSelector(
            tags = state.tags,
            selectedTag = state.selectedTag,
            onTagSelected = viewModel::selectTag,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = viewModel::refresh) {
            Icon(Icons.Outlined.Refresh, contentDescription = "Refresh notes")
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
    @Composable
    fun Content(viewModel: HomeViewModel) {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(state.errorMessage) {
            state.errorMessage?.let { snackbarHostState.showSnackbar(it) }
        }

        LaunchedEffect(state.tagErrorMessage) {
            state.tagErrorMessage?.let { snackbarHostState.showSnackbar("Tags unavailable: $it") }
        }

        Box(Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    when {
                        state.isLoading -> LoadingNotes()
                        state.notes.isEmpty() -> EmptyNotes(
                            message = state.errorMessage ?: "No notes found for this tag.",
                            onRetry = viewModel::refresh
                        )

                        else -> {
                            val pagerState = rememberPagerState(pageCount = { state.notes.size })
                            val scope = rememberCoroutineScope()

                            HorizontalPager(
                                state = pagerState,
                                key = { state.notes[it].id },
                                pageSpacing = 8.dp,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                NoteReader(
                                    note = state.notes[page],
                                    pageLabel = "${page + 1}/${state.notes.size}",
                                    onNext = {
                                        scope.launch {
                                            val nextPage = (pagerState.currentPage + 1) % state.notes.size
                                            pagerState.animateScrollToPage(nextPage)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun TagSelector(
    tags: List<String>,
    selectedTag: String,
    onTagSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier
                .height(36.dp)
                .widthIn(max = 160.dp)
        ) {
            Text(
                text = selectedTag,
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            tags.forEach { tag ->
                DropdownMenuItem(
                    text = { Text(tag) },
                    onClick = {
                        expanded = false
                        onTagSelected(tag)
                    }
                )
            }
        }
    }
}

@Composable
private fun NoteReader(
    note: Note,
    pageLabel: String,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(onClick = {}, label = { Text(note.tag) })
                Spacer(Modifier.weight(1f))
                Text(
                    text = pageLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                MarkdownText(markdown = note.content)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    clipboard.setText(AnnotatedString(note.content))
                }) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy note")
                }
                IconButton(onClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "${note.tag}\n\n${note.content}")
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share note"))
                }) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share note")
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = onNext) {
                    Text("Next")
                }
            }
        }
    }
}

@Composable
private fun LoadingNotes() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(8) { index ->
            Spacer(
                modifier = Modifier
                    .fillMaxWidth(if (index % 4 == 0) 0.6f else 1f)
                    .height(if (index == 0) 28.dp else 18.dp)
                    .placeholder(
                        visible = true,
                        highlight = PlaceholderHighlight.shimmer()
                    )
            )
        }
    }
}

@Composable
private fun EmptyNotes(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
