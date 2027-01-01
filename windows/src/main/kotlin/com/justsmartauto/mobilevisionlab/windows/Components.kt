package com.justsmartauto.mobilevisionlab.windows

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justsmartauto.mobilevisionlab.core.KbArticle
import com.justsmartauto.mobilevisionlab.core.KbBlock
import com.justsmartauto.mobilevisionlab.core.KbSpan

/* ================= 卡片 ================= */

@Composable
fun AppCard(
    title: String? = null,
    hint: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            if (title != null) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            if (hint != null) {
                Text(
                    hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )
            }
            content()
        }
    }
}

@Composable
fun SectionCap(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
    )
}

@Composable
fun NoteBox(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 9.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
            .padding(9.dp)
    ) {
        Box(Modifier.width(2.dp).height(14.dp).background(MaterialTheme.colorScheme.primary))
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

/* ================= 结果行 ================= */

@Composable
fun ResultRow(label: String, value: String, emphasis: Boolean = false, tone: Color? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (emphasis) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = if (emphasis) MaterialTheme.typography.titleMedium.fontSize
                else MaterialTheme.typography.bodyMedium.fontSize
            ),
            color = tone ?: MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
}

/* ================= 输入行 ================= */

@Composable
fun NumField(value: String, onValueChange: (String) -> Unit, unit: String = "", width: Dp = 108.dp) {
    var focused by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(width)
                .height(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(colors.surface)
                .border(1.dp, if (focused) colors.primary else colors.outline, RoundedCornerShape(9.dp))
                .padding(horizontal = 9.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = colors.onSurface,
                    textAlign = TextAlign.End
                ),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }
            )
        }
        if (unit.isNotEmpty()) {
            Text(
                unit,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp).widthIn(min = 34.dp)
            )
        }
    }
}

@Composable
fun InputRow(
    label: String,
    unit: String = "",
    value: String,
    autoTag: String = "",
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (autoTag.isNotEmpty()) {
                Text(
                    autoTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 5.dp)
                )
            }
        }
        NumField(value, onValueChange, unit)
    }
}

@Composable
fun PairInputRow(
    label: String,
    v1: String,
    onV1: (String) -> Unit,
    v2: String,
    onV2: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        NumField(v1, onV1, width = 92.dp)
        Spacer(Modifier.width(6.dp))
        NumField(v2, onV2, width = 92.dp)
    }
}

/* ================= 下拉选择 ================= */

