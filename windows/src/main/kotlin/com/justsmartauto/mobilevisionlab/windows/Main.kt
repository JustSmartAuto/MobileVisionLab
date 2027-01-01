package com.justsmartauto.mobilevisionlab.windows

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.DpSize

/** 桌面版入口：左侧页签 + 右侧滚动内容区，8 个页签与安卓版一一对应。 */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "移动视觉实验室 · 27.1.1.8",
        state = rememberWindowState(size = DpSize(1320.dp, 900.dp))
    ) {
        MobileVisionLabTheme {
            AppRoot()
        }
    }
}

private val TAB_LABELS = listOf("相机选型", "镜头选型", "精度", "缺陷检测", "光源", "读码", "飞拍", "中心")

@Composable
private fun AppRoot() {
    var tab by rememberSaveable { mutableStateOf(0) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val stateHolder = rememberSaveableStateHolder()

    Row(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SideNav(
            selected = tab,
            onSelect = { tab = it },
            onAbout = { showAbout = true }
        )
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 10.dp)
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
    }

    if (showAbout) AboutDialog(onDismiss = { showAbout = false })
}

@Composable
private fun SideNav(selected: Int, onSelect: (Int) -> Unit, onAbout: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.surface, shadowElevation = 2.dp) {
        Column(
            modifier = Modifier
                .width(216.dp)
                .fillMaxHeight()
                .padding(vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val logo = rememberResourceImage("img/prism.png")
                if (logo != null) {
                    Image(
                        bitmap = logo,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("移动视觉实验室", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                    Text(
                        "机器视觉工具箱 · 桌面版",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                thickness = 1.dp,
                color = colors.outlineVariant
            )

            TAB_LABELS.forEachIndexed { index, label ->
                NavItem(index, label, index == selected) { onSelect(index) }
            }

            Spacer(Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.primary.copy(alpha = 0.10f))
                    .clickable { onAbout() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text("关于 / 说明", style = MaterialTheme.typography.labelSmall, color = colors.primary)
            }
            Text(
                "v27.1.1.8",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 10.dp)
            )
        }
    }
}

@Composable
private fun NavItem(index: Int, label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) colors.primary.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) colors.primary else colors.outlineVariant)
        )
        Spacer(Modifier.width(9.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) colors.primary else colors.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
        Text(
            "0${index + 1}",
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) colors.primary else colors.outlineVariant
        )
    }
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("关于移动视觉实验室", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(
                modifier = Modifier
                    .width(520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    "本程序把 Windows 版「机器视觉工具箱 V4.0」（MVHelper.exe）的视觉选型计算搬到桌面与移动端：相机、镜头、光源选型，飞拍换算与旋转中心求解，输入即算、无需联网、无需授权。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "计算公式来自对原程序的反编译核对，靶面尺寸库取自原程序内置的 ChipSize.xlsx（1/4″ ~ 1.2″）。接口推荐按「单帧数据量 + 通信距离」查表，超出常规范围时建议改用 10GigE / CoaXPress。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                NoteBox("结果用于选型初筛，最终型号仍建议结合样品实测（对比度、景深、拖影）确认。")
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
    )
}
