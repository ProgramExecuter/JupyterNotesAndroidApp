package com.amitsinghrana.dsarevisionnotes.presentation.components

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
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
import io.noties.markwon.MarkwonConfiguration
import io.noties.markwon.core.MarkwonTheme
import io.noties.markwon.html.HtmlPlugin
import io.noties.markwon.image.coil.CoilImagesPlugin
import io.noties.markwon.syntax.SyntaxHighlight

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
    val codePalette = remember { CodeHighlightPalette.default() }
    val renderedMarkdown = remember(markdown) { markdown.normalizeNotebookMarkdown() }
    val markwon = remember(context, textColor, linkColor, codeBackgroundColor, codeTextColor, codePalette) {
        Markwon.builder(context)
            .usePlugin(object : AbstractMarkwonPlugin() {
                override fun configureTheme(builder: MarkwonTheme.Builder) {
                    builder
                        .linkColor(linkColor)
                        .codeBlockBackgroundColor(codeBackgroundColor)
                        .codeBlockTextColor(codeTextColor)
                        .codeTextColor(codeTextColor)
                        .codeTypeface(Typeface.MONOSPACE)
                        .codeBlockTypeface(Typeface.MONOSPACE)
                        .codeBlockTextSize(context.spToPx(13f))
                        .codeTextSize(context.spToPx(13f))
                        .codeBlockMargin(context.dpToPx(8f))
                        .blockMargin(context.dpToPx(18f))
                }

                override fun configureConfiguration(builder: MarkwonConfiguration.Builder) {
                    builder.syntaxHighlight(CodeSyntaxHighlight(codePalette))
                }
            })
            .usePlugin(CoilImagesPlugin.create(context))
            .usePlugin(HtmlPlugin.create())
            .build()
    }

    AndroidView(
        modifier = modifier,
        factory = {
            MarkdownTextView(it).apply {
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
            val displayMarkdown = renderedMarkdown.ifBlank { "_Empty note_" }
            val renderKey = "$textColor:$linkColor:$codeBackgroundColor:$codeTextColor:$displayMarkdown"

            if (textView.lastTextColor != textColor) {
                textView.setTextColor(textColor)
                textView.lastTextColor = textColor
            }
            if (textView.lastRenderKey != renderKey) {
                markwon.setMarkdown(textView, displayMarkdown)
                textView.lastRenderKey = renderKey
            }
        }
    )
}

private class MarkdownTextView(context: Context) : TextView(context) {
    var lastRenderKey: String? = null
    var lastTextColor: Int? = null
}

private fun String.normalizeNotebookMarkdown(): String {
    val lines = replace("\r\n", "\n")
        .replace('\r', '\n')
        .normalizeHtmlCodeBlocks()
        .lines()
    val normalized = mutableListOf<String>()
    var insideFence = false
    var insideSingleQuoteFence = false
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
        val trimmedStart = line.trimStart()
        val isBacktickFence = trimmedStart.startsWith("```")
        val isSingleQuoteFence = trimmedStart.startsWith("'''")

        if (isBacktickFence || isSingleQuoteFence) {
            if (insideFence || insideSingleQuoteFence) {
                flushCodeBuffer()
                normalized += "```"
            } else {
                val fenceInfo = if (isSingleQuoteFence) {
                    trimmedStart.removePrefix("'''").trim()
                } else {
                    trimmedStart.removePrefix("```").trim()
                }
                normalized += "```${fenceInfo.ifBlank { "cpp" }}"
            }

            if (isSingleQuoteFence) {
                insideSingleQuoteFence = !insideSingleQuoteFence
            } else {
                insideFence = !insideFence
            }
        } else if (insideFence || insideSingleQuoteFence) {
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

private fun String.normalizeHtmlCodeBlocks(): String =
    PreCodeRegex?.replace(this) { match ->
        match.toMarkdownCodeBlock()
    }?.let { markdown ->
        CodeRegex?.replace(markdown) { match ->
            val code = match.groups[2]?.value ?: return@replace match.value
            if ('\n' in code) match.toMarkdownCodeBlock() else match.value
        }
    } ?: this

private fun MatchResult.toMarkdownCodeBlock(): String {
    val language = groups[1]?.value
        ?.removePrefix("language-")
        ?.removePrefix("lang-")
        ?.ifBlank { null }
        ?: "cpp"
    val code = groups[2]?.value
        ?.decodeBasicHtmlEntities()
        ?: return value

    return "```$language\n$code\n```"
}

private fun String.decodeBasicHtmlEntities(): String =
    replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")

private val PreCodeRegex = safeRegex(
    pattern = """(?is)<pre>\s*<code(?:\s+class=["']?([^"'>\s]+)["']?)?\s*>([\s\S]*?)</code>\s*</pre>"""
)

private val CodeRegex = safeRegex(
    pattern = """(?is)<code(?:\s+class=["']?([^"'>\s]+)["']?)?\s*>([\s\S]*?)</code>"""
)

private fun android.content.Context.dpToPx(value: Float): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics).toInt()

private fun android.content.Context.spToPx(value: Float): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics).toInt()

private data class CodeHighlightPalette(
    val keyword: Int,
    val type: Int,
    val string: Int,
    val number: Int,
    val comment: Int,
    val function: Int,
    val preprocessor: Int
) {
    companion object {
        fun default(): CodeHighlightPalette = CodeHighlightPalette(
            keyword = Color.rgb(197, 134, 192),
            type = Color.rgb(78, 201, 176),
            string = Color.rgb(206, 145, 120),
            number = Color.rgb(181, 206, 168),
            comment = Color.rgb(106, 153, 85),
            function = Color.rgb(220, 220, 170),
            preprocessor = Color.rgb(155, 155, 155)
        )
    }
}

