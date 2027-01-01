package com.astronex.app.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.ui.theme.FontInter
import com.astronex.app.ui.theme.MysticGold

private sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Bullet(val text: String) : MarkdownBlock
    data class Numbered(val marker: String, val text: String) : MarkdownBlock
    data class Quote(val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MarkdownBlock
    data object Divider : MarkdownBlock
    data object Blank : MarkdownBlock
}

private val NUMBERED_ITEM_REGEX = Regex("^(\\d+[.)])\\s+(.+)$")
private val TABLE_SEPARATOR_CELL_REGEX = Regex("^:?-{2,}:?$")

private fun isTableRow(line: String): Boolean {
    val t = line.trim()
    return t.startsWith("|") && t.count { it == '|' } >= 2
}

private fun parseTableCells(line: String): List<String> {
    return line.trim()
        .removePrefix("|")
        .removeSuffix("|")
        .split("|")
        .map { it.trim() }
}

private fun isTableSeparatorRow(line: String): Boolean {
    if (!isTableRow(line)) return false
    val cells = parseTableCells(line)
    return cells.isNotEmpty() && cells.all { cell ->
        cell.isNotEmpty() && TABLE_SEPARATOR_CELL_REGEX.matches(cell)
    }
}

private fun parseMarkdownBlocks(text: String): List<MarkdownBlock> {
    val lines = text.lines()
    val blocks = mutableListOf<MarkdownBlock>()
    var i = 0
    while (i < lines.size) {
        val raw = lines[i]
        val trimmed = raw.trim()
        when {
            trimmed.isEmpty() -> {
                if (blocks.lastOrNull() !is MarkdownBlock.Blank) {
                    blocks.add(MarkdownBlock.Blank)
                }
                i++
            }
            trimmed == "---" || trimmed == "***" -> {
                blocks.add(MarkdownBlock.Divider)
                i++
            }
            isTableRow(trimmed) -> {
                val tableRows = mutableListOf<List<String>>()
                while (i < lines.size && isTableRow(lines[i])) {
                    val rowLine = lines[i].trim()
                    if (!isTableSeparatorRow(rowLine)) {
                        tableRows.add(parseTableCells(rowLine))
                    }
                    i++
                }
                if (tableRows.isNotEmpty()) {
                    val colCount = tableRows.maxOf { it.size }.coerceAtLeast(1)
                    val headers = tableRows.first().let { row ->
                        List(colCount) { idx -> row.getOrElse(idx) { "" } }
                    }
                    val bodyRows = tableRows.drop(1).map { row ->
                        List(colCount) { idx -> row.getOrElse(idx) { "" } }
                    }
                    blocks.add(MarkdownBlock.Table(headers = headers, rows = bodyRows))
                }
            }
            trimmed.startsWith("#### ") -> {
                blocks.add(MarkdownBlock.Heading(4, trimmed.removePrefix("#### ")))
                i++
            }
            trimmed.startsWith("### ") -> {
                blocks.add(MarkdownBlock.Heading(3, trimmed.removePrefix("### ")))
                i++
            }
            trimmed.startsWith("## ") -> {
                blocks.add(MarkdownBlock.Heading(2, trimmed.removePrefix("## ")))
                i++
            }
            trimmed.startsWith("# ") -> {
                blocks.add(MarkdownBlock.Heading(1, trimmed.removePrefix("# ")))
                i++
            }
            trimmed.startsWith("> ") -> {
                blocks.add(MarkdownBlock.Quote(trimmed.removePrefix("> ")))
                i++
            }
            trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ") -> {
                blocks.add(MarkdownBlock.Bullet(trimmed.drop(2)))
                i++
            }
            NUMBERED_ITEM_REGEX.matches(trimmed) -> {
                val match = NUMBERED_ITEM_REGEX.find(trimmed)!!
                blocks.add(MarkdownBlock.Numbered(match.groupValues[1], match.groupValues[2]))
                i++
            }
            else -> {
                blocks.add(MarkdownBlock.Paragraph(trimmed))
                i++
            }
        }
    }
    return blocks
}