@Composable
fun SelectRow(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    width: Dp = 220.dp,
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Box {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Row(
                modifier = Modifier
                    .width(width)
                    .height(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.outline, RoundedCornerShape(9.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    options.getOrElse(selectedIndex) { "" },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text("▾", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { index, text ->
                DropdownMenuItem(
                    text = { Text(text, style = MaterialTheme.typography.bodySmall) },
                    onClick = {
                        expanded = false
                        onSelect(index)
                    }
                )
            }
        }
    }
}

/* ================= 分段控件 ================= */

@Composable
fun SegTabs(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, text ->
            val on = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (on) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/* ================= 选择胶囊 ================= */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChoiceChips(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (key, label) ->
            val on = key == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surface
                    )
                    .border(
                        1.dp,
                        if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(999.dp)
                    )
                    .clickable { onSelect(key) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/* ================= 图片插图 ================= */

@Composable
fun FigureImage(path: String, caption: String? = null) {
    val bitmap = rememberResourceImage(path)
    Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = caption,
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth
                )
            } else {
                Box(modifier = Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "插图缺失：$path",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (caption != null) {
            Text(
                caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 5.dp, start = 2.dp, bottom = 2.dp)
            )
        }
    }
}

/* ================= 知识图文 ================= */

@Composable
fun KnowledgeSection(
    title: String,
    hint: String,
    articles: List<KbArticle>,
    startExpanded: Boolean = false
) {
    AppCard(title = title, hint = hint) {}
    articles.forEach { article -> KbArticleCard(article, startExpanded) }
}

@Composable
fun KbArticleCard(article: KbArticle, startExpanded: Boolean = true) {
    var expanded by remember(article.title) { mutableStateOf(startExpanded) }
    val colors = MaterialTheme.colorScheme
    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                article.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(if (expanded) "−" else "+", style = MaterialTheme.typography.titleMedium, color = colors.primary)
        }
        if (expanded) KbBlocks(article.blocks)
    }
}

@Composable
fun KbBlocks(blocks: List<KbBlock>) {
    blocks.forEach { block ->
        when (block) {
            is KbBlock.Heading -> {
                val h3 = block.level <= 3
                Text(
                    block.text,
                    style = if (h3) {
                        MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    } else {
                        MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                    },
                    color = if (h3) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = if (h3) 12.dp else 9.dp, bottom = 1.dp)
                )
            }
            is KbBlock.Paragraph -> Text(
                text = kbSpansText(block.spans),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
            is KbBlock.Quote -> KbQuote(block.lines)
            is KbBlock.Bullets -> KbBullets(block.items)
            is KbBlock.Figure -> FigureImage("kb/${block.image}.png", block.caption)
            is KbBlock.Table -> KbTable(block.header, block.rows)
        }
    }
}

@Composable
private fun KbQuote(lines: List<String>) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.secondaryContainer.copy(alpha = 0.45f))
            .padding(vertical = 8.dp, horizontal = 10.dp)
    ) {
        Box(Modifier.width(2.dp).height(14.dp).background(colors.primary))
        Spacer(Modifier.width(8.dp))
        Column {
            lines.forEach { line ->
                Text(
                    line,
                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun KbBullets(items: List<List<KbSpan>>) {
    Column(modifier = Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        items.forEach { spans ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "·",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = kbSpansText(spans),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 19.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun KbTable(header: List<String>, rows: List<List<String>>) {
    val colors = MaterialTheme.colorScheme
    val cols = maxOf(header.size, rows.maxOfOrNull { it.size } ?: 0)
    if (cols == 0) return
    val widths = (0 until cols).map { c ->
        val longest = (listOfNotNull(header.getOrNull(c)) + rows.mapNotNull { it.getOrNull(c) })
            .maxOfOrNull { it.length } ?: 0
        (longest * 12 + 18).coerceIn(64, 240).dp
    }
    val totalWidth = widths.fold(0.dp) { acc, w -> acc + w }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, colors.outlineVariant, RoundedCornerShape(10.dp))
            .horizontalScroll(rememberScrollState())
    ) {
        if (header.isNotEmpty()) {
            Row(modifier = Modifier.width(totalWidth).background(colors.primary.copy(alpha = 0.08f))) {
                for (c in 0 until cols) {
                    Text(
                        header.getOrNull(c) ?: "",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface,
                        modifier = Modifier.width(widths[c]).padding(horizontal = 7.dp, vertical = 6.dp)
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.width(totalWidth), thickness = 1.dp, color = colors.outlineVariant)
        }
        rows.forEachIndexed { index, row ->
            Row(modifier = Modifier.width(totalWidth)) {
                for (c in 0 until cols) {
                    Text(
                        row.getOrNull(c) ?: "",
                        style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.width(widths[c]).padding(horizontal = 7.dp, vertical = 6.dp)
                    )
                }
            }
            if (index != rows.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.width(totalWidth),
                    thickness = 1.dp,
                    color = colors.outlineVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun kbSpansText(spans: List<KbSpan>): AnnotatedString {
    val codeColor = MaterialTheme.colorScheme.primary
    return buildAnnotatedString {
        spans.forEach { span ->
            val style = when {
                span.bold && span.code ->
                    SpanStyle(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = codeColor)
                span.bold -> SpanStyle(fontWeight = FontWeight.Bold)
                span.code -> SpanStyle(fontFamily = FontFamily.Monospace, color = codeColor)
                else -> SpanStyle()
            }
            withStyle(style) { append(span.text) }
        }
    }
}

/** 知识库里的键值条目（光源页/读码页的要点小列表）。 */
@Composable
fun BulletText(title: String, content: String) {
    Row(modifier = Modifier.padding(top = 6.dp)) {
        Text(
            "·",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(12.dp)
        )
        Column {
            Text(
                title,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                content,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** 桌面版页面统一的最大内容宽度，避免宽屏卡片被拉得过长。 */
val ContentMaxWidth: Dp = 1020.dp

@Composable
fun ContentColumn(content: @Composable ColumnScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .heightIn(min = 0.dp)
                .padding(start = 20.dp, end = 20.dp, bottom = 18.dp),
            content = content
        )
    }
}
