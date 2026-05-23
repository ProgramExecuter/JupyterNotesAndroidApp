package com.amitsinghrana.dsarevisionnotes.presentation.specific

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

@Composable
fun SpecificFileScreen(viewModel: SpecificFileViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SimpleDropdown(
                    label = "Tag",
                    value = state.selectedTag.ifBlank { "Tag" },
                    values = state.tags,
                    onSelected = viewModel::selectTag
                )
                SimpleDropdown(
                    label = "File",
                    value = state.selectedFile.ifBlank { "File" },
                    values = state.files,
                    onSelected = viewModel::selectFile,
                    minWidth = 180
                )
                SimpleDropdown(
                    label = "Mode",
                    value = state.mode.label,
                    values = SpecificFileMode.entries.map { it.label },
                    onSelected = { label ->
                        SpecificFileMode.entries.firstOrNull { it.label == label }
                            ?.let(viewModel::selectMode)
                    }
                )
            }

            val note = state.note
            when {
                state.isLoading && note == null -> LoadingSpecificFile()
                note == null -> EmptySpecificFile(
                    message = state.errorMessage ?: "Select a tag and file.",
                    onRetry = viewModel::retry
                )
                else -> SpecificNoteReader(
                    note = note,
                    mode = state.mode,
                    isLoading = state.isLoading,
                    onPrevious = viewModel::previous,
                    onNext = viewModel::next,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun SimpleDropdown(
    label: String,
    value: String,
    values: List<String>,
    onSelected: (String) -> Unit,
    minWidth: Int = 132
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            enabled = values.isNotEmpty(),
            modifier = Modifier
                .height(40.dp)
                .widthIn(min = minWidth.dp, max = 220.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "$label options")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            values.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        expanded = false
                        onSelected(item)
                    }
                )
            }
        }
    }
}

@Composable
private fun SpecificNoteReader(
    note: Note,
    mode: SpecificFileMode,
    isLoading: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Surface(
        modifier = modifier.fillMaxWidth(),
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
                AssistChip(onClick = {}, label = { Text(note.fileName) })
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${mode.label} | Cell ${note.cellIndex}",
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
                        putExtra(Intent.EXTRA_TEXT, "${note.tag}\n${note.fileName}\n\n${note.content}")
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share note"))
                }) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share note")
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = onPrevious, enabled = !isLoading) {
                    Text("Previous")
                }
                Button(onClick = onNext, enabled = !isLoading) {
                    Text(if (isLoading) "Loading" else "Next")
                }
            }
        }
    }
}

@Composable
private fun LoadingSpecificFile() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptySpecificFile(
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
