package com.justsmartauto.mobilevisionlab.app.ui.lens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.justsmartauto.mobilevisionlab.app.Calc
import com.justsmartauto.mobilevisionlab.app.ui.AppCard
import com.justsmartauto.mobilevisionlab.app.ui.InputRow
import com.justsmartauto.mobilevisionlab.app.ui.NoteBox
import com.justsmartauto.mobilevisionlab.app.ui.RowDivider
import com.justsmartauto.mobilevisionlab.app.ui.ResultRow
import com.justsmartauto.mobilevisionlab.app.ui.SectionCap
import com.justsmartauto.mobilevisionlab.app.ui.SegTabs
import com.justsmartauto.mobilevisionlab.app.ui.SelectRow

@Composable
fun LensScreen() {
    val n: (String) -> Double = { Calc.parseNum(it) }

    // 1. 相机参数
    var pixW by rememberSaveable { mutableStateOf("2448") }
    var pixH by rememberSaveable { mutableStateOf("2048") }
    var chipIdx by rememberSaveable { mutableStateOf(Calc.DEFAULT_CHIP_INDEX) }
    val chip = Calc.chipAt(chipIdx)

    // 2. 选型参数
    var mode by rememberSaveable { mutableStateOf(0) }
    var wd by rememberSaveable { mutableStateOf("300") }
    var fovW by rememberSaveable { mutableStateOf("100") }
    var fovH by rememberSaveable { mutableStateOf("80") }
    var fl by rememberSaveable { mutableStateOf("16") }

    val lensMode = when (mode) {
        0 -> Calc.LensMode.FOCAL
        1 -> Calc.LensMode.FOV
        else -> Calc.LensMode.WD
    }
    val lens = Calc.lens(chip, n(pixW), n(pixH), lensMode, n(wd), n(fovW), n(fovH), n(fl))

    // 三模式互算后的自动回填
    LaunchedEffect(lensMode, lens.fl) {
        if (lensMode == Calc.LensMode.FOCAL) fl = Calc.fieldNum(lens.fl)
    }
    LaunchedEffect(lensMode, lens.fovW, lens.fovH) {
        if (lensMode == Calc.LensMode.FOV) {
            fovH = Calc.fieldNum(lens.fovH)
            fovW = Calc.fieldNum(lens.fovW)
        }
    }
    LaunchedEffect(lensMode, lens.wd, lens.fovW) {
        if (lensMode == Calc.LensMode.WD) {
            wd = Calc.fieldNum(lens.wd)
            fovW = Calc.fieldNum(lens.fovW)
        }
    }

    // 光圈
    var apMode by rememberSaveable { mutableStateOf(0) }
    var apF by rememberSaveable { mutableStateOf("50") }
    var apA by rememberSaveable { mutableStateOf("4") }
    var apD by rememberSaveable { mutableStateOf("12.5") }
    val apModeEnum = if (apMode == 0) Calc.ApertureMode.APERTURE else Calc.ApertureMode.DIAMETER
    val apResult = Calc.aperture(n(apF), n(apA), n(apD), apModeEnum)
    LaunchedEffect(apMode, apResult.first) {
        if (apMode == 0) apA = Calc.fieldNum(apResult.first)
    }
    LaunchedEffect(apMode, apResult.second) {
        if (apMode == 1) apD = Calc.fieldNum(apResult.second)
    }

    // 景深
    var dofF by rememberSaveable { mutableStateOf("50") }
    var dofA by rememberSaveable { mutableStateOf("2.8") }
    var dofL by rememberSaveable { mutableStateOf("5000") }
    var dofD by rememberSaveable { mutableStateOf("0.0035") }
    val dof = Calc.dof(n(dofF), n(dofA), n(dofL), n(dofD))

    // 接圈
    var rgMode by rememberSaveable { mutableStateOf(0) }
    var rgF by rememberSaveable { mutableStateOf("50") }
    var rgR by rememberSaveable { mutableStateOf("16.67") }
    var rgWd by rememberSaveable { mutableStateOf("200") }
    val ringMode = if (rgMode == 0) Calc.RingMode.RING else Calc.RingMode.WD
    val ring = Calc.ring(n(rgF), ringMode, n(rgR), n(rgWd))
    LaunchedEffect(rgMode, ring.r) {
        if (rgMode == 0) rgR = Calc.fieldNum(ring.r)
    }
    LaunchedEffect(rgMode, ring.wd) {
        if (rgMode == 1) rgWd = Calc.fieldNum(ring.wd)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 12.dp)
    ) {
        AppCard(
            title = "工业镜头选型",
            hint = "先设定相机参数，再按「焦距 / FOV / WD」三选一求解。"
        ) {
            SectionCap("1. 设定相机参数")
            InputRow("像素宽", "px", pixW, { pixW = it })
            InputRow("像素高", "px", pixH, { pixH = it })
            SelectRow("芯片尺寸", Calc.CHIPS.map { it.display }, chipIdx) { chipIdx = it }

            RowDivider()
            ResultRow("靶面尺寸（宽×高）", lens.chipWh)
            ResultRow("像元尺寸", lens.pixelSize)
            ResultRow("总像素", lens.pixels)
        }

        AppCard {
            SectionCap("2. 选型参数设定")
            SegTabs(listOf("计算焦距", "计算 FOV", "计算 WD"), mode) { mode = it }

            InputRow("工作距离 WD", "mm", wd, { wd = it })
            InputRow("视野宽 FOV", "mm", fovW, { fovW = it })
            InputRow("视野高 FOV", "mm", fovH, { fovH = it })
            InputRow(
                label = "焦距 f",
                unit = "mm",
                value = fl,
                onValueChange = { fl = it },
                autoTag = if (mode == 0) "自动" else ""
            )

            RowDivider()
            ResultRow("焦距 f", lens.fout, emphasis = true)
            ResultRow("视野 FOV", lens.fovOut)
            ResultRow("工作距离 WD", lens.wdOut)
            ResultRow("视场角（水平 / 垂直）", lens.angle)
            ResultRow("光学倍率 β", lens.beta)
            ResultRow("检测精度", lens.acc)
            ResultRow("镜头分辨率", lens.lp)
        }

        AppCard(title = "光圈与进光孔径") {
            SegTabs(listOf("计算光圈值", "计算进光孔径"), apMode) { apMode = it }
            InputRow("焦距 f", "mm", apF, { apF = it })
            InputRow(
                label = "光圈值 F",
                unit = "F",
                value = apA,
                onValueChange = { apA = it },
                autoTag = if (apMode == 0) "自动" else ""
            )
            InputRow(
                label = "进光孔径 D",
                unit = "mm",
                value = apD,
                onValueChange = { apD = it },
                autoTag = if (apMode == 1) "自动" else ""
            )
            NoteBox("按 F = f ÷ D 互换：光圈值越大进光孔径越小，景深越深、进光量越少。")
        }

        AppCard(title = "景深计算") {
            InputRow("焦距 f", "mm", dofF, { dofF = it })
            InputRow("光圈值 F", "F", dofA, { dofA = it })
            InputRow("对焦距离 L", "mm", dofL, { dofL = it })
            InputRow("容许弥散圆 δ", "mm", dofD, { dofD = it })

            RowDivider()
            ResultRow("前景深 ▲L1", dof.front)
            ResultRow("后景深 ▲L2", dof.back)
            ResultRow("总景深 ▲L", dof.total, emphasis = true)
            NoteBox("▲L1 = FδL² ÷ (f² + FδL)，▲L2 = FδL² ÷ (f² − FδL)，总景深为两者之和。")
        }

        AppCard(title = "接圈 / 物距变化量") {
            SegTabs(listOf("计算接圈值", "计算物距"), rgMode) { rgMode = it }
            InputRow("焦距 f", "mm", rgF, { rgF = it })
            InputRow(
                label = "接圈值 R",
                unit = "mm",
                value = rgR,
                onValueChange = { rgR = it },
                autoTag = if (rgMode == 0) "自动" else ""
            )
            InputRow(
                label = "物距 WD",
                unit = "mm",
                value = rgWd,
                onValueChange = { rgWd = it },
                autoTag = if (rgMode == 1) "自动" else ""
            )

            RowDivider()
            ResultRow("接圈值 R", ring.rOut, emphasis = true)
            ResultRow("像距（f + R）", ring.v)
            ResultRow("加接圈后物距", ring.wdOut)
            ResultRow("放大倍率", ring.mag)
            NoteBox("薄透镜公式 1/f = 1/L + 1/L'：接圈加长像距，物距随之缩短、放大倍率提升。")
        }
    }
}
