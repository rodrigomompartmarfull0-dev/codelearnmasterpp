package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.ExecutionResult
import com.example.model.SqlTableResult
import com.example.model.TrackType
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.EditorBackground
import com.example.ui.theme.EditorGutter
import com.example.ui.theme.EditorText
import com.example.ui.theme.HtmlAccent
import com.example.ui.theme.LinuxAccent
import com.example.ui.theme.PythonAccent
import com.example.ui.theme.SqlAccent
import com.example.ui.theme.TerminalPrompt
import com.example.ui.theme.TerminalSuccess

fun trackColor(track: TrackType): Color = when (track) {
    TrackType.PYTHON -> PythonAccent
    TrackType.LINUX -> LinuxAccent
    TrackType.HTML -> HtmlAccent
    TrackType.SQL -> SqlAccent
}

fun trackIcon(track: TrackType): ImageVector = when (track) {
    TrackType.PYTHON -> Icons.Rounded.Code
    TrackType.LINUX -> Icons.Rounded.Terminal
    TrackType.HTML -> Icons.Rounded.Web
    TrackType.SQL -> Icons.Rounded.Storage
}

@Composable
fun TrackBadge(
    track: TrackType,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val accent = trackColor(track)
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(999.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = trackIcon(track),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = track.title(lang),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
fun LanguageSelectorRow(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppLanguage.entries.forEach { lang ->
            val isSelected = lang == selected
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onSelect(lang) }
                    .testTag("lang_chip_${lang.code}"),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(999.dp),
                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    text = lang.nativeName,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private class CodeSyntaxTransformation(private val track: TrackType) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val highlighted = buildAnnotatedString {
            append(raw)
            // Base style
            addStyle(SpanStyle(color = EditorText), 0, raw.length)

            val commentColor = Color(0xFF64748B)
            val stringColor = Color(0xFFA7F3D0)
            val numberColor = Color(0xFFFBBF24)
            val keywordColor = trackColor(track)
            val tagColor = Color(0xFF38BDF8)

            // Keywords per track
            val keywordsPattern = when (track) {
                TrackType.PYTHON -> Regex("\\b(def|return|if|elif|else|for|while|in|and|or|not|True|False|None|print|len|range|sum|min|max|int|float|str|sorted|type)\\b")
                TrackType.LINUX -> Regex("\\b(pwd|ls|cd|mkdir|touch|cat|echo|grep|head|tail|wc|chmod|rm|mv|cp|whoami|uname|help)\\b")
                TrackType.HTML -> Regex("</?[a-zA-Z][a-zA-Z0-9-]*|>")
                TrackType.SQL -> Regex("(?i)\\b(SELECT|FROM|WHERE|ORDER BY|GROUP BY|INNER JOIN|LEFT JOIN|JOIN|ON|AS|COUNT|SUM|AVG|ROUND|DESC|ASC|INSERT INTO|VALUES|UPDATE|SET|DELETE|CREATE TABLE|AND|OR|LIMIT)\\b")
            }

            if (track == TrackType.HTML) {
                keywordsPattern.findAll(raw).forEach { m ->
                    addStyle(SpanStyle(color = keywordColor, fontWeight = FontWeight.SemiBold), m.range.first, m.range.last + 1)
                }
                Regex("\\b(style|class|href|type|placeholder|id)\\s*=").findAll(raw).forEach { m ->
                    addStyle(SpanStyle(color = tagColor), m.range.first, m.range.last + 1)
                }
            } else {
                keywordsPattern.findAll(raw).forEach { m ->
                    addStyle(SpanStyle(color = keywordColor, fontWeight = FontWeight.SemiBold), m.range.first, m.range.last + 1)
                }
                Regex("\\b\\d+(\\.\\d+)?\\b").findAll(raw).forEach { m ->
                    addStyle(SpanStyle(color = numberColor), m.range.first, m.range.last + 1)
                }
            }

            // Strings
            Regex("\"[^\"\\n]*\"|'[^'\\n]*'").findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = stringColor), m.range.first, m.range.last + 1)
            }

            // Comments (override strings/keywords on comment segments)
            val commentPattern = when (track) {
                TrackType.PYTHON, TrackType.LINUX -> Regex("#[^\\n]*")
                TrackType.HTML -> Regex("<!--[\\s\\S]*?-->")
                TrackType.SQL -> Regex("--[^\\n]*")
            }
            commentPattern.findAll(raw).forEach { m ->
                addStyle(SpanStyle(color = commentColor), m.range.first, m.range.last + 1)
            }
        }
        return TransformedText(highlighted, OffsetMapping.Identity)
    }
}