private class CodeSyntaxHighlight(
    private val palette: CodeHighlightPalette
) : SyntaxHighlight {

    override fun highlight(info: String?, code: String): CharSequence {
        val builder = SpannableStringBuilder(code)
        if (code.length > MaxHighlightedCodeLength) return builder

        runCatching {
            when (info.normalizedLanguage()) {
                "python" -> builder.highlightPython()
                "shell" -> builder.highlightShell()
                else -> builder.highlightCpp()
            }
        }

        return builder
    }

    private fun String?.normalizedLanguage(): String =
        this
            ?.substringBefore(' ')
            ?.lowercase()
            ?.trim()
            ?.let { language ->
                when (language) {
                    "py", "python3" -> "python"
                    "bash", "sh", "shell", "zsh", "ps1", "powershell" -> "shell"
                    else -> "cpp"
                }
            }
            ?: "cpp"

    private fun SpannableStringBuilder.highlightCpp() {
        color(CppPreprocessorRegex, palette.preprocessor, bold = true)
        color(CppTypesRegex, palette.type)
        color(CppKeywordsRegex, palette.keyword, bold = true)
        color(CppFunctionsRegex, palette.function)
        color(NumberRegex, palette.number)
        color(CppStringsRegex, palette.string)
        color(CppCommentsRegex, palette.comment)
    }

    private fun SpannableStringBuilder.highlightPython() {
        color(PythonDecoratorsRegex, palette.preprocessor)
        color(PythonKeywordsRegex, palette.keyword, bold = true)
        color(PythonBuiltinsRegex, palette.type)
        color(PythonFunctionsRegex, palette.function)
        color(NumberRegex, palette.number)
        color(PythonStringsRegex, palette.string)
        color(PythonCommentsRegex, palette.comment)
    }

    private fun SpannableStringBuilder.highlightShell() {
        color(ShellVariablesRegex, palette.type)
        color(ShellKeywordsRegex, palette.keyword, bold = true)
        color(ShellCommandsRegex, palette.function)
        color(NumberRegex, palette.number)
        color(ShellStringsRegex, palette.string)
        color(ShellCommentsRegex, palette.comment)
    }

    private fun SpannableStringBuilder.color(regex: Regex?, color: Int, bold: Boolean = false) {
        if (regex == null) return

        regex.findAll(this).forEach { match ->
            setSpan(
                ForegroundColorSpan(color),
                match.range.first,
                match.range.last + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            if (bold) {
                setSpan(
                    StyleSpan(Typeface.BOLD),
                    match.range.first,
                    match.range.last + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
    }
}

private const val MaxHighlightedCodeLength = 20_000

private fun safeRegex(pattern: String): Regex? =
    runCatching { Regex(pattern) }.getOrNull()

private val NumberRegex = safeRegex("""\b(?:0x[\da-fA-F]+|\d+(?:\.\d+)?)\b""")
private val CppPreprocessorRegex = safeRegex("""(?m)^\s*#\s*\w+.*$""")
private val CppCommentsRegex = safeRegex("""(?m)//.*$|/\*[^*]*(?:\*(?!/)[^*]*)*\*/""")
private val CppStringsRegex = safeRegex(""""(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'""")
private val CppFunctionsRegex = safeRegex("""\b[A-Za-z_]\w*(?=\s*\()""")
private val CppTypesRegex = safeRegex(
    """\b(?:auto|bool|char|deque|double|float|int|long|map|pair|priority_queue|queue|set|short|size_t|stack|string|unordered_map|unordered_set|vector|void)\b"""
)
private val CppKeywordsRegex = safeRegex(
    """\b(?:break|case|catch|class|const|constexpr|continue|default|delete|do|else|enum|explicit|extern|false|for|friend|if|inline|namespace|new|nullptr|private|protected|public|return|sizeof|static|struct|switch|template|this|throw|true|try|typedef|typename|using|virtual|while)\b"""
)
private val PythonCommentsRegex = safeRegex("""(?m)#.*$""")
private val PythonStringsRegex = safeRegex("\"\"\"[\\s\\S]*?\"\"\"|'''[\\s\\S]*?'''|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'")
private val PythonFunctionsRegex = safeRegex("""\b[A-Za-z_]\w*(?=\s*\()""")
private val PythonDecoratorsRegex = safeRegex("""(?m)^\s*@\w+(?:\.\w+)*""")
private val PythonBuiltinsRegex = safeRegex("""\b(?:dict|enumerate|float|int|len|list|map|max|min|print|range|set|str|sum|tuple)\b""")
private val PythonKeywordsRegex = safeRegex(
    """\b(?:and|as|assert|async|await|break|class|continue|def|del|elif|else|except|False|finally|for|from|global|if|import|in|is|lambda|None|nonlocal|not|or|pass|raise|return|True|try|while|with|yield)\b"""
)
private val ShellCommentsRegex = safeRegex("""(?m)#.*$""")
private val ShellStringsRegex = safeRegex("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'")
private val ShellVariablesRegex = safeRegex("""\$\{?[A-Za-z_]\w*\}?""")
private val ShellCommandsRegex = safeRegex("""(?m)^\s*[A-Za-z_][\w.-]*(?=\s|$)""")
private val ShellKeywordsRegex = safeRegex(
    """\b(?:case|do|done|elif|else|esac|fi|for|function|if|in|then|until|while)\b"""
)
