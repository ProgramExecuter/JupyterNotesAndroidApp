package com.amitsinghrana.dsarevisionnotes.presentation.components

import android.graphics.Typeface
import android.text.Layout
import android.text.method.LinkMovementMethod
import android.util.TypedValue
import android.widget.TextView
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import io.noties.markwon.AbstractMarkwonPlugin
import io.noties.markwon.Markwon
import io.noties.markwon.core.MarkwonTheme
import io.noties.markwon.html.HtmlPlugin

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val linkColor = MaterialTheme.colorScheme.primary.toArgb()
    val codeBackgroundColor = MaterialTheme.colorScheme.surfaceContainer.toArgb()
    val codeTextColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val renderedMarkdown = remember(markdown) { markdown.normalizeNotebookMarkdown() }
    val markwon = remember(context, textColor, linkColor, codeBackgroundColor, codeTextColor) {
        Markwon.builder(context)
            .usePlugin(object : AbstractMarkwonPlugin() {
                override fun configureTheme(builder: MarkwonTheme.Builder) {
                    builder
                        .linkColor(linkColor)
                        .codeBlockBackgroundColor(codeBackgroundColor)
                        .codeBlockTextColor(codeTextColor)
                        .codeTextColor(codeTextColor)
                        .codeBlockTextSize(context.spToPx(13f))
                        .codeTextSize(context.spToPx(13f))
                        .codeBlockMargin(context.dpToPx(8f))
                        .blockMargin(context.dpToPx(18f))
                }
            })
            .usePlugin(HtmlPlugin.create())
            .build()
    }

    AndroidView(
        modifier = modifier,
        factory = {
            TextView(it).apply {
                setTextColor(textColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                includeFontPadding = false
                setLineSpacing(context.dpToPx(3f).toFloat(), 1.08f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                movementMethod = LinkMovementMethod.getInstance()
                breakStrategy = Layout.BREAK_STRATEGY_SIMPLE
                hyphenationFrequency = Layout.HYPHENATION_FREQUENCY_NONE
            }
        },
        update = { textView ->
            textView.setTextColor(textColor)
            markwon.setMarkdown(textView, renderedMarkdown.ifBlank { "_Empty note_" })
        }
    )
}

private fun String.normalizeNotebookMarkdown(): String {
    val lines = replace("\r\n", "\n").replace('\r', '\n').lines()
    val normalized = mutableListOf<String>()
    var insideFence = false
    val codeBuffer = mutableListOf<String>()

    fun flushCodeBuffer() {
        val minIndent = codeBuffer
            .filter { it.isNotBlank() }
            .minOfOrNull { line -> line.indexOfFirst { !it.isWhitespace() }.takeIf { it >= 0 } ?: 0 }
            ?: 0
        normalized += codeBuffer.map { line ->
            if (line.length >= minIndent) line.drop(minIndent) else line
        }
        codeBuffer.clear()
    }

    lines.forEach { line ->
        if (line.trimStart().startsWith("```")) {
            if (insideFence) {
                flushCodeBuffer()
                normalized += line.trim()
            } else {
                normalized += line.trim()
            }
            insideFence = !insideFence
        } else if (insideFence) {
            codeBuffer += line
        } else {
            normalized += line.trimEnd()
        }
    }

    if (codeBuffer.isNotEmpty()) {
        flushCodeBuffer()
    }

    return normalized.joinToString("\n").trim()
}

private fun android.content.Context.dpToPx(value: Float): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics).toInt()

private fun android.content.Context.spToPx(value: Float): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics).toInt()
