package com.justsmartauto.mobilevisionlab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justsmartauto.mobilevisionlab.app.ui.MobileVisionLabTheme
import com.justsmartauto.mobilevisionlab.app.ui.NoteBox
import com.justsmartauto.mobilevisionlab.app.ui.camera.CameraScreen
import com.justsmartauto.mobilevisionlab.app.ui.fly.FlyScreen
import com.justsmartauto.mobilevisionlab.app.ui.kb.DefectScreen
import com.justsmartauto.mobilevisionlab.app.ui.kb.PrecisionScreen
import com.justsmartauto.mobilevisionlab.app.ui.lens.LensScreen
import com.justsmartauto.mobilevisionlab.app.ui.light.LightScreen
import com.justsmartauto.mobilevisionlab.app.ui.reader.ReaderScreen
import com.justsmartauto.mobilevisionlab.app.ui.rot.RotScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MobileVisionLabTheme {
                AppRoot()
            }
        }
    }
}

private val TAB_LABELS = listOf("相机选型", "镜头选型", "精度", "缺陷检测", "光源", "读码", "飞拍", "中心")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppRoot() {
    var tab by rememberSaveable { mutableStateOf(0) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val stateHolder = rememberSaveableStateHolder()
    val navListState = rememberLazyListState()

    // 选中页签自动滚入可见区域（8 个页签在窄屏下需要横向滚动）
    LaunchedEffect(tab) {
        val visible = navListState.layoutInfo.visibleItemsInfo.any { it.index == tab }
        if (!visible) navListState.animateScrollToItem(tab)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { TopBar(onAbout = { showAbout = true }) },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp
            ) {
                LazyRow(
                    state = navListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(vertical = 4.dp)
                ) {
                    itemsIndexed(TAB_LABELS) { index, label ->
                        NavTabItem(
                            kind = index,
                            label = label,
                            selected = tab == index
                        ) { tab = index }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            stateHolder.SaveableStateProvider(tab) {
                when (tab) {
                    0 -> CameraScreen()
                    1 -> LensScreen()
                    2 -> PrecisionScreen()
                    3 -> DefectScreen()
                    4 -> LightScreen()
                    5 -> ReaderScreen()
                    6 -> FlyScreen()
                    else -> RotScreen()
                }
            }
        }
    }

    if (showAbout) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAbout = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    "关于移动视觉实验室",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "本 App 把 Windows 版「机器视觉工具箱 V4.0」（MVHelper.exe）的视觉选型计算搬到手机：相机、镜头、光源选型，飞拍换算与旋转中心求解，输入即算、无需联网、无需授权。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(9.dp))
                Text(
                    "计算公式来自对原程序的反编译核对，靶面尺寸库取自原程序内置的 ChipSize.xlsx（1/4″ ~ 1.2″）。接口推荐按「单帧数据量 + 通信距离」查表，超出常规范围时建议改用 10GigE / CoaXPress。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(9.dp))
                NoteBox("结果用于选型初筛，最终型号仍建议结合样品实测（对比度、景深、拖影）确认。")
            }
        }
    }
}

@Composable
private fun TopBar(onAbout: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.mipmap.ic_launcher),
            contentDescription = null,
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "移动视觉实验室",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "Mobile Vision Lab · 机器视觉工具箱移动版",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                .clickable { onAbout() }
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                "说明",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/* ================= 底部页签（横向可滚动） ================= */

@Composable
private fun NavTabItem(kind: Int, label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) colors.primary.copy(alpha = 0.13f) else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            TabIcon(kind = kind, tint = if (selected) colors.primary else colors.onSurfaceVariant)
        }
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            fontSize = 10.sp,
            maxLines = 1,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.primary else colors.onSurfaceVariant
        )
    }
}

/* ================= 页签图标（用 Canvas 复刻 index.html 的线性图标） ================= */

