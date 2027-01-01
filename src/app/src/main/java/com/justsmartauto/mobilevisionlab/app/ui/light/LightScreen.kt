package com.justsmartauto.mobilevisionlab.app.ui.light

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.justsmartauto.mobilevisionlab.app.Calc
import com.justsmartauto.mobilevisionlab.app.ui.AppCard
import com.justsmartauto.mobilevisionlab.app.ui.ChoiceChips
import com.justsmartauto.mobilevisionlab.app.ui.NoteBox
import com.justsmartauto.mobilevisionlab.app.ui.RowDivider
import com.justsmartauto.mobilevisionlab.app.ui.ResultRow
import com.justsmartauto.mobilevisionlab.app.ui.SectionCap

@Composable
fun LightScreen() {
    var shape by rememberSaveable { mutableStateOf("ok") }
    var cover by rememberSaveable { mutableStateOf("ok") }
    var color by rememberSaveable { mutableStateOf("orig") }
    var angle by rememberSaveable { mutableStateOf("high") }
    var fov by rememberSaveable { mutableStateOf("bright") }
    var struct by rememberSaveable { mutableStateOf("ring") }

    val state = Calc.LightState(shape, cover, color, angle, fov, struct)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 12.dp)
    ) {
        AppCard(
            title = "工业光源选型",
            hint = "按「形状 → 覆盖视野 → 颜色 → 角度」四步确定打光方案。"
        ) {
            SectionCap("1. 光源形状")
            ChoiceChips(
                listOf("ok" to "边缘清晰", "ng" to "边缘发虚"),
                shape
            ) { shape = it }

            SectionCap("2. 光源覆盖视野")
            ChoiceChips(
                listOf("ok" to "完整覆盖", "ng" to "有暗角"),
                cover
            ) { cover = it }

            SectionCap("3. 光源颜色")
            ChoiceChips(
                listOf("orig" to "原图", "red" to "红光", "blue" to "蓝光"),
                color
            ) { color = it }

            SectionCap("4. 光源角度")
            ChoiceChips(
                listOf(
                    "0" to "0° 环光",
                    "low" to "低角度",
                    "high" to "高角度",
                    "90" to "90° 侧光"
                ),
                angle
            ) { angle = it }

            RowDivider()
            ResultRow("光源形状", Calc.lightLabelShape(shape))
            ResultRow("覆盖视野", Calc.lightLabelCover(cover))
            ResultRow("光源颜色", Calc.lightLabelColor(color))
            ResultRow("光源角度", Calc.lightLabelAngle(angle))
            NoteBox(Calc.lightAdvice(state))
        }

        AppCard(title = "基础知识 · 视场") {
            ChoiceChips(
                listOf("bright" to "明视场", "dark" to "暗视场", "back" to "背光"),
                fov
            ) { fov = it }
            DiagramText(Calc.DIAG_FOV.getValue(fov))
        }

        AppCard(title = "基础知识 · 光源结构") {
            ChoiceChips(
                listOf(
                    "ring" to "环光",
                    "bar" to "条光",
                    "spot" to "点光",
                    "dome" to "碗光",
                    "back" to "背光",
                    "coax" to "同轴光"
                ),
                struct
            ) { struct = it }
            DiagramText(Calc.DIAG_STRUCT.getValue(struct))
        }

        AppCard(title = "色环与光的反射") {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                ColorRing()
            }
            Spacer(Modifier.height(6.dp))
            KnowledgeItem("色环", "用与工件同色的光可提亮该颜色、抑制其缺陷；用互补色光可获得最强对比度。")
            KnowledgeItem("镜面反射", "高角度环光/同轴光下，光滑表面呈大片高亮，适合检测划痕、印字。")
            KnowledgeItem("漫反射", "粗糙表面各向散射，需低角度或漫射（碗光）照明保证均匀性。")
            KnowledgeItem("定向反射", "光按入射角对称出射，角度偏差即变暗，用于判断平面度与倾角。")
            KnowledgeItem("偏振", "加装偏振片可压掉金属/薄膜的表面反光，露出内部缺陷。")
            KnowledgeItem("打光目标", "对比度明显、均匀性好、一致性好——三者不满足时优先调整角度与结构。")
        }
    }
}

@Composable
private fun DiagramText(info: Calc.DiagInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
            .padding(10.dp)
    ) {
        Text(
            info.title,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            info.desc,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun KnowledgeItem(title: String, content: String) {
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
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                ),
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

/** 简化色环示意 */
@Composable
private fun ColorRing() {
    val ringColors = listOf(
        Color(0xFFE2574C), Color(0xFFE8A13A), Color(0xFFE3D24A), Color(0xFF5AA85E),
        Color(0xFF4A9FD4), Color(0xFF4A5FC0), Color(0xFF9A5AC0), Color(0xFFE2574C)
    )
    val holeColor = MaterialTheme.colorScheme.surface
    Canvas(
        modifier = Modifier
            .size(78.dp)
            .padding(0.dp)
    ) {
        val w = size.minDimension
        val strokeW = w * 0.18f
        val radius = w / 2f - strokeW / 2f
        val topLeft = Offset(w / 2f - radius, w / 2f - radius)
        val arcSize = Size(radius * 2, radius * 2)
        ringColors.forEachIndexed { index, c ->
            drawArc(
                color = c,
                startAngle = index * 45f,
                sweepAngle = 45f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW)
            )
        }
        drawCircle(color = holeColor, radius = radius - strokeW / 2f, center = Offset(w / 2f, w / 2f))
    }
}
