package com.justsmartauto.mobilevisionlab.app.ui.lens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.justsmartauto.mobilevisionlab.app.Calc
import com.justsmartauto.mobilevisionlab.app.Chip
import com.justsmartauto.mobilevisionlab.app.ui.AppCard
import com.justsmartauto.mobilevisionlab.app.ui.InputRow
import com.justsmartauto.mobilevisionlab.app.ui.NoteBox
import com.justsmartauto.mobilevisionlab.app.ui.RowDivider
import com.justsmartauto.mobilevisionlab.app.ui.ResultRow
import com.justsmartauto.mobilevisionlab.app.ui.SectionCap
import com.justsmartauto.mobilevisionlab.app.ui.SegTabs
import com.justsmartauto.mobilevisionlab.app.ui.SelectRow
import java.util.Locale

private const val PRESET_INFO_DEFAULT =
    "可选 OPT Cobra 定焦（19 款）或 WWK 大靶面远心（224 款）型号，自动带入靶面、焦距/倍率与 WD 等参数。"

@Composable
fun LensScreen() {
    val n: (String) -> Double = { Calc.parseNum(it) }
    val colors = MaterialTheme.colorScheme

    // 1. 相机参数
    var pixW by rememberSaveable { mutableStateOf("2448") }
    var pixH by rememberSaveable { mutableStateOf("2048") }
    var chipIdx by rememberSaveable { mutableStateOf(Calc.DEFAULT_CHIP_INDEX) }

    // 镜头型号预设（Cobra / WWK）：选中后按 index.html 的 lnPreset 逻辑带入参数
    var presetKey by rememberSaveable { mutableStateOf("") }
    var presetLabel by rememberSaveable { mutableStateOf("") }
    var presetInfo by rememberSaveable { mutableStateOf(PRESET_INFO_DEFAULT) }
    var presetChipName by rememberSaveable { mutableStateOf("") }
    var presetChipW by rememberSaveable { mutableStateOf("") }
    var presetChipH by rememberSaveable { mutableStateOf("") }
    var showPresetDialog by rememberSaveable { mutableStateOf(false) }

    val chip: Chip = if (presetChipW.isNotEmpty() && presetChipH.isNotEmpty()) {
        Chip(presetChipName, presetChipW.toDouble(), presetChipH.toDouble())
    } else {
        Calc.chipAt(chipIdx)
    }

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

    // 与 index.html 的 lnPreset change 处理逐条对应
    fun applyPreset(key: String) {
        presetKey = key
        if (key.isEmpty()) {
            presetLabel = ""
            presetChipName = ""
            presetChipW = ""
            presetChipH = ""
            presetInfo = PRESET_INFO_DEFAULT
            return
        }
        if (key[0] == 'c') {
            val m = LensPresets.cobra[key.substring(1).toInt()]
            presetLabel = m.model + "（f=" + Calc.plainNum(m.focal) + "mm）"
            presetChipName = if (m.chip == "COB9") "Cobra 1/1.8″(∅9)" else "Cobra 2/3″(∅11)"
            presetChipW = if (m.chip == "COB9") "7.2" else "8.8"
            presetChipH = if (m.chip == "COB9") "5.4" else "6.6"
            mode = 1
            wd = Calc.fieldNum(m.minWd)
            fl = Calc.fieldNum(m.focal)
            apF = Calc.fieldNum(m.focal)
            apA = Calc.fieldNum(m.aperture)
            presetInfo = m.model + "：焦距 " + Calc.plainNum(m.focal) + " mm，光圈 " + m.apertureText +
                "，最小 WD " + Calc.plainNum(m.minWd) + " mm。" + m.note +
                "。已按最小 WD 与标称焦距计算对应 FOV。"
        } else {
            val m = LensPresets.wwk[key.substring(1).toInt()]
            presetLabel = m.model + "（β=" + Calc.plainNum(m.beta) + "×）"
            presetChipName = "WWK CCD ∅" + Calc.plainNum(m.ccdDia) + "mm"
            presetChipW = Calc.fieldNum(Math.round(0.8 * m.ccdDia * 1000) / 1000.0)
            presetChipH = Calc.fieldNum(Math.round(0.6 * m.ccdDia * 1000) / 1000.0)
            mode = 1
            wd = Calc.fieldNum(m.wd)
            fl = trimmedFixed(m.wd * m.beta, 4)
            val fovDia = m.ccdDia / m.beta
            presetInfo = m.model + "：物方远心，放大倍率 β=" + Calc.plainNum(m.beta) + "×，WD=" +
                m.wdText + " mm，支持 CCD ∅" + Calc.plainNum(m.ccdDia) + "mm，标称物方视场 Φ" +
                fixedString(fovDia, 2) + " mm（表值 " + m.fovTable + "），像方 F/# " + m.fnum +
                "，MTF30 " + m.mtf30 + " lp/mm，接口 " + m.mount +
                "。注：远心镜头按等效关系焦距栏折算为 WD×β=" +
                fixedString(m.wd * m.beta, 2) + " mm，仅用于互算视场与倍率。"
        }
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
            if (presetChipName.isEmpty()) {
                SelectRow("芯片尺寸", Calc.CHIPS.map { it.display }, chipIdx) { chipIdx = it }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "芯片尺寸",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        presetChipName + "（" + presetChipW + "×" + presetChipH + "）",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            RowDivider()
            ResultRow("靶面尺寸（宽×高）", lens.chipWh)
            ResultRow("像元尺寸", lens.pixelSize)
            ResultRow("总像素", lens.pixels)
        }

        AppCard {
            SectionCap("镜头型号预设（Cobra / WWK 远心）")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "品牌与型号",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .width(208.dp)
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.outline, RoundedCornerShape(10.dp))
                        .clickable { showPresetDialog = true }
                        .padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (presetLabel.isEmpty()) "自定义（不预设）" else presetLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text("▾", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
            NoteBox(presetInfo)

            RowDivider()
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

    if (showPresetDialog) {
        LensPresetDialog(
            selectedKey = presetKey,
            onDismiss = { showPresetDialog = false },
            onPick = { key ->
                applyPreset(key)
                showPresetDialog = false
            }
        )
    }
}

/** 对应 JS 的 toFixed(d)：按固定小数位输出（不裁掉末尾 0）。 */
private fun fixedString(v: Double, d: Int): String =
    if (!v.isFinite()) "—" else String.format(Locale.US, "%.${d}f", v)

/** 对应 JS 的 Number((v).toFixed(d)) 再写回输入框：裁掉末尾 0。 */
private fun trimmedFixed(v: Double, d: Int): String {
    val s = fixedString(v, d)
    return if (s.contains('.')) s.trimEnd('0').trimEnd('.') else s
}

/* ================= 型号预设选择弹层（224 项走搜索过滤，不用长下拉） ================= */

@Composable
private fun LensPresetDialog(
    selectedKey: String,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val q = query.trim().lowercase(Locale.US)
    val cobra = if (q.isEmpty()) LensPresets.cobra.withIndex().toList()
    else LensPresets.cobra.withIndex().filter { it.value.model.lowercase(Locale.US).contains(q) }
    val wwk = if (q.isEmpty()) LensPresets.wwk.withIndex().toList()
    else LensPresets.wwk.withIndex().filter { it.value.model.lowercase(Locale.US).contains(q) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("镜头型号预设", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall,
                    placeholder = {
                        Text(
                            "搜索型号，如 COB / WWK / 0085",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                LazyColumn(modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)) {
                    item {
                        PresetOption(
                            label = "自定义（不预设）",
                            current = selectedKey.isEmpty()
                        ) { onPick("") }
                    }
                    item { PresetGroupHeader("OPT Cobra 定焦镜头（" + cobra.size + "）") }
                    items(cobra.size) { i ->
                        val m = cobra[i]
                        PresetOption(
                            label = m.value.model + "（f=" + Calc.plainNum(m.value.focal) + "mm）",
                            current = selectedKey == "c" + m.index
                        ) { onPick("c" + m.index) }
                    }
                    item { PresetGroupHeader("COOLENS WWK 大靶面远心镜头（" + wwk.size + "）") }
                    items(wwk.size) { i ->
                        val m = wwk[i]
                        PresetOption(
                            label = m.value.model + "（β=" + Calc.plainNum(m.value.beta) + "×）",
                            current = selectedKey == "w" + m.index
                        ) { onPick("w" + m.index) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
    )
}

@Composable
private fun PresetGroupHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 2.dp, top = 10.dp, bottom = 4.dp)
    )
}

@Composable
private fun PresetOption(label: String, current: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (current) colors.primary.copy(alpha = 0.10f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = if (current) colors.primary else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (current) {
            Text(
                "当前",
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}