@Composable
fun TabIcon(kind: Int, tint: Color) {
    Canvas(modifier = Modifier.size(19.dp)) {
        val k = size.minDimension / 20f
        val stroke = Stroke(width = 1.5f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun o(x: Float, y: Float) = Offset(x * k, y * k)

        when (kind) {
            // 相机：机身 + 镜头 + 顶部凸起
            0 -> {
                drawRoundRect(
                    color = tint,
                    topLeft = o(2.5f, 6f),
                    size = Size(15f * k, 10f * k),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * k),
                    style = stroke
                )
                drawCircle(tint, radius = 3f * k, center = o(10f, 11f), style = stroke)
                val p = Path().apply {
                    moveTo(7 * k, 6 * k)
                    lineTo(8.4f * k, 4 * k)
                    lineTo(11.6f * k, 4 * k)
                    lineTo(13 * k, 6 * k)
                }
                drawPath(p, tint, style = stroke)
            }
            // 镜头：同心圆 + 刻度
            1 -> {
                drawCircle(tint, radius = 6.5f * k, center = o(10f, 10f), style = stroke)
                drawCircle(tint, radius = 2.6f * k, center = o(10f, 10f), style = stroke)
                drawLine(tint, o(10f, 3.5f), o(10f, 5.5f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(10f, 14.5f), o(10f, 16.5f), 1.5f * k, StrokeCap.Round)
            }
            // 精度：圆 + 十字准线 + 圆心
            2 -> {
                drawCircle(tint, radius = 7f * k, center = o(10f, 10f), style = stroke)
                drawLine(tint, o(10f, 3f), o(10f, 17f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(3f, 10f), o(17f, 10f), 1.5f * k, StrokeCap.Round)
                drawCircle(tint, radius = 1.5f * k, center = o(10f, 10f), style = stroke)
            }
            // 缺陷检测：方框 + 中心缺陷 + 四向标记
            3 -> {
                drawRoundRect(
                    color = tint,
                    topLeft = o(3f, 3f),
                    size = Size(14f * k, 14f * k),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * k),
                    style = stroke
                )
                drawCircle(tint, radius = 3f * k, center = o(10f, 10f), style = stroke)
                drawLine(tint, o(10f, 3f), o(10f, 6f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(17f, 10f), o(14f, 10f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(10f, 17f), o(10f, 14f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(3f, 10f), o(6f, 10f), 1.5f * k, StrokeCap.Round)
            }
            // 光源：中心 + 八向射线
            4 -> {
                drawCircle(tint, radius = 3.5f * k, center = o(10f, 10f), style = stroke)
                drawLine(tint, o(10f, 2.5f), o(10f, 4.7f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(10f, 15.3f), o(10f, 17.5f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(2.5f, 10f), o(4.7f, 10f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(15.3f, 10f), o(17.5f, 10f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(4.7f, 4.7f), o(6.3f, 6.3f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(13.7f, 13.7f), o(15.3f, 15.3f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(15.3f, 4.7f), o(13.7f, 6.3f), 1.5f * k, StrokeCap.Round)
                drawLine(tint, o(6.3f, 13.7f), o(4.7f, 15.3f), 1.5f * k, StrokeCap.Round)
            }
            // 读码：竖条纹码
            5 -> {
                floatArrayOf(3f, 5.5f, 8f, 10.5f, 13f, 15.5f, 17.5f).forEach { x ->
                    val bottom = if (x == 8f || x == 13f) 12.5f else 15.5f
                    drawLine(tint, o(x, 4.5f), o(x, bottom), 1.4f * k, StrokeCap.Round)
                }
            }
            // 飞拍：基线 + 折线 + 目标点
            6 -> {
                drawLine(tint, o(3f, 14.5f), o(17f, 14.5f), 1.5f * k, StrokeCap.Round)
                val p = Path().apply {
                    moveTo(5.5f * k, 11.5f * k)
                    lineTo(8f * k, 6.5f * k)
                    lineTo(11f * k, 9.5f * k)
                    lineTo(14.5f * k, 4.5f * k)
                }
                drawPath(p, tint, style = stroke)
                drawCircle(tint, radius = 1.6f * k, center = o(14.5f, 4.5f), style = stroke)
            }
            // 中心：旋转箭头 + 圆心
            else -> {
                val arcSize = Size(14f * k, 14f * k)
                drawArc(
                    color = tint,
                    startAngle = -55f,
                    sweepAngle = 300f,
                    useCenter = false,
                    topLeft = o(3f, 3f),
                    size = arcSize,
                    style = stroke
                )
                val head = Path().apply {
                    moveTo(4f * k, 3.6f * k)
                    lineTo(4f * k, 7.8f * k)
                    lineTo(8.2f * k, 7.8f * k)
                }
                drawPath(head, tint, style = stroke)
                drawCircle(tint, radius = 1.6f * k, center = o(10f, 11f), style = stroke)
            }
        }
    }
}
