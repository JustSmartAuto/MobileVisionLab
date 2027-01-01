package com.justsmartauto.mobilevisionlab.windows

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.justsmartauto.mobilevisionlab.core.Calc

/** 页签 6 · 读码（PPM 计算 + 反推分辨率/视野 + 速查表）。 */
@Composable
fun ReaderScreen() {
    val n: (String) -> Double = { Calc.parseNum(it) }

    var rdPix by rememberSaveable { mutableStateOf("1280") }
    var rdFov by rememberSaveable { mutableStateOf("100") }
    var rdMil by rememberSaveable { mutableStateOf("10") }
    var rdTarget by rememberSaveable { mutableStateOf("2.5") }

    var revMode by rememberSaveable { mutableStateOf(0) }
    var revFov by rememberSaveable { mutableStateOf("100") }
    var revPix by rememberSaveable { mutableStateOf("1280") }
    var revMil by rememberSaveable { mutableStateOf("10") }
    var revTarget by rememberSaveable { mutableStateOf("2.5") }

    var milSel by rememberSaveable { mutableStateOf("10") }

    val main = Calc.reader(n(rdPix), n(rdFov), n(rdMil), n(rdTarget))
    val rev = Calc.reverse(
        if (revMode == 0) Calc.ReverseMode.PIX else Calc.ReverseMode.FOV,
        n(revFov), n(revPix), n(revMil), n(revTarget)
    )

    LaunchedEffect(revMode, rev.need) {
        if (revMode == 0) revPix = Calc.fieldNum(rev.need)
    }
    LaunchedEffect(revMode, rev.fov) {
        if (revMode == 1) revFov = Calc.fieldNum(rev.fov)
    }

    val verdictTone = when (main.verdictKind) {
        Calc.VerdictKind.OK -> Color(0xFF3F9B6E)
        Calc.VerdictKind.WARN -> Color(0xFFA8761F)
        Calc.VerdictKind.BAD -> MaterialTheme.colorScheme.error
        Calc.VerdictKind.NONE -> MaterialTheme.colorScheme.primary
    }

    ContentColumn {
        AppCard(
            title = "读码器 PPM 计算",
            hint = "PPM（每模块像素）决定能否读码：二维码建议 ≥ 2.5，一维码建议 ≥ 1.5。"
        ) {
            NoteBox("PPM =（读码器水平像素 × 条码模块尺寸 mm）÷ 水平视野宽度 mm")
            TwoPane(
                left = {
                    Spacer(Modifier.height(4.dp))
                    InputRow("读码器水平像素", "px", rdPix) { rdPix = it }
                    InputRow("水平视野 FOV", "mm", rdFov) { rdFov = it }
                    InputRow("模块尺寸", "mil", rdMil) { rdMil = it }
                    InputRow("目标 PPM", "PPM", rdTarget) { rdTarget = it }
                },
                right = {
                    FigureImage("img/ppm_formula.png", "PPM 计算公式")
                }
            )

            RowDivider()
            TwoPane(
                left = {
                    ResultRow("像素当量", main.pxSize)
                    ResultRow("模块尺寸", main.mod)
                    ResultRow("实际 PPM", main.ppm, emphasis = true)
                    ResultRow("读取判定", main.verdict, tone = verdictTone)
                },
                right = {
                    ResultRow("该配置最小可读", main.minMil)
                    ResultRow("PPM 达标的最大视野", main.maxFov)
                }
            )
            FigureImage("img/ppm_sample.jpg", "实测示例：Data Matrix 在 8.1 PPM 下的成像，模块边界仍可分辨")
        }

        AppCard(
            title = "反推分辨率 / 视野",
            hint = "先定最小 Mil 与目标 PPM，再决定要多少像素或能覆盖多大视野。"
        ) {
            SegTabs(listOf("计算所需像素", "计算最大视野"), revMode) { revMode = it }
            TwoPane(
                left = {
                    InputRow("水平视野 FOV", "mm", revFov) { revFov = it }
                    InputRow("水平像素", "px", revPix) { revPix = it }
                },
                right = {
                    InputRow("模块尺寸", "mil", revMil) { revMil = it }
                    InputRow("目标 PPM", "PPM", revTarget) { revTarget = it }
                }
            )

            RowDivider()
            TwoPane(
                left = {
                    ResultRow("所需水平像素", rev.needPix, emphasis = true)
                    ResultRow("建议分辨率档位", rev.std)
                },
                right = {
                    ResultRow("该像素可覆盖视野", rev.maxFov)
                    ResultRow("该配置 PPM", rev.ppm)
                }
            )
        }

        AppCard(title = "常用模块尺寸速查") {
            ChoiceChips(
                options = Calc.MIL_PRESETS.map { m ->
                    Calc.fieldNum(m) to (Calc.fieldNum(m) + " mil " + Calc.fmt(m * Calc.MIL_MM, 4) + " mm")
                },
                selected = milSel
            ) { key ->
                milSel = key
                val v = Calc.parseNum(key)
                if (v.isFinite()) {
                    rdMil = Calc.fieldNum(v)
                    revMil = Calc.fieldNum(v)
                }
            }
            NoteBox("1 mil = 0.0254 mm。点击可直接填入上面两张卡片的模块尺寸。")
        }

        AppCard(title = "工作距离与最小 Mil 对照", hint = "16 mm 镜头下，一维码最小模块与可读距离的对应关系。") {
            NoteBox("模块越小，需要的 PPM 越高、可读工作距离越短。先用「该配置最小可读」锁定 PPM，再按实际工距反推镜头焦距；距离不足时优先缩短工距或换更短焦镜头。")
            FigureImage("img/mil_fov_table.jpg", "16 mm 镜头下 1D 最小模块（mil）与读取距离（mm）对照表")
        }

        AppCard(title = "读码器选型三要素") {
            TwoPane(
                left = {
                    NoteBox("分辨率：像素越多、视野越小，PPM 越高；先定最小 Mil，再定 FOV，最后反推像素。")
                    FigureImage("img/ppm_fov.png", "传感器、镜头与视野的关系：PPM 由像素与视野共同决定")
                },
                right = {
                    NoteBox("照明：明场适合高对比标签与 DPM，暗场凸显点刻与激光码，碗光应对弧面与反光件。")
                    FigureImage("img/reader_lighting.png", "明场 / 暗场 / 碗光 三种照明下的读码效果对比")
                }
            )
            TwoPane(
                left = {
                    BulletText("镜头", "S/C 接口按工作距离与所需分辨率选型；自动对焦或液态镜头可适应工距变化。")
                    BulletText("对焦", "失焦会让边缘像素溢散，等效 PPM 下降，务必按实际工距调焦。")
                },
                right = {
                    BulletText("曝光", "动态读取时曝光过长会产生拖影，需与产线速度、拖影像素一起核算。")
                    BulletText("对比度", "条码与底色对比不足时，用更高 PPM 或单色光/滤光片补偿。")
                }
            )
        }
    }
}
