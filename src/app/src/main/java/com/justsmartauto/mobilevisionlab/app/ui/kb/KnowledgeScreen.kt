package com.justsmartauto.mobilevisionlab.app.ui.kb

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justsmartauto.mobilevisionlab.app.ui.AppCard
import com.justsmartauto.mobilevisionlab.app.ui.FigureImage

/* ================= 知识页（精度 / 缺陷检测 / 相机选型常识） ================= */

/** 「精度」页：说明卡片 + 3 篇图文。 */
@Composable
fun PrecisionScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 12.dp)
    ) {
        KnowledgeSection(
            title = "精度基础与误差传递",
            hint = "区分像素精度、重复精度、定位精度与测量精度，理解视野、像元与机械误差对结果的影响。计算工具可配合「飞拍」「相机选型」页使用。",
            articles = KnowledgeData.precision,
            startExpanded = true
        )
    }
}

/** 「缺陷检测」页：说明卡片 + 7 篇图文。 */
@Composable
fun DefectScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 12.dp)
    ) {
        KnowledgeSection(
            title = "缺陷检测要点",
            hint = "围绕产品本体干扰（纹理、曲面、反光）、缺陷标准定义、成像对比度与打光角度，减少漏检与误报。打光方案可配合「光源」页验证。",
            articles = KnowledgeData.defect,
            startExpanded = true
        )
    }
}

/** 一组知识图文：首张卡片给说明，随后按顺序渲染每篇文章。 */
@Composable
fun KnowledgeSection(
    title: String,
    hint: String,
    articles: List<KbArticle>,
    startExpanded: Boolean = false
) {
    AppCard(title = title, hint = hint) {}
    articles.forEach { article ->
        KbArticleCard(article = article, startExpanded = startExpanded)
    }
}

/** 单篇文章：标题可点击折叠，展开后按块渲染全文。 */
@Composable
fun KbArticleCard(article: KbArticle, startExpanded: Boolean = true) {
    var expanded by rememberSaveable(article.title) { mutableStateOf(startExpanded) }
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
            Text(
                if (expanded) "−" else "+",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primary
            )
        }
        if (expanded) {
            KbBlocks(article.blocks)
        }
    }
}

/* ================= 块渲染 ================= */

@Composable
fun KbBlocks(blocks: List<KbBlock>) {
    blocks.forEach { block ->
        when (block) {
            is KbBlock.Heading -> KbHeading(block)
            is KbBlock.Paragraph -> Text(
                text = kbSpansText(block.spans),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
            is KbBlock.Quote -> KbQuote(block.lines)
            is KbBlock.Bullets -> KbBullets(block.items)
            is KbBlock.Figure -> FigureImage(block.image, block.caption)
            is KbBlock.Table -> KbTable(block.header, block.rows)
        }
    }
}

@Composable
private fun KbHeading(block: KbBlock.Heading) {
    val colors = MaterialTheme.colorScheme
    val h3 = block.level <= 3
    Text(
        block.text,
        style = if (h3) {
            MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
        } else {
            MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
        },
        color = if (h3) colors.onSurface else colors.primary,
        modifier = Modifier.padding(top = if (h3) 12.dp else 9.dp, bottom = 1.dp)
    )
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
        Box(
            Modifier
                .width(2.dp)
                .height(14.dp)
                .background(colors.primary)
        )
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

/** 表格：小号字 + 固定列宽 + 横向滚动，列多时不挤压变形。 */
@Composable
private fun KbTable(header: List<String>, rows: List<List<String>>) {
    val colors = MaterialTheme.colorScheme
    val cols = maxOf(header.size, rows.maxOfOrNull { it.size } ?: 0)
    if (cols == 0) return
    val widths = (0 until cols).map { c ->
        val longest = (listOfNotNull(header.getOrNull(c)) + rows.mapNotNull { it.getOrNull(c) })
            .maxOfOrNull { it.length } ?: 0
        (longest * 12 + 18).coerceIn(58, 208).dp
    }
    // 横向滚动时列宽固定，用总宽约束表头底色与分隔线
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
            Row(
                modifier = Modifier
                    .width(totalWidth)
                    .background(colors.primary.copy(alpha = 0.08f))
            ) {
                for (c in 0 until cols) {
                    Text(
                        header.getOrNull(c) ?: "",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface,
                        modifier = Modifier
                            .width(widths[c])
                            .padding(horizontal = 7.dp, vertical = 6.dp)
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.width(totalWidth),
                thickness = 1.dp,
                color = colors.outlineVariant
            )
        }
        rows.forEachIndexed { index, row ->
            Row(modifier = Modifier.width(totalWidth)) {
                for (c in 0 until cols) {
                    Text(
                        row.getOrNull(c) ?: "",
                        style = MaterialTheme.typography.labelSmall.copy(lineHeight = 15.sp),
                        color = colors.onSurfaceVariant,
                        modifier = Modifier
                            .width(widths[c])
                            .padding(horizontal = 7.dp, vertical = 6.dp)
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

/* ================= 行内样式（<b> / <code>） ================= */

@Composable
private fun kbSpansText(spans: List<KbSpan>): AnnotatedString {
    val colors = MaterialTheme.colorScheme
    return kbAnnotated(spans, colors.primary)
}

private fun kbAnnotated(spans: List<KbSpan>, codeColor: Color): AnnotatedString = buildAnnotatedString {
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