@Composable
fun InteractiveCodeEditor(
    code: String,
    onCodeChange: (String) -> Unit,
    track: TrackType,
    strings: AppStrings,
    isRunning: Boolean,
    onRun: () -> Unit,
    onReset: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = trackColor(track)
    var textFieldValue by remember { mutableStateOf(TextFieldValue(code, TextRange(code.length))) }
    if (textFieldValue.text != code) {
        val clampedCursor = textFieldValue.selection.end.coerceIn(0, code.length)
        textFieldValue = TextFieldValue(code, TextRange(clampedCursor))
    }

    val lineCount = maxOf(1, code.lines().size)
    val verticalEditorScroll = rememberScrollState()
    val horizontalEditorScroll = rememberScrollState()
    val syntaxTransformation = remember(track) { CodeSyntaxTransformation(track) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = EditorBackground,
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column {
            // Editor Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EditorGutter)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF10B981)))
                    }
                    Text(
                        text = "${track.badgeCode} • ${strings.codeEditorTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF94A3B8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (onReset != null) {
                    OutlinedButton(
                        onClick = onReset,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(36.dp)
                            .testTag("reset_code_button"),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = strings.resetCode,
                            tint = Color(0xFFCBD5E1),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = strings.resetCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }

            // Quick Insert Bar (inserts at current cursor position)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                track.quickSymbols.forEach { symbol ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val sel = textFieldValue.selection
                                val start = sel.min.coerceIn(0, textFieldValue.text.length)
                                val end = sel.max.coerceIn(0, textFieldValue.text.length)
                                val updated = textFieldValue.text.replaceRange(start, end, symbol)
                                val newCursor = start + symbol.length
                                textFieldValue = TextFieldValue(updated, TextRange(newCursor))
                                onCodeChange(updated)
                            },
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = symbol.trim(),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            fontFamily = CodeFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = accent
                        )
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF1E293B))

            // Scrollable Code Area with Synchronized Line Numbers
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 175.dp, max = 300.dp)
                    .verticalScroll(verticalEditorScroll)
                    .padding(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(end = 10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        for (num in 1..lineCount) {
                            Text(
                                text = num.toString(),
                                fontFamily = CodeFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = Color(0xFF475569)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(horizontalEditorScroll)
                    ) {
                        BasicTextField(
                            value = textFieldValue,
                            onValueChange = { next ->
                                textFieldValue = next
                                if (next.text != code) {
                                    onCodeChange(next.text)
                                }
                            },
                            modifier = Modifier
                                .widthIn(min = 320.dp)
                                .fillMaxWidth()
                                .testTag("code_editor_input"),
                            textStyle = TextStyle(
                                fontFamily = CodeFontFamily,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                color = EditorText
                            ),
                            visualTransformation = syntaxTransformation,
                            cursorBrush = SolidColor(accent)
                        )
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF1E293B))

            // Bottom Run Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EditorGutter)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$lineCount ln",
                    fontFamily = CodeFontFamily,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
                Button(
                    onClick = onRun,
                    enabled = !isRunning,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("run_code_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF06101D)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF06101D)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.runCode,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ExecutionOutputCard(
    result: ExecutionResult?,
    track: TrackType,
    strings: AppStrings,
    onClear: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val headerTitle = when (track) {
        TrackType.HTML -> strings.livePreviewTitle
        TrackType.SQL -> strings.sqlResultTitle
        else -> strings.outputConsoleTitle
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            when {
                result == null -> MaterialTheme.colorScheme.outlineVariant
                result.isSuccess -> TerminalSuccess.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
            }
        )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (result != null) {
                        Icon(
                            imageVector = if (result.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = if (result.isSuccess) TerminalSuccess else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (result != null && onClear != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onClear() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = strings.clearConsole,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.clearConsole,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            when {
                result == null -> {
                    Text(
                        text = strings.noOutputYet,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                track == TrackType.HTML && result.isSuccess && result.htmlPreview != null -> {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = TerminalSuccess,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "localhost:8080/preview.html",
                                fontFamily = CodeFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HtmlLivePreview(
                            html = result.htmlPreview,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                        )
                    }
                }

                track == TrackType.SQL && result.isSuccess && result.sqlTable != null -> {
                    SqlResultTableView(
                        table = result.sqlTable,
                        strings = strings,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EditorBackground)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = result.output.ifBlank { strings.queryExecutedOk },
                            fontFamily = CodeFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = if (result.isSuccess) TerminalSuccess else Color(0xFFFCA5A5)
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HtmlLivePreview(
    html: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier
            .background(Color.White)
            .testTag("html_live_webview"),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                loadDataWithBaseURL("https://localhost/", html, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("https://localhost/", html, "text/html", "UTF-8", null)
        }
    )
}

@Composable
fun SqlResultTableView(
    table: SqlTableResult,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = String.format(strings.rowsReturnedFormat, table.rows.size),
            style = MaterialTheme.typography.labelMedium,
            color = TerminalPrompt
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(vertical = 8.dp, horizontal = 10.dp)
                ) {
                    table.columns.forEach { col ->
                        Text(
                            text = col,
                            modifier = Modifier.widthIn(min = 90.dp).padding(horizontal = 6.dp),
                            fontFamily = CodeFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SqlAccent
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                table.rows.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier
                            .background(
                                if (idx % 2 == 0) MaterialTheme.colorScheme.surface
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            )
                            .padding(vertical = 7.dp, horizontal = 10.dp)
                    ) {
                        row.forEach { cell ->
                            Text(
                                text = cell,
                                modifier = Modifier.widthIn(min = 90.dp).padding(horizontal = 6.dp),
                                fontFamily = CodeFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