private fun parseInlineMarkdown(
    input: String,
    accentColor: Color
): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < input.length) {
            when {
                input.startsWith("**", i) -> {
                    val end = input.indexOf("**", i + 2)
                    if (end != -1) {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color.White))
                        append(input.substring(i + 2, end))
                        pop()
                        i = end + 2
                    } else {
                        append("**")
                        i += 2
                    }
                }
                input[i] == '`' -> {
                    val end = input.indexOf('`', i + 1)
                    if (end != -1 && end > i + 1) {
                        pushStyle(
                            SpanStyle(
                                fontFamily = FontInter,
                                color = accentColor,
                                background = Color(0xFF1F2433)
                            )
                        )
                        append(input.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append('`')
                        i += 1
                    }
                }
                input[i] == '*' -> {
                    val end = input.indexOf('*', i + 1)
                    if (end != -1 && end > i + 1) {
                        pushStyle(SpanStyle(fontStyle = FontStyle.Italic, color = Color(0xFFE2E8F0)))
                        append(input.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append('*')
                        i += 1
                    }
                }
                else -> {
                    append(input[i])
                    i += 1
                }
            }
        }
    }
}

@Composable
fun AstroMarkdownText(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    bodyFontSize: TextUnit = 16.sp,
    bodyLineHeight: TextUnit = 23.sp
) {
    val blocks = remember(text) { parseMarkdownBlocks(text) }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Blank -> Spacer(modifier = Modifier.height(4.dp))
                is MarkdownBlock.Divider -> HorizontalDivider(
                    color = Color.White.copy(alpha = 0.1f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                is MarkdownBlock.Heading -> {
                    val color = if (block.level <= 2) accentColor else MysticGold
                    val size = when (block.level) {
                        1 -> 24.sp
                        2 -> 20.sp
                        else -> 18.sp
                    }
                    Text(
                        text = parseInlineMarkdown(block.text, accentColor),
                        color = color,
                        fontSize = size,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontInter,
                        lineHeight = (size.value + 7f).sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                is MarkdownBlock.Bullet -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            color = accentColor,
                            fontSize = bodyFontSize,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = parseInlineMarkdown(block.text, accentColor),
                            color = Color(0xFFF1F5F9),
                            fontSize = bodyFontSize,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = bodyLineHeight,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
                is MarkdownBlock.Numbered -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = block.marker,
                            color = accentColor,
                            fontSize = bodyFontSize,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = parseInlineMarkdown(block.text, accentColor),
                            color = Color(0xFFF1F5F9),
                            fontSize = bodyFontSize,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = bodyLineHeight,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }
                is MarkdownBlock.Quote -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF111420))
                            .padding(end = 10.dp, top = 6.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(accentColor)
                        )
                        Text(
                            text = parseInlineMarkdown(block.text, accentColor),
                            color = Color(0xFFCBD5E1),
                            fontSize = bodyFontSize,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = bodyLineHeight
                        )
                    }
                }
                is MarkdownBlock.Table -> {
                    MarkdownTableBlock(
                        headers = block.headers,
                        rows = block.rows,
                        accentColor = accentColor
                    )
                }
                is MarkdownBlock.Paragraph -> {
                    Text(
                        text = parseInlineMarkdown(block.text, accentColor),
                        color = Color(0xFFF1F5F9),
                        fontSize = bodyFontSize,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = bodyLineHeight
                    )
                }
            }
        }
    }
}

@Composable
private fun MarkdownTableBlock(
    headers: List<String>,
    rows: List<List<String>>,
    accentColor: Color
) {
    val colWidths = remember(headers, rows) {
        headers.indices.map { col ->
            val maxLen = maxOf(
                headers[col].length,
                rows.maxOfOrNull { it.getOrNull(col)?.length ?: 0 } ?: 0
            )
            (maxLen * 7.5f + 22f).coerceIn(84f, 176f).dp
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0E111A))
            .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
    ) {
        Row(
            modifier = Modifier
                .background(accentColor.copy(alpha = 0.14f))
                .padding(vertical = 7.dp, horizontal = 8.dp)
        ) {
            headers.forEachIndexed { idx, cell ->
                Text(
                    text = parseInlineMarkdown(cell, accentColor),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .width(colWidths[idx])
                        .padding(horizontal = 4.dp)
                )
            }
        }
        rows.forEachIndexed { rowIdx, row ->
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Row(
                modifier = Modifier
                    .background(if (rowIdx % 2 == 1) Color(0xFF131724) else Color.Transparent)
                    .padding(vertical = 6.dp, horizontal = 8.dp)
            ) {
                row.forEachIndexed { idx, cell ->
                    Text(
                        text = parseInlineMarkdown(cell, accentColor),
                        color = Color(0xFFE2E8F0),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 19.sp,
                        modifier = Modifier
                            .width(colWidths[idx])
                            .padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }
}
