package com.justsmartauto.mobilevisionlab.darwin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justsmartauto.mobilevisionlab.core.Calc
import com.justsmartauto.mobilevisionlab.core.KbArticle
import com.justsmartauto.mobilevisionlab.core.KbBlock
import com.justsmartauto.mobilevisionlab.core.KbSpan
import com.justsmartauto.mobilevisionlab.core.KnowledgeData

/* ================= 主题（与安卓 / Windows 同一套赭石色板） ================= */

private val Ochre = Color(0xFFB07D2B)
private val OchreDeep = Color(0xFF96661F)
private val OchreLight = Color(0xFFE0B063)

private val LightColors = lightColorScheme(
    primary = Ochre,
    onPrimary = Color(0xFFFFFDF8),
    secondary = OchreDeep,
    tertiary = Color(0xFF3F9B6E),
    background = Color(0xFFFAF6EE),
    onBackground = Color(0xFF3D3325),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF3D3325),
    surfaceVariant = Color(0xFFF3EBDC),
    onSurfaceVariant = Color(0xFF6F6151),
    outline = Color(0xFFD8C9AE),
    outlineVariant = Color(0xFFE6DAC4),
    error = Color(0xFFB85C52)
)

private val DarkColors = darkColorScheme(
    primary = OchreLight,
    onPrimary = Color(0xFF1B1509),
    secondary = OchreLight,
    tertiary = Color(0xFF6FBF95),
    background = Color(0xFF14110C),
    onBackground = Color(0xFFEDE4D4),
    surface = Color(0xFF1D1912),
    onSurface = Color(0xFFEDE4D4),
    surfaceVariant = Color(0xFF2A241A),
    onSurfaceVariant = Color(0xFFB9AB93),
    outline = Color(0xFF4C4232),
    outlineVariant = Color(0xFF342D22),
    error = Color(0xFFE08379)
)

@Composable
fun DarwinTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}

/* ================= 根界面（iPhone / iPad 通用：顶部横向页签 + 滚动内容） ================= */

private val TAB_LABELS = listOf("相机选型", "镜头选型", "精度", "缺陷检测", "光源", "读码", "飞拍", "中心")

@Composable
fun DarwinApp() {
    var tab by remember { mutableStateOf(0) }
    SafeArea {
        Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Header()
            TabStrip(tab) { tab = it }
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    when (tab) {
                        0 -> IosCameraPage()
                        1 -> IosLensPage()
                        2 -> IosKnowledgePage("精度基础与误差传递", KnowledgeData.precision)
                        3 -> IosKnowledgePage("缺陷检测要点", KnowledgeData.defect)
                        4 -> IosLightPage()
                        5 -> IosReaderPage()
                        6 -> IosFlyPage()
                        else -> IosRotPage()
                    }
                }
            }
        }
    }
}

@Composable
private fun SafeArea(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) { content() }
}

@Composable
private fun Header() {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text("移动视觉实验室", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(
            "Mobile Vision Lab · iOS 版 27.1.1.8",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TabStrip(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TAB_LABELS.forEachIndexed { index, label ->
            val on = index == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surface
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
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

/* ================= 通用卡片与输入 ================= */

@Composable
private fun Card(title: String? = null, hint: String? = null, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            if (title != null) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            if (hint != null) {
                Text(
                    hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 3.dp, bottom = 6.dp)
                )
            }
            content()
        }
    }
}

@Composable
private fun FieldRow(label: String, unit: String, value: String, onValueChange: (String) -> Unit) {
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
        Box(
            modifier = Modifier
                .width(96.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Text(
            unit,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp).width(40.dp)
        )
    }
}

@Composable
private fun ResultRow(label: String, value: String, emphasis: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (emphasis) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.primary
        )
    }
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
}

