package com.justsmartauto.mobilevisionlab.windows

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.justsmartauto.mobilevisionlab.core.Calc
import com.justsmartauto.mobilevisionlab.core.IsModel
import com.justsmartauto.mobilevisionlab.core.KnowledgeData

/** 页签 1 · 相机选型（面阵 / 线阵 + 实际选型校验 + 选型常识知识库）。 */
@Composable
fun CameraScreen() {
    var lineMode by rememberSaveable { mutableStateOf(false) }

    // 面阵输入
    var aFovW by rememberSaveable { mutableStateOf("120") }
    var aFovH by rememberSaveable { mutableStateOf("90") }
    var aAcc by rememberSaveable { mutableStateOf("0.09") }
    var aFps by rememberSaveable { mutableStateOf("60") }
    var aDist by rememberSaveable { mutableStateOf("50") }
    var aColor by rememberSaveable { mutableStateOf(0) }
    var aMotion by rememberSaveable { mutableStateOf(0) }

    // 线阵输入
    var lWidth by rememberSaveable { mutableStateOf("75") }
    var lAcc by rememberSaveable { mutableStateOf("0.02") }
    var lSpeed by rememberSaveable { mutableStateOf("1000") }
    var lDist by rememberSaveable { mutableStateOf("4") }
    var lColor by rememberSaveable { mutableStateOf(0) }

    // 实际选型校验
    var modelIdx by rememberSaveable { mutableStateOf(0) }
    var vPixW by rememberSaveable { mutableStateOf("1400") }
    var vPixH by rememberSaveable { mutableStateOf("1200") }
    var chipIdx by rememberSaveable { mutableStateOf(Calc.DEFAULT_CHIP_INDEX) }

    val n: (String) -> Double = { Calc.parseNum(it) }
    val area = Calc.area(
        fovW = n(aFovW), fovH = n(aFovH), acc = n(aAcc), fps = n(aFps), dist = n(aDist),
        color = aColor == 1, motion = aMotion == 1
    )
    val line = Calc.line(n(lWidth), n(lAcc), n(lSpeed), n(lDist), lColor == 1)
    val verify = Calc.verify(Calc.chipAt(chipIdx), n(vPixW), n(vPixH), n(aFovW))

    ContentColumn {
        AppCard(
            title = "工业相机选型",
            hint = "按视野与检测精度反推最小像素、数据量与推荐接口。"
        ) {
            SegTabs(listOf("面阵相机", "线阵相机"), if (lineMode) 1 else 0) { lineMode = it == 1 }

            if (!lineMode) {
                SectionCap("初步估算")
                TwoPane(
                    left = {
                        InputRow("视野宽 FOV", "mm", aFovW) { aFovW = it }
                        InputRow("视野高 FOV", "mm", aFovH) { aFovH = it }
                        InputRow("检测精度", "mm/px", aAcc) { aAcc = it }
                        InputRow("帧率要求", "fps", aFps) { aFps = it }
                    },
                    right = {
                        InputRow("通信距离", "m", aDist) { aDist = it }
                        SelectRow("颜色要求", listOf("黑白", "彩色"), aColor) { aColor = it }
                        SelectRow("拍照方式", listOf("静止", "运动"), aMotion) { aMotion = it }
                    }
                )

                RowDivider()
                TwoPane(
                    left = {
                        ResultRow("宽度方向最小像素", area.nw)
                        ResultRow("高度方向最小像素", area.nh)
                        ResultRow("最小总像素", area.n, emphasis = true)
                        ResultRow("相机像素（万 / MP）", area.mp)
                        ResultRow("单帧数据量", area.mb)
                    },
                    right = {
                        ResultRow("采集带宽", area.bw)
                        ResultRow("建议帧率", area.sugFps)
                        ResultRow("推荐接口", area.iface, emphasis = true)
                        ResultRow("曝光方式", area.exposure)
                        ResultRow("相机颜色", area.colorText)
                    }
                )
            } else {
                SectionCap("初步估算")
                TwoPane(
                    left = {
                        InputRow("扫描宽度", "mm", lWidth) { lWidth = it }
                        InputRow("检测精度", "mm/px", lAcc) { lAcc = it }
                        InputRow("运动速度", "mm/s", lSpeed) { lSpeed = it }
                    },
                    right = {
                        InputRow("通信距离", "m", lDist) { lDist = it }
                        SelectRow("颜色要求", listOf("黑白", "彩色"), lColor) { lColor = it }
                    }
                )

                RowDivider()
                TwoPane(
                    left = {
                        ResultRow("相机分辨率应不低于", line.px, emphasis = true)
                        ResultRow("所需行频", line.khz)
                        ResultRow("建议行频（+10%）", line.khzSug)
                    },
                    right = {
                        ResultRow("数据量", line.bw)
                        ResultRow("推荐接口", line.iface, emphasis = true)
                        ResultRow("相机颜色", line.colorText)
                    }
                )
                NoteBox("行频估算 = 运动速度 ÷ 检测精度；数据量按「水平像素 × 行频 × 1000 ÷ 1024²」计算，彩色按 3 通道 ×3。")
            }
        }

        AppCard(
            title = "相机实际选型校验",
            hint = "已知相机像素与靶面，核算像元、分辨率与实际精度。可下拉选择 In-Sight 8900 系列机型直接带出参数。"
        ) {
            val modelOptions = listOf("自定义") + Calc.IS_MODELS.map { it.display }
            TwoPane(
                left = {
                    SelectRow("机型预设", modelOptions, modelIdx) { idx ->
                        modelIdx = idx
                        if (idx > 0) {
                            val m: IsModel = Calc.IS_MODELS[idx - 1]
                            vPixW = Calc.fieldNum(m.pixW)
                            vPixH = Calc.fieldNum(m.pixH)
                            chipIdx = m.chipIndex
                        }
                    }
                    InputRow("像素宽", "px", vPixW) { vPixW = it }
                    InputRow("像素高", "px", vPixH) { vPixH = it }
                },
                right = {
                    SelectRow("芯片尺寸", Calc.CHIPS.map { it.display }, chipIdx, width = 240.dp) { chipIdx = it }
                }
            )

            RowDivider()
            TwoPane(
                left = {
                    ResultRow("靶面尺寸（宽×高）", verify.chipWh)
                    ResultRow("参考像元", verify.pixelSize, emphasis = true)
                    ResultRow("相机分辨率", verify.lp)
                },
                right = {
                    ResultRow("实际精度（按上方视野宽）", verify.realAcc)
                    ResultRow("实际像素", verify.realPix)
                }
            )
        }

        KnowledgeSection(
            title = "选型常识",
            hint = "工业相机选型的图文要点，点标题展开全文。",
            articles = KnowledgeData.camera
        )
    }
}
