package com.justsmartauto.mobilevisionlab.app.ui.fly

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.justsmartauto.mobilevisionlab.app.Calc
import com.justsmartauto.mobilevisionlab.app.ui.AppCard
import com.justsmartauto.mobilevisionlab.app.ui.InputRow
import com.justsmartauto.mobilevisionlab.app.ui.RowDivider
import com.justsmartauto.mobilevisionlab.app.ui.ResultRow
import com.justsmartauto.mobilevisionlab.app.ui.SelectRow

@Composable
fun FlyScreen() {
    val n: (String) -> Double = { Calc.parseNum(it) }

    var pixW by rememberSaveable { mutableStateOf("2448") }
    var pixH by rememberSaveable { mutableStateOf("2048") }
    var fovW by rememberSaveable { mutableStateOf("300") }
    var fovH by rememberSaveable { mutableStateOf("250") }
    var drag by rememberSaveable { mutableStateOf("0.5") }
    var dir by rememberSaveable { mutableStateOf(0) }

    var speed by rememberSaveable { mutableStateOf("100") }
    var expUs by rememberSaveable { mutableStateOf("2000") }

    val fly = Calc.fly(
        pixW = n(pixW), pixH = n(pixH),
        fovW = n(fovW), fovH = n(fovH),
        drag = n(drag), dirWidth = dir == 0,
        speed = n(speed), expUs = n(expUs)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 12.dp)
    ) {
        AppCard(
            title = "视觉飞拍计算",
            hint = "运动拍照时，用允许拖影像素换取曝光时间或运动速度。"
        ) {
            InputRow("相机像素宽", "px", pixW, { pixW = it })
            InputRow("相机像素高", "px", pixH, { pixH = it })
            InputRow("视野宽", "mm", fovW, { fovW = it })
            InputRow("视野高", "mm", fovH, { fovH = it })
            InputRow("拖影不超过", "px", drag, { drag = it })
            SelectRow("运动方向", listOf("宽度方向", "高度方向"), dir) { dir = it }

            RowDivider()
            ResultRow("该方向精度", fly.prec)
            ResultRow("允许拖影长度", fly.blur)
        }

        AppCard(
            title = "情况 1 · 限速求最大曝光",
            hint = "精度不足时优先压缩曝光时间，速度保持不变。"
        ) {
            InputRow("运动速度", "mm/s", speed, { speed = it })
            ResultRow("最大曝光", fly.maxExpUs, emphasis = true)
        }

        AppCard(
            title = "情况 2 · 定曝光求最大速度",
            hint = "曝光受光源限制时改为降速，速度不降为 0。"
        ) {
            InputRow("当前曝光", "us", expUs, { expUs = it })
            ResultRow("最大速度", fly.maxSpeed, emphasis = true)
        }
    }
}