@Composable
private fun Divider() {
    HorizontalDivider(
        modifier = Modifier.padding(top = 9.dp, bottom = 3.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

/* ================= 1 · 相机选型 ================= */

@Composable
private fun IosCameraPage() {
    val n: (String) -> Double = { Calc.parseNum(it) }
    var fovW by remember { mutableStateOf("120") }
    var fovH by remember { mutableStateOf("90") }
    var acc by remember { mutableStateOf("0.09") }
    var fps by remember { mutableStateOf("60") }
    var dist by remember { mutableStateOf("50") }
    var color by remember { mutableStateOf(false) }

    val area = Calc.area(n(fovW), n(fovH), n(acc), n(fps), n(dist), color, true)

    Column {
        Card("工业相机选型（面阵）", "按视野与检测精度反推最小像素、数据量与推荐接口。") {
            FieldRow("视野宽 FOV", "mm", fovW) { fovW = it }
            FieldRow("视野高 FOV", "mm", fovH) { fovH = it }
            FieldRow("检测精度", "mm/px", acc) { acc = it }
            FieldRow("帧率要求", "fps", fps) { fps = it }
            FieldRow("通信距离", "m", dist) { dist = it }
            ToggleRow("颜色要求", listOf("黑白", "彩色"), if (color) 1 else 0) { color = it == 1 }
            Divider()
            ResultRow("宽度方向最小像素", area.nw)
            ResultRow("高度方向最小像素", area.nh)
            ResultRow("最小总像素", area.n, emphasis = true)
            ResultRow("相机像素（万 / MP）", area.mp)
            ResultRow("单帧数据量", area.mb)
            ResultRow("采集带宽", area.bw)
            ResultRow("建议帧率", area.sugFps)
            ResultRow("推荐接口", area.iface, emphasis = true)
        }
        Card("相机实际选型校验", "已知像素与靶面核算像元与实际精度。") {
            val chip = Calc.chipAt(Calc.DEFAULT_CHIP_INDEX)
            val v = Calc.verify(chip, 1400.0, 1200.0, n(fovW))
            ResultRow("靶面尺寸（${chip.display}）", v.chipWh)
            ResultRow("参考像元", v.pixelSize, emphasis = true)
            ResultRow("相机分辨率", v.lp)
            ResultRow("实际精度", v.realAcc)
        }
    }
}

/* ================= 2 · 镜头选型 ================= */

@Composable
private fun IosLensPage() {
    val n: (String) -> Double = { Calc.parseNum(it) }
    var pixW by remember { mutableStateOf("2448") }
    var pixH by remember { mutableStateOf("2048") }
    var mode by remember { mutableStateOf(0) }
    var wd by remember { mutableStateOf("300") }
    var fovW by remember { mutableStateOf("100") }
    var fovH by remember { mutableStateOf("80") }
    var fl by remember { mutableStateOf("16") }

    val chip = Calc.chipAt(Calc.DEFAULT_CHIP_INDEX)
    val lensMode = when (mode) {
        0 -> Calc.LensMode.FOCAL
        1 -> Calc.LensMode.FOV
        else -> Calc.LensMode.WD
    }
    val lens = Calc.lens(chip, n(pixW), n(pixH), lensMode, n(wd), n(fovW), n(fovH), n(fl))
    LaunchedEffect(lensMode, lens.fl) {
        if (lensMode == Calc.LensMode.FOCAL) fl = Calc.fieldNum(lens.fl)
    }
    LaunchedEffect(lensMode, lens.fovW, lens.fovH) {
        if (lensMode == Calc.LensMode.FOV) {
            fovH = Calc.fieldNum(lens.fovH)
            fovW = Calc.fieldNum(lens.fovW)
        }
    }
    LaunchedEffect(lensMode, lens.wd) {
        if (lensMode == Calc.LensMode.WD) wd = Calc.fieldNum(lens.wd)
    }

    Column {
        Card("工业镜头选型", "先设定相机参数，再按焦距 / FOV / WD 三选一求解。") {
            FieldRow("像素宽", "px", pixW) { pixW = it }
            FieldRow("像素高", "px", pixH) { pixH = it }
            ToggleRow("求解目标", listOf("焦距", "FOV", "WD"), mode) { mode = it }
            FieldRow("工作距离 WD", "mm", wd) { wd = it }
            FieldRow("视野宽 FOV", "mm", fovW) { fovW = it }
            FieldRow("视野高 FOV", "mm", fovH) { fovH = it }
            FieldRow("焦距 f", "mm", fl) { fl = it }
            Divider()
            ResultRow("焦距 f", lens.fout, emphasis = true)
            ResultRow("视野 FOV", lens.fovOut)
            ResultRow("工作距离 WD", lens.wdOut)
            ResultRow("视场角（水平 / 垂直）", lens.angle)
            ResultRow("光学倍率 β", lens.beta)
            ResultRow("检测精度", lens.acc)
            ResultRow("镜头分辨率", lens.lp)
        }
        Card("光圈 / 景深 / 接圈") {
            val dof = Calc.dof(50.0, 2.8, 5000.0, 0.0035)
            val ring = Calc.ring(50.0, Calc.RingMode.RING, 16.67, 200.0)
            ResultRow("前景深 ▲L1", dof.front)
            ResultRow("后景深 ▲L2", dof.back)
            ResultRow("总景深 ▲L", dof.total, emphasis = true)
            Divider()
            ResultRow("接圈值 R", ring.rOut, emphasis = true)
            ResultRow("像距（f + R）", ring.v)
            ResultRow("加接圈后物距", ring.wdOut)
            ResultRow("放大倍率", ring.mag)
        }
    }
}

/* ================= 3/4 · 知识库页 ================= */

@Composable
private fun IosKnowledgePage(title: String, articles: List<KbArticle>) {
    Column {
        Card(title, "点标题展开全文（iOS 版暂只渲染文字与表格）。") {}
        articles.forEach { article ->
            Card {
                var expanded by remember(article.title) { mutableStateOf(true) }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        article.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        if (expanded) "−" else "+",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (expanded) {
                    article.blocks.forEach { block -> KbBlockView(block) }
                }
            }
        }
    }
}

@Composable
private fun KbBlockView(block: KbBlock) {
    val colors = MaterialTheme.colorScheme
    when (block) {
        is KbBlock.Heading -> Text(
            block.text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.onSurface,
            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
        )
        is KbBlock.Paragraph -> Text(
            text = spansText(block.spans),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            lineHeight = 19.sp,
            modifier = Modifier.padding(top = 5.dp)
        )
        is KbBlock.Quote -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.secondaryContainer.copy(alpha = 0.45f))
                .padding(10.dp)
        ) {
            block.lines.forEach { line ->
                Text(line, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
        is KbBlock.Bullets -> Column(modifier = Modifier.padding(top = 4.dp)) {
            block.items.forEach { spans ->
                Text(
                    "· " + spansText(spans).text,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    lineHeight = 19.sp
                )
            }
        }
        is KbBlock.Figure -> Text(
            "（插图：${block.caption ?: block.image}）",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp)
        )
        is KbBlock.Table -> Column(modifier = Modifier.padding(top = 8.dp)) {
            Text(
                block.header.joinToString(" | "),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurface
            )
            block.rows.forEach { row ->
                Text(
                    row.joinToString(" | "),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }
    }
}

private fun spansText(spans: List<KbSpan>): AnnotatedString = buildAnnotatedString {
    spans.forEach { span ->
        val style = when {
            span.bold && span.code -> SpanStyle(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            span.bold -> SpanStyle(fontWeight = FontWeight.Bold)
            span.code -> SpanStyle(fontFamily = FontFamily.Monospace)
            else -> SpanStyle()
        }
        withStyle(style) { append(span.text) }
    }
}

/* ================= 5 · 光源 ================= */

@Composable
private fun IosLightPage() {
    var shape by remember { mutableStateOf("ok") }
    var cover by remember { mutableStateOf("ok") }
    var color by remember { mutableStateOf("orig") }
    var angle by remember { mutableStateOf("high") }
    val state = Calc.LightState(shape, cover, color, angle)

    Column {
        Card("工业光源选型", "按形状 → 覆盖视野 → 颜色 → 角度 四步确定打光方案。") {
            Chips(listOf("ok" to "边缘清晰", "ng" to "边缘发虚"), shape) { shape = it }
            Chips(listOf("ok" to "完整覆盖", "ng" to "有暗角"), cover) { cover = it }
            Chips(listOf("orig" to "原图", "red" to "红光", "blue" to "蓝光"), color) { color = it }
            Chips(
                listOf("0" to "0° 环光", "low" to "低角度", "high" to "高角度", "90" to "90° 侧光"),
                angle
            ) { angle = it }
            Divider()
            ResultRow("光源形状", Calc.lightLabelShape(shape))
            ResultRow("覆盖视野", Calc.lightLabelCover(cover))
            ResultRow("光源颜色", Calc.lightLabelColor(color))
            ResultRow("光源角度", Calc.lightLabelAngle(angle))
            Text(
                Calc.lightAdvice(state),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/* ================= 6 · 读码 ================= */

@Composable
private fun IosReaderPage() {
    val n: (String) -> Double = { Calc.parseNum(it) }
    var pix by remember { mutableStateOf("1280") }
    var fov by remember { mutableStateOf("100") }
    var mil by remember { mutableStateOf("10") }
    var target by remember { mutableStateOf("2.5") }
    val r = Calc.reader(n(pix), n(fov), n(mil), n(target))

    Column {
        Card("读码器 PPM 计算", "二维码建议 ≥ 2.5，一维码建议 ≥ 1.5。") {
            FieldRow("读码器水平像素", "px", pix) { pix = it }
            FieldRow("水平视野 FOV", "mm", fov) { fov = it }
            FieldRow("模块尺寸", "mil", mil) { mil = it }
            FieldRow("目标 PPM", "PPM", target) { target = it }
            Divider()
            ResultRow("像素当量", r.pxSize)
            ResultRow("模块尺寸", r.mod)
            ResultRow("实际 PPM", r.ppm, emphasis = true)
            ResultRow("读取判定", r.verdict, emphasis = true)
            ResultRow("该配置最小可读", r.minMil)
            ResultRow("PPM 达标的最大视野", r.maxFov)
        }
        Card("反推分辨率") {
            val rev = Calc.reverse(Calc.ReverseMode.PIX, n(fov), n(pix), n(mil), n(target))
            ResultRow("所需水平像素", rev.needPix, emphasis = true)
            ResultRow("建议分辨率档位", rev.std)
            ResultRow("该配置 PPM", rev.ppm)
        }
    }
}

/* ================= 7 · 飞拍 ================= */

@Composable
private fun IosFlyPage() {
    val n: (String) -> Double = { Calc.parseNum(it) }
    var pixW by remember { mutableStateOf("2448") }
    var pixH by remember { mutableStateOf("2048") }
    var fovW by remember { mutableStateOf("300") }
    var fovH by remember { mutableStateOf("250") }
    var drag by remember { mutableStateOf("0.5") }
    var speed by remember { mutableStateOf("100") }
    var expUs by remember { mutableStateOf("2000") }
    val fly = Calc.fly(n(pixW), n(pixH), n(fovW), n(fovH), n(drag), true, n(speed), n(expUs))

    Column {
        Card("视觉飞拍计算", "运动拍照时，用允许拖影像素换取曝光时间或运动速度。") {
            FieldRow("相机像素宽", "px", pixW) { pixW = it }
            FieldRow("相机像素高", "px", pixH) { pixH = it }
            FieldRow("视野宽", "mm", fovW) { fovW = it }
            FieldRow("视野高", "mm", fovH) { fovH = it }
            FieldRow("拖影不超过", "px", drag) { drag = it }
            Divider()
            ResultRow("该方向精度", fly.prec)
            ResultRow("允许拖影长度", fly.blur)
            Divider()
            FieldRow("运动速度", "mm/s", speed) { speed = it }
            ResultRow("最大曝光", fly.maxExpUs, emphasis = true)
            FieldRow("当前曝光", "us", expUs) { expUs = it }
            ResultRow("最大速度", fly.maxSpeed, emphasis = true)
        }
    }
}

/* ================= 8 · 中心 ================= */

@Composable
private fun IosRotPage() {
    val n: (String) -> Double = { Calc.parseNum(it) }
    var x1 by remember { mutableStateOf("1") }
    var y1 by remember { mutableStateOf("0") }
    var x2 by remember { mutableStateOf("0") }
    var y2 by remember { mutableStateOf("1") }
    var x3 by remember { mutableStateOf("-1") }
    var y3 by remember { mutableStateOf("0") }
    var ax1 by remember { mutableStateOf("1") }
    var ay1 by remember { mutableStateOf("0") }
    var ax2 by remember { mutableStateOf("0") }
    var ay2 by remember { mutableStateOf("1") }
    var ang2 by remember { mutableStateOf("90") }

    val c3 = Calc.circleFrom3Points(n(x1), n(y1), n(x2), n(y2), n(x3), n(y3))
    val c2 = Calc.circleFrom2Points(n(ax1), n(ay1), n(ax2), n(ay2), n(ang2))

    Column {
        Card("三点计算旋转中心", "同一特征在三个角度下的坐标，外接圆圆心即旋转中心。") {
            FieldRow("第 1 点 X", "", x1) { x1 = it }
            FieldRow("第 1 点 Y", "", y1) { y1 = it }
            FieldRow("第 2 点 X", "", x2) { x2 = it }
            FieldRow("第 2 点 Y", "", y2) { y2 = it }
            FieldRow("第 3 点 X", "", x3) { x3 = it }
            FieldRow("第 3 点 Y", "", y3) { y3 = it }
            Divider()
            ResultRow("旋转中心", c3.center, emphasis = true)
            ResultRow("旋转半径", c3.radius)
        }
        Card("两点计算旋转中心", "已知旋转角（逆旋转为正），两点即可定圆心。") {
            FieldRow("第 1 点 X", "", ax1) { ax1 = it }
            FieldRow("第 1 点 Y", "", ay1) { ay1 = it }
            FieldRow("第 2 点 X", "", ax2) { ax2 = it }
            FieldRow("第 2 点 Y", "", ay2) { ay2 = it }
            FieldRow("逆旋转角度", "°", ang2) { ang2 = it }
            Divider()
            ResultRow("旋转中心", c2.center, emphasis = true)
            ResultRow("旋转半径", c2.radius)
        }
        Spacer(Modifier.height(12.dp))
    }
}

/* ================= 小组件 ================= */

@Composable
private fun ToggleRow(label: String, options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEachIndexed { index, text ->
                val on = index == selectedIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                        .clickable { onSelect(index) }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Text(
                        text,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun Chips(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        options.forEach { (key, label) ->
            val on = key == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                    .clickable { onSelect(key) }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
