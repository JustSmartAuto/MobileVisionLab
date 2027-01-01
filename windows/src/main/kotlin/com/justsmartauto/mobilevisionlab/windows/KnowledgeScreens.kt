package com.justsmartauto.mobilevisionlab.windows

import androidx.compose.runtime.Composable
import com.justsmartauto.mobilevisionlab.core.KnowledgeData

/** 页签 3 · 精度（知识库：精度基础与误差传递）。 */
@Composable
fun PrecisionScreen() {
    ContentColumn {
        KnowledgeSection(
            title = "精度基础与误差传递",
            hint = "区分像素精度、重复精度、定位精度与测量精度，理解视野、像元与机械误差对结果的影响。计算工具可配合「飞拍」「相机选型」页使用。",
            articles = KnowledgeData.precision,
            startExpanded = true
        )
    }
}

/** 页签 4 · 缺陷检测（知识库：缺陷检测要点）。 */
@Composable
fun DefectScreen() {
    ContentColumn {
        KnowledgeSection(
            title = "缺陷检测要点",
            hint = "围绕产品本体干扰（纹理、曲面、反光）、缺陷标准定义、成像对比度与打光角度，减少漏检与误报。打光方案可配合「光源」页验证。",
            articles = KnowledgeData.defect,
            startExpanded = true
        )
    }
}
