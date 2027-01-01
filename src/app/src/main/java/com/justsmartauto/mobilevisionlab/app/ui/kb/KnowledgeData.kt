package com.justsmartauto.mobilevisionlab.app.ui.kb

import androidx.annotation.DrawableRes
import com.justsmartauto.mobilevisionlab.app.R

/**
 * 知识卡片的行内片段：<b> → bold，<code> → code（等宽）。
 * 生成自 index.html 的 KB_DATA，勿手工改写。
 */
data class KbSpan(val text: String, val bold: Boolean = false, val code: Boolean = false)

/** 知识卡片的内容块，对应 index.html 受限 HTML 片段里的每种标签。 */
sealed interface KbBlock {
    data class Heading(val text: String, val level: Int) : KbBlock
    data class Paragraph(val spans: List<KbSpan>) : KbBlock
    data class Quote(val lines: List<String>) : KbBlock
    data class Bullets(val items: List<List<KbSpan>>) : KbBlock
    data class Figure(@DrawableRes val image: Int, val caption: String?) : KbBlock
    data class Table(val header: List<String>, val rows: List<List<String>>) : KbBlock
}

/** 一篇知识图文（title + 按顺序渲染的块）。 */
data class KbArticle(val title: String, val blocks: List<KbBlock>)

/** 三个页签的知识库数据（index.html KB_DATA 的 18 篇 / 46 张插图）。 */
object KnowledgeData {
    val camera: List<KbArticle> = listOf(
        KbArticle(
            "选型常识 01 · 检测 0.5 mm 缺陷能直接选相机吗",
            listOf(
                KbBlock.Quote(listOf("工业相机选型｜01/10", "一个尺寸，还缺五组现场条件。")),
                KbBlock.Heading("五组现场条件", 3),
                KbBlock.Figure(R.drawable.kb_001, "五组现场条件示意图"),
                KbBlock.Table(listOf("条件", "需要明确的内容"), listOf(listOf("缺陷", "宽度、方向、对比度"), listOf("视野", "水平、垂直、余量"), listOf("位置", "中心、边缘、高低差"), listOf("运动", "速度、曝光、同步"), listOf("验收", "漏检、误检、样本"))),
                KbBlock.Heading("核心结论", 3),
                KbBlock.Paragraph(listOf(KbSpan("同为 0.5 mm，黑点和低对比划伤的成像条件不同。"))),
                KbBlock.Paragraph(listOf(KbSpan("先定义目标，再估算像素。"))),
                KbBlock.Paragraph(listOf(KbSpan("先弄清要看见什么，再问需要多少像素。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("概念示意｜实际能力以现场拍样验证"))),
            )
        ),
        KbArticle(
            "选型常识 03 · 先算最小缺陷，再谈像素",
            listOf(
                KbBlock.Quote(listOf("工业相机选型｜03/10", "有效水平视野 450 mm；关键宽度 0.5 mm；暂按 5 像素覆盖")),
                KbBlock.Heading("1. 明确观察场景与最小缺陷", 3),
                KbBlock.Paragraph(listOf(KbSpan("确定相机的有效水平视野与需要检出的最小缺陷。"))),
                KbBlock.Figure(R.drawable.kb_002, "视野与最小缺陷示意图"),
                KbBlock.Heading("2. 根据最小缺陷计算像素尺寸", 3),
                KbBlock.Paragraph(listOf(KbSpan("让一个关键宽度由 5 个像素覆盖，计算每像素代表的实际尺寸："))),
                KbBlock.Paragraph(listOf(KbSpan("0.5 mm ÷ 5 = 0.1 mm/像素", bold = true))),
                KbBlock.Heading("3. 根据视野计算所需像素", 3),
                KbBlock.Paragraph(listOf(KbSpan("用有效水平视野除以每像素的实际尺寸，得到所需的水平像素数："))),
                KbBlock.Paragraph(listOf(KbSpan("450 mm ÷ 0.1 mm/像素 = 4500 水平像素", bold = true))),
                KbBlock.Heading("选型风险提示", 3),
                KbBlock.Bullets(listOf(listOf(KbSpan("4500 只是水平有效像素的示意下限；不是相机总像素，也不是检出保证。", bold = true)))),
                KbBlock.Heading("还需综合考虑", 3),
                KbBlock.Bullets(listOf(listOf(KbSpan("垂直视野")), listOf(KbSpan("定位余量")), listOf(KbSpan("镜头")), listOf(KbSpan("光源")), listOf(KbSpan("真实样本")))),
                KbBlock.Heading("核心结论", 3),
                KbBlock.Paragraph(listOf(KbSpan("计算给出候选范围，拍样决定最终配置。", bold = true))),
            )
        ),
        KbArticle(
            "选型常识 05 · 镜头看不清，高像素还有用吗",
            listOf(
                KbBlock.Quote(listOf("工业相机选型｜05/10", "从传感器适配，到视场边缘细节。")),
                KbBlock.Heading("1. 相机—镜头—工件的成像关系", 3),
                KbBlock.Paragraph(listOf(KbSpan("镜头把工件的光学信息投影到传感器上，成像质量同时受到覆盖范围、工作距离、景深和像差的影响。"))),
                KbBlock.Figure(R.drawable.kb_003, "相机镜头工件成像关系"),
                KbBlock.Paragraph(listOf(KbSpan("图内标注：传感器覆盖、传感器、相机、镜头、目标视野、景深、工件距离、工件。"))),
                KbBlock.Heading("2. 中心清晰，边缘可能失焦", 3),
                KbBlock.Paragraph(listOf(KbSpan("即使传感器被完全覆盖，镜头在视场边缘处也可能出现分辨率下降、对比度降低。"))),
                KbBlock.Figure(R.drawable.kb_004, "视场中心与边缘对比"),
                KbBlock.Bullets(listOf(listOf(KbSpan("视场中心（清晰）与视场边缘（失焦）对比，反映中心与边缘质量差异。")))),
                KbBlock.Heading("3. 畸变影响尺寸测量", 3),
                KbBlock.Paragraph(listOf(KbSpan("镜头的光学畸变会使图像产生几何变形，测量尺寸时需要评估并进行标定。"))),
                KbBlock.Figure(R.drawable.kb_005, "畸变对比示意图"),
                KbBlock.Bullets(listOf(listOf(KbSpan("畸变小：几何关系准确。")), listOf(KbSpan("存在畸变：边缘尺寸偏差。")))),
                KbBlock.Heading("4. 景深决定可用的清晰范围", 3),
                KbBlock.Paragraph(listOf(KbSpan("只有在景深范围内的物体才能保持足够清晰。当工件表面存在高度差时，需要选择合适的镜头以获得足够的景深。"))),
                KbBlock.Figure(R.drawable.kb_006, "景深示意图"),
                KbBlock.Heading("5. 传感器需要被正确覆盖", 3),
                KbBlock.Paragraph(listOf(KbSpan("镜头的成像圈应覆盖整个传感器，否则边缘会出现暗角、模糊或分辨率下降，影响整体成像质量。"))),
                KbBlock.Figure(R.drawable.kb_007, "传感器覆盖示意图"),
                KbBlock.Heading("核心结论", 3),
                KbBlock.Paragraph(listOf(KbSpan("更多像素不会恢复镜头已经丢失的细节。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("概念示意｜实际能力以现场拍样验证"))),
            )
        ),
        KbArticle(
            "选型常识 07 · 工件在移动，照片为什么会拖",
            listOf(
                KbBlock.Quote(listOf("位移、曝光、照明与触发是一组问题。", "工业相机选型 | 07/10")),
                KbBlock.Heading("① 曝光期间工件发生了位移", 3),
                KbBlock.Paragraph(listOf(KbSpan("相机曝光时，工件仍在运动，成像过程中不同位置的光同时叠加，就会在图像上形成拖影。"))),
                KbBlock.Paragraph(listOf(KbSpan("运动速度 × 有效曝光时间 ≈ 曝光期间位移", bold = true))),
                KbBlock.Figure(R.drawable.kb_008, "曝光期间位移示意"),
                KbBlock.Heading("② 缩短曝光可减轻拖影", 3),
                KbBlock.Paragraph(listOf(KbSpan("有效曝光时间越短，曝光期间的位移越小，拖影就越轻，但需要更强的照明以获得足够的亮度。"))),
                KbBlock.Bullets(listOf(listOf(KbSpan("长时间曝光：拖影明显")), listOf(KbSpan("缩短曝光时间：拖影减轻")))),
                KbBlock.Figure(R.drawable.kb_009, "缩短曝光对比"),
                KbBlock.Heading("③ 触发同步让曝光更可控", 3),
                KbBlock.Paragraph(listOf(KbSpan("通过位置或编码器等信号触发相机，使曝光时刻与工件位置对应，减少不确定的相对运动。"))),
                KbBlock.Figure(R.drawable.kb_010, "触发同步波形"),
                KbBlock.Heading("④ 全局快门与卷帘快门的成像差异", 3),
                KbBlock.Paragraph(listOf(KbSpan("全局快门在同一时刻对整个画面曝光，适合运动场场景；卷帘快门按行依次曝光，在特定运动与照明条件下可能产生形变。"))),
                KbBlock.Table(listOf("快门类型", "曝光方式", "成像特点"), listOf(listOf("全局快门", "整个画面同时曝光", "形状保持一致，减少运动形变"), listOf("卷帘快门", "按行依次曝光", "在快速运动或非均匀照明下可能产生形变"))),
                KbBlock.Figure(R.drawable.kb_011, "快门成像差异"),
                KbBlock.Paragraph(listOf(KbSpan("快门选择应在现场速度与照明条件下验证。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("概念示意｜实际能力以现场拍样验证"))),
            )
        ),
        KbArticle(
            "选型常识 08 · 面阵、多相机、线扫怎么选",
            listOf(
                KbBlock.Quote(listOf("看工件形态、运动和系统复杂度。", "工业相机选型 | 08/10")),
                KbBlock.Heading("① 单台面阵：稳定整幅", 3),
                KbBlock.Paragraph(listOf(KbSpan("适合静止或单次触发的工件，一次拍摄获得完整图像。"))),
                KbBlock.Figure(R.drawable.kb_012, "单台面阵示意"),
                KbBlock.Paragraph(listOf(KbSpan("适用场景", bold = true))),
                KbBlock.Bullets(listOf(listOf(KbSpan("工件静止或间歇运动")), listOf(KbSpan("单次即可拍全，无需拼接")), listOf(KbSpan("结构相对简单，视野内放得下")))),
                KbBlock.Heading("② 多相机：分区与同步", 3),
                KbBlock.Paragraph(listOf(KbSpan("适合大尺寸工件或高分辨率需求，多台相机分区拍摄并留有重叠区域（区域A、重叠、区域B、重叠、区域C），通过同步拼接获得完整图像。"))),
                KbBlock.Figure(R.drawable.kb_013, "多相机拼接示意"),
                KbBlock.Paragraph(listOf(KbSpan("适用场景", bold = true))),
                KbBlock.Bullets(listOf(listOf(KbSpan("工件尺寸大，单相机视野不足")), listOf(KbSpan("需要更高的分辨率")), listOf(KbSpan("需多相机同步并进行图像拼接")))),
                KbBlock.Heading("③ 线扫：横向像素 + 纵向运动采样", 3),
                KbBlock.Paragraph(listOf(KbSpan("相机输出一行像素，工件随运动经过相机，逐行采集并拼接成二维图像，适合连续运动的工件。"))),
                KbBlock.Figure(R.drawable.kb_014, "线扫逐行采集示意"),
                KbBlock.Paragraph(listOf(KbSpan("适用场景", bold = true))),
                KbBlock.Bullets(listOf(listOf(KbSpan("工件连续匀速或稳定运动")), listOf(KbSpan("需要检测长度方向的连续表面")), listOf(KbSpan("适合长条形工件或卷材、带材")))),
                KbBlock.Heading("关键区别与因果关系", 3),
                KbBlock.Table(listOf("对比项", "单台面阵", "多相机", "线扫"), listOf(listOf("工件运动方式", "静止或间歇", "静止或间歇", "连续运动"), listOf("图像形成原理", "一次曝光获得整幅图像", "分区拍摄，拼接成整幅", "横向一行像素，随运动逐行拼接"), listOf("关键技术关注", "视野、分辨率、面阵帧率（幅/秒）", "相机同步、重叠区域、拼接精度、面阵帧率（幅/秒）", "编码器同步、拼接算法、数据量、线扫行频（行/秒）"))),
                KbBlock.Quote(listOf("重要说明：线扫第二维来自运动及逐行采样；速度变化时关注编码器同步、拼接与数据量。")),
                KbBlock.Paragraph(listOf(KbSpan("依据工件运动方式选择采集架构。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("概念示意｜实际能力以现场拍样验证"))),
            )
        ),
        KbArticle(
            "选型常识 09 · 黑白还是彩色？帧率还是行频",
            listOf(
                KbBlock.Quote(listOf("先分清检测信息和采集单位。", "工业相机选型 | 09/10")),
                KbBlock.Heading("① 黑白：灰度与纹理", 3),
                KbBlock.Paragraph(listOf(KbSpan("对亮度变化敏感，适合形状、纹理、表面缺陷等检测。图中示例为灰度纹理缺陷。"))),
                KbBlock.Figure(R.drawable.kb_015, "黑白灰度纹理"),
                KbBlock.Heading("② 彩色：真实颜色", 3),
                KbBlock.Paragraph(listOf(KbSpan("对颜色变化敏感，适合颜色识别、色差分选等检测。图中示例为颜色差异缺陷。"))),
                KbBlock.Figure(R.drawable.kb_016, "彩色真实颜色"),
                KbBlock.Quote(listOf("部分色彩差异可用黑白相机配特定照明呈现；", "需要真实辨色则测试彩色方案。")),
                KbBlock.Heading("③ 面阵帧率：幅/秒", 3),
                KbBlock.Paragraph(listOf(KbSpan("一次采集整幅画面，得到一张完整图像，以帧率表示采集速度（幅/秒）。"))),
                KbBlock.Figure(R.drawable.kb_017, "面阵帧率示意"),
                KbBlock.Heading("④ 线扫行频：行/秒", 3),
                KbBlock.Paragraph(listOf(KbSpan("每次采集一行图像，随工件移动逐行拼接，形成一幅连续的图像。采集速度以行频表示（行/秒）。"))),
                KbBlock.Figure(R.drawable.kb_018, "线扫行频示意"),
                KbBlock.Paragraph(listOf(KbSpan("帧率与行频对象不同，不能直接比数值。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("概念示意｜实际能力以现场拍样验证"))),
            )
        ),
        KbArticle(
            "选型常识 10 · 算完像素，还要怎样验收",
            listOf(
                KbBlock.Quote(listOf("纸面计算之后，做一次现场闭环。", "工业相机选型 | 10/10")),
                KbBlock.Heading("① 真实样本", 3),
                KbBlock.Paragraph(listOf(KbSpan("收集不同批次、不同状态的真实缺陷样本（批次A、批次B、批次C……）。"))),
                KbBlock.Figure(R.drawable.kb_019, "真实样本"),
                KbBlock.Heading("② 光学拍样", 3),
                KbBlock.Paragraph(listOf(KbSpan("按拟定配置进行成像，获取清晰、稳定的图像。"))),
                KbBlock.Figure(R.drawable.kb_020, "光学拍样"),
                KbBlock.Heading("③ 中心与边缘", 3),
                KbBlock.Paragraph(listOf(KbSpan("检查工件中心及四角位置（左上、右上、左下、右下与中心），验证全视野成像一致性。"))),
                KbBlock.Figure(R.drawable.kb_021, "中心与边缘"),
                KbBlock.Heading("④ 跨批次、跨速度", 3),
                KbBlock.Paragraph(listOf(KbSpan("在不同批次与不同运行速度（低速、中速、高速）下重复拍样，验证稳定性和适应性。"))),
                KbBlock.Figure(R.drawable.kb_022, "跨批次跨速度"),
                KbBlock.Heading("⑤ 独立样本评估", 3),
                KbBlock.Paragraph(listOf(KbSpan("使用未参与调参的独立样本进行评估，避免过拟合。"))),
                KbBlock.Figure(R.drawable.kb_023, "独立样本评估"),
                KbBlock.Heading("⑥ 分缺陷统计漏检与误检", 3),
                KbBlock.Paragraph(listOf(KbSpan("按缺陷类别统计漏检率和误检率，评估是否满足验收要求。"))),
                KbBlock.Table(listOf("缺陷类型", "样本数", "漏检率", "误检率"), listOf(listOf("划伤", "", "", ""), listOf("缺口", "", "", ""), listOf("污点", "", "", ""))),
                KbBlock.Heading("⑦ 锁定配置", 3),
                KbBlock.Paragraph(listOf(KbSpan("当各项指标满足约定标准后，锁定相机（型号与参数）、镜头（焦距与光圈）、光源（类型与角度）、曝光（亮度与时间）、算法（版本与参数）等配置，形成验收记录（结论与配置清单）。"))),
                KbBlock.Figure(R.drawable.kb_024, "锁定配置清单"),
                KbBlock.Quote(listOf("现场记录要素：记录视野、镜头、光源、曝光、样本范围、算法版本和统计口径。尺寸测量另需验证标定与误差。")),
                KbBlock.Paragraph(listOf(KbSpan("最终配置由真实样品和约定验收条件确定。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("概念示意｜实际能力以现场拍样验证"))),
            )
        ),
        KbArticle(
            "拓展阅读 · Anatomy：把一个概念造成会动的机器",
            listOf(
                KbBlock.Quote(listOf("FIG. 00 – ANATOMY ｜ A CLAUDE SKILL · MIT")),
                KbBlock.Paragraph(listOf(KbSpan("Anatomy 让 AI 发明一个“实物”，它的运转方式就是你要讲的原理，再用几十个精确零件，画成可交互的等轴测线框图。"))),
                KbBlock.Heading("FIG. 1 缓存键 = 一把弹子锁", 3),
                KbBlock.Figure(R.drawable.kb_025, "弹子锁等轴测图"),
                KbBlock.Paragraph(listOf(KbSpan("图中标注："))),
                KbBlock.Bullets(listOf(listOf(KbSpan("① 钥匙 = 输入", bold = true), KbSpan("：文件与依赖的哈希")), listOf(KbSpan("② 弹子", bold = true), KbSpan("：每一项输入")), listOf(KbSpan("③ 剪切线", bold = true), KbSpan("：全部对齐才转")), listOf(KbSpan("状态："), KbSpan("PINS 5/5 ALIGNED", code = true), KbSpan(" → "), KbSpan("CACHE HIT · 跳过重建", code = true), KbSpan("（HOVER 可交互）")))),
                KbBlock.Heading("02 它怎么画出来", 3),
                KbBlock.Paragraph(listOf(KbSpan("1. "), KbSpan("收集真实数据", bold = true), KbSpan("：尺寸 · 数量 · 阈值"))),
                KbBlock.Paragraph(listOf(KbSpan("2. "), KbSpan("发明一个物件", bold = true), KbSpan("：原理即运转方式"))),
                KbBlock.Paragraph(listOf(KbSpan("3. "), KbSpan("零件 + 几何", bold = true), KbSpan("：等轴测分层绘制"))),
                KbBlock.Paragraph(listOf(KbSpan("4. "), KbSpan("像评论家自检", bold = true), KbSpan("：放大检查接缝"))),
                KbBlock.Heading("03 三种输出", 3),
                KbBlock.Table(listOf("输出形态", "特点", "适用场景"), listOf(listOf("SVG（核心形态）", "四色明暗实体零件", "常规结构示意"), listOf("SVG + WebGL（线画不了的）", "火焰 · 水波 · 光与蒸汽", "非刚性/流体与光学效果"), listOf("3D β（真实转动）", "每帧重投影与着色", "需要真实机械转动的场景"))),
                KbBlock.Heading("安装与使用", 3),
                KbBlock.Paragraph(listOf(KbSpan("```bash"))),
                KbBlock.Paragraph(listOf(KbSpan("\$ npx skills add wheresryan22/anatomy -g"))),
                KbBlock.Paragraph(listOf(KbSpan("/anatomy 解释令牌桶限流器是怎么工作的"))),
                KbBlock.Paragraph(listOf(KbSpan("```"))),
                KbBlock.Paragraph(listOf(KbSpan("支持平台：Claude Code · Codex · OpenCode · Antigravity · MiniMax Code（零依赖 · MIT）"))),
            )
        ),
    )

    val precision: List<KbArticle> = listOf(
        KbArticle(
            "0.01 mm 是哪个精度？像素 / 重复 / 定位 / 测量",
            listOf(
                KbBlock.Quote(listOf("来源：工控测试技术 · 精度")),
                KbBlock.Paragraph(listOf(KbSpan("客户开口就要 "), KbSpan("0.01 mm", bold = true), KbSpan("，先别报价，先问清是重复、定位还是测量。四个词差一个数量级。以下按 "), KbSpan("2448 × 2048", bold = true), KbSpan("（500 万像素）相机算。"))),
                KbBlock.Heading("四个核心概念", 3),
                KbBlock.Heading("01 PIXEL · 像素精度", 4),
                KbBlock.Bullets(listOf(listOf(KbSpan("公式："), KbSpan("200 mm ÷ 2448 px = 0.082 mm/px", code = true)), listOf(KbSpan("说明：所有精度的地基。视野放大一倍，精度直接掉一半。")))),
                KbBlock.Heading("02 REPEAT · 重复精度", 4),
                KbBlock.Bullets(listOf(listOf(KbSpan("公式："), KbSpan("0.082 ÷ 8 = 0.010 mm", code = true)), listOf(KbSpan("说明：同一工件拍 30 次，坐标散多大。亚像素按 1/8 px 细分。")))),
                KbBlock.Heading("03 POSITION · 定位精度", 4),
                KbBlock.Bullets(listOf(listOf(KbSpan("公式："), KbSpan("0.010 × 3 = 0.03 mm", code = true)), listOf(KbSpan("说明：相机标定、畸变、机械臂定位误差逐级叠加，按重复精度的 3 倍报。")))),
                KbBlock.Heading("04 MEASURE · 测量精度", 4),
                KbBlock.Bullets(listOf(listOf(KbSpan("公式："), KbSpan("0.082 × 2.5 ≈ 0.2 mm", code = true)), listOf(KbSpan("说明：上下两条边各差 1 px，再加畸变，按 2~3 倍估。")))),
                KbBlock.Heading("算法", 3),
                KbBlock.Paragraph(listOf(KbSpan("1 px = 视野宽 ÷ 2448", code = true), KbSpan(" ｜ "), KbSpan("重复 = 1 px ÷ 8（亚像素）", code = true), KbSpan(" ｜ "), KbSpan("可承诺 = 重复 × 3", code = true))),
                KbBlock.Heading("参考对照表", 3),
                KbBlock.Table(listOf("视野宽（mm）", "1 px（mm）", "重复（±mm）", "可承诺（±mm）"), listOf(listOf("80", "0.033", "0.004", "0.01"), listOf("200", "0.082", "0.010", "0.03"), listOf("400", "0.163", "0.020", "0.06"), listOf("800", "0.327", "0.041", "0.12"), listOf("1200", "0.490", "0.061", "0.18"))),
                KbBlock.Quote(listOf("视野大一倍，精度掉一半。这是光学，不是算法能救的。")),
            )
        ),
        KbArticle(
            "一个像素，在工件上覆盖多大？",
            listOf(
                KbBlock.Quote(listOf("工业相机选型｜02/10", "把有效视野映射到图像像素。")),
                KbBlock.Heading("视野与像素的映射", 3),
                KbBlock.Figure(R.drawable.kb_026, "视野与像素映射示意图"),
                KbBlock.Paragraph(listOf(KbSpan("图中标注了垂直视野（待定）、有效水平视野和水平有效像素，并区分了两个容易混淆的概念："))),
                KbBlock.Bullets(listOf(listOf(KbSpan("物方采样间隔（mm/像素）", bold = true), KbSpan("：工件上一个像素对应的实际尺寸。")), listOf(KbSpan("传感器像元尺寸（μm）", bold = true), KbSpan("：相机芯片上单个像元的物理尺寸。")))),
                KbBlock.Heading("计算关系与注意事项", 3),
                KbBlock.Paragraph(listOf(KbSpan("1. "), KbSpan("水平物方采样间隔 = 有效水平视野 ÷ 水平有效像素。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("2. 工件上的 mm/像素，"), KbSpan("不等于", bold = true), KbSpan("芯片上的像元尺寸。"))),
                KbBlock.Heading("核心结论", 3),
                KbBlock.Paragraph(listOf(KbSpan("先确认两个方向的视野与有效像素。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("概念示意｜实际能力以现场拍样验证"))),
            )
        ),
        KbArticle(
            "机械定位误差传递链",
            listOf(
                KbBlock.Figure(R.drawable.kb_027, "机械定位误差传递链3D示意图"),
                KbBlock.Heading("误差传递链环节（沿机械结构流向）", 3),
                KbBlock.Paragraph(listOf(KbSpan("1. "), KbSpan("基准误差", bold = true), KbSpan("：来源于直线导轨与安装基准面。"))),
                KbBlock.Paragraph(listOf(KbSpan("2. "), KbSpan("传动误差", bold = true), KbSpan("：来源于滚珠丝杠、螺母及联轴传动机构，沿传动链向后传递。"))),
                KbBlock.Paragraph(listOf(KbSpan("3. "), KbSpan("工装误差", bold = true), KbSpan("：来源于夹具/工装安装板与定位销等定位元件。"))),
                KbBlock.Paragraph(listOf(KbSpan("4. "), KbSpan("定位误差", bold = true), KbSpan("：工件/滑台在定位配合处产生的综合位置偏差。"))),
                KbBlock.Paragraph(listOf(KbSpan("5. "), KbSpan("末端误差", bold = true), KbSpan("：最终传递到末端执行器（机械手爪/夹爪）的位置误差。"))),
                KbBlock.Quote(listOf("注：原图顶部标题横幅文字存在乱码（字形伪文字），图中箭头依次标注了“基准误差 → 传动误差 → 工装误差 → 定位误差 / 末端误差”的逐级传递关系，且在导轨与传动部位也重复标有“传动误差”“末端误差”。")),
                KbBlock.Heading("误差组聚合曲线", 3),
                KbBlock.Figure(R.drawable.kb_028, "误差组聚合曲线图"),
                KbBlock.Paragraph(listOf(KbSpan("右上方曲线图标题为“误差组聚合”，纵轴刻度约为 0～190（含 10、20、40、50、80、190 等刻度），横轴标注数值刻度，图中以蓝色填充曲线与上方细曲线展示多组误差叠加/聚合后的分布趋势。"))),
            )
        ),
    )

    val defect: List<KbArticle> = listOf(
        KbArticle(
            "外观缺陷检测难点二 · 产品本体带来的干扰",
            listOf(
                KbBlock.Quote(listOf("制造业 · 表面瑕疵检测")),
                KbBlock.Paragraph(listOf(KbSpan("外观缺陷检测的第二大类难点来自"), KbSpan("产品本体", bold = true), KbSpan("本身，主要包括以下三个方面："))),
                KbBlock.Paragraph(listOf(KbSpan("1. "), KbSpan("自带纹理", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("2. "), KbSpan("曲面弧度", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("3. "), KbSpan("反光不均", bold = true))),
                KbBlock.Figure(R.drawable.kb_029, "金属件表面划伤示例"),
                KbBlock.Paragraph(listOf(KbSpan("弯矶智能 · 工业视觉实战拆解"))),
            )
        ),
        KbArticle(
            "难点 01 · 产品自带纹理误报",
            listOf(
                KbBlock.Quote(listOf("正常纹路天天被当成缺陷，误报的头号来源")),
                KbBlock.Heading("痛点问题", 3),
                KbBlock.Paragraph(listOf(KbSpan("铸件、磨砂面、拉丝金属、皮革、编织面、注塑流纹，基材自带纹理和划痕、气孔、脏污长得太像。边缘一跳变就报警，整屏都是红框。"))),
                KbBlock.Figure(R.drawable.kb_030, "自带纹理被大量误框为缺陷的示例"),
                KbBlock.Heading("解决方案", 3),
                KbBlock.Paragraph(listOf(KbSpan("1. "), KbSpan("采样合格件", bold = true), KbSpan("：攒一批合格件，各批次各模号各拍几十张。"))),
                KbBlock.Paragraph(listOf(KbSpan("2. "), KbSpan("只学正常", bold = true), KbSpan("：只学正常不学缺陷，重建不回去的就是缺陷（异常检测/重建思路）。"))),
                KbBlock.Paragraph(listOf(KbSpan("3. "), KbSpan("频域滤波", bold = true), KbSpan("：规律纹理在频域滤掉，真缺陷自己冒出来。"))),
                KbBlock.Paragraph(listOf(KbSpan("4. "), KbSpan("多重过滤", bold = true), KbSpan("：面积、对比度、连续性三重过滤，小噪点不算。"))),
                KbBlock.Heading("价值展现", 3),
                KbBlock.Table(listOf("指标", "数值"), listOf(listOf("误报率", "32% → 3%"), listOf("复检量", "↓ 90%"), listOf("冷启动所需图", "50 张"))),
                KbBlock.Heading("真实案例", 3),
                KbBlock.Paragraph(listOf(KbSpan("华东某汽车铝合金压铸厂 · 变速箱壳体", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("误报 32% 降到 2.8%，漏检 0.4%，复检 3 人减到 1 人。"))),
                KbBlock.Paragraph(listOf(KbSpan("弯矶智能 · 项目实测数据，换产线需重新标定"))),
            )
        ),
        KbArticle(
            "难点 02 · 曲面与弧度",
            listOf(
                KbBlock.Quote(listOf("明暗差得比缺陷还大，2D 相机天生吃亏")),
                KbBlock.Heading("痛点问题", 3),
                KbBlock.Bullets(listOf(listOf(KbSpan("弧面、球面、异形件，中间亮两边暗")), listOf(KbSpan("高光把划痕糊平，暗区把噪声放大")), listOf(KbSpan("曲率一变反射就变，差两度拍出来是两张图")))),
                KbBlock.Figure(R.drawable.kb_031, "弧面金属件示例"),
                KbBlock.Heading("解决方案", 3),
                KbBlock.Paragraph(listOf(KbSpan("1. "), KbSpan("均匀照明 + HDR", bold = true), KbSpan("：穹顶光、积分球，让光从各个方向来；暗区亮区各曝一次 HDR 合成。"))),
                KbBlock.Paragraph(listOf(KbSpan("2. "), KbSpan("三维形貌展开", bold = true), KbSpan("：结构光或激光轮廓仪取出形貌，按曲面摊平成平面图再检。"))),
                KbBlock.Paragraph(listOf(KbSpan("3. "), KbSpan("平场校正", bold = true), KbSpan("：标准件做光照基准，平场校正减掉明暗梯度。"))),
                KbBlock.Heading("价值展现", 3),
                KbBlock.Table(listOf("指标", "数值"), listOf(listOf("检出率", "99.2%"), listOf("过杀率", "↓ 80%"), listOf("一次装夹覆盖", "6 面"))),
                KbBlock.Heading("真实案例", 3),
                KbBlock.Paragraph(listOf(KbSpan("华南某 3C 厂 · 铝合金手机中框弧面", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("检出率 99.2%，过杀率 18% 降到 3.5%，节拍 2.4 秒每件。"))),
                KbBlock.Paragraph(listOf(KbSpan("弯矶智能 · 项目实测数据，换型号需重新标定"))),
            )
        ),
        KbArticle(
            "难点 03 · 表面反光不均",
            listOf(
                KbBlock.Quote(listOf("亮斑不是缺陷，但算法每次都认它是")),
                KbBlock.Heading("痛点问题", 3),
                KbBlock.Bullets(listOf(listOf(KbSpan("电镀、抛光、玻璃、覆膜件强反光")), listOf(KbSpan("镜面高光一块块糊在图上，比真缺陷还显眼")), listOf(KbSpan("姿态和批次差一点，亮斑位置跟着变")))),
                KbBlock.Figure(R.drawable.kb_032, "表面强反光与高光面板示例"),
                KbBlock.Heading("解决方案", 3),
                KbBlock.Paragraph(listOf(KbSpan("1. "), KbSpan("低角度暗场打光", bold = true), KbSpan("：平整面反射不进镜头，缺陷一散射就是亮点。"))),
                KbBlock.Paragraph(listOf(KbSpan("2. "), KbSpan("偏振滤光", bold = true), KbSpan("：光源加偏振片、镜头前加偏振片，滤掉镜面反光只留漫反射。"))),
                KbBlock.Paragraph(listOf(KbSpan("3. "), KbSpan("多光位合成", bold = true), KbSpan("：四光位依次连拍，缺陷每张都在、高光只在某几张，取最小值合成。"))),
                KbBlock.Heading("价值展现", 3),
                KbBlock.Table(listOf("指标", "数值"), listOf(listOf("检出率", "98.6%"), listOf("误报率", "↓ 85%"), listOf("单件节拍", "0.35 s"))),
                KbBlock.Heading("真实案例", 3),
                KbBlock.Paragraph(listOf(KbSpan("华东某家电厂 · 不锈钢覆膜面板", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("检出率 98.6%，误报 27% 降到 4%，替掉 4 个目检工位。"))),
                KbBlock.Paragraph(listOf(KbSpan("弯矶智能 · 项目实测数据，换膜材需重新验证"))),
            )
        ),
        KbArticle(
            "客户说“检测划伤”，为什么还不能直接开工",
            listOf(
                KbBlock.Quote(listOf("业务观察 01 / 12", "同样是痕迹，先统一标准与范围，才能做出正确判断")),
                KbBlock.Heading("同一块金属板的两处痕迹", 3),
                KbBlock.Paragraph(listOf(KbSpan("客户反馈“检测划伤”，但在开工前，需要先明确几个关键问题。同一块金属板上的两处痕迹（一处密集粗重、一处细浅轻微），外观表现和严重程度可能完全不同。"))),
                KbBlock.Figure(R.drawable.kb_033, "同一块金属板上的两处不同痕迹"),
                KbBlock.Heading("① 缺陷标准：什么算“划伤”？", 3),
                KbBlock.Paragraph(listOf(KbSpan("需要依据图纸、技术要求或验收标准，明确划伤的定义、尺寸限值与判定方法。"))),
                KbBlock.Figure(R.drawable.kb_034, "划伤的长度、宽度、深度及技术要求示意"),
                KbBlock.Bullets(listOf(listOf(KbSpan("不同产品、不同表面要求，划伤的判定标准可能不同。")), listOf(KbSpan("需要明确测量方法、取值方式和限值要求。")))),
                KbBlock.Heading("② 检测区域：不同位置是否同一标准？", 3),
                KbBlock.Paragraph(listOf(KbSpan("同一块零件上，不同区域的功能、外观要求可能不同，适用的检测标准也可能不同。图中将零件表面划分为"), KbSpan("功能面", bold = true), KbSpan("、"), KbSpan("过渡区域", bold = true), KbSpan("、"), KbSpan("非关键面", bold = true), KbSpan("。"))),
                KbBlock.Figure(R.drawable.kb_035, "功能面、过渡区域与非关键面划分示意"),
                KbBlock.Bullets(listOf(listOf(KbSpan("功能面、装配面、外观面可能有不同的验收要求。")), listOf(KbSpan("同一处痕迹，在不同区域可能得到不同的判定结果。")))),
                KbBlock.Heading("③ 可接受程度：需要返修还是报废？", 3),
                KbBlock.Paragraph(listOf(KbSpan("需要结合使用场景，判断该痕迹是否影响功能、安全或外观，是否在可接受范围内。"))),
                KbBlock.Figure(R.drawable.kb_036, "可接受程度评估流程"),
                KbBlock.Bullets(listOf(listOf(KbSpan("输入评估因素：功能影响、安全风险、外观要求、客户特殊要求。")), listOf(KbSpan("输出处理方向：可接受、返修处理、报废处理。")), listOf(KbSpan("不能仅凭“有划伤”就直接判定报废或返修。")), listOf(KbSpan("需评估实际影响，并结合客户与产报要求综合判断（原图文字为“产报要求”）。")))),
                KbBlock.Heading("④ 结果输出：是可疑痕迹还是最终结论？", 3),
                KbBlock.Paragraph(listOf(KbSpan("检测后需要明确输出内容：是记录可疑痕迹，还是根据标准给出最终判定，并形成书面结果。"))),
                KbBlock.Figure(R.drawable.kb_037, "结果输出流程"),
                KbBlock.Bullets(listOf(listOf(KbSpan("输出内容链条：检测记录（可疑痕迹）→ 尺寸测量数据 / 与标准比对 → 判定结论（合格 / 返修 / 报废）。")), listOf(KbSpan("检测记录只是发现问题的开始，不等于最终判定。")), listOf(KbSpan("需要形成可追溯的判定依据和书面结果。")))),
                KbBlock.Heading("总结", 3),
                KbBlock.Paragraph(listOf(KbSpan("先把质量语言写成可执行任务。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("明确标准、区域、可接受程度与结果输出，才能决定下一步怎么做。"))),
                KbBlock.Quote(listOf("概念示意；类别划分、标注规则与检测能力需按实际产品和验收要求验证。")),
            )
        ),
        KbArticle(
            "占了 5 个像素，为什么仍会漏检",
            listOf(
                KbBlock.Quote(listOf("工业相机选型｜04/10", "像素覆盖只是起点，成像对比才是证据。")),
                KbBlock.Heading("四种成像效果对比", 3),
                KbBlock.Figure(R.drawable.kb_038, "四种成像缺陷对比"),
                KbBlock.Table(listOf("成像情况", "表现"), listOf(listOf("高对比", "特征明显"), listOf("低对比", "差异不足"), listOf("边缘失焦", "细节模糊"), listOf("运动拖影", "缺陷被拉散"))),
                KbBlock.Paragraph(listOf(KbSpan("镜头、照明与运动会改变图像里的可见信息；5像素不是检出保证。", bold = true))),
                KbBlock.Heading("1. 镜头影响对比度", 3),
                KbBlock.Paragraph(listOf(KbSpan("不同镜头的解析力与像差会改变缺陷边缘的清晰度。"))),
                KbBlock.Figure(R.drawable.kb_039, "镜头示意图"),
                KbBlock.Heading("2. 照明影响可见性", 3),
                KbBlock.Paragraph(listOf(KbSpan("光照角度、方向与均匀性会改变缺陷与背景的对比。"))),
                KbBlock.Figure(R.drawable.kb_040, "照明示意图"),
                KbBlock.Heading("3. 运动影响成像质量", 3),
                KbBlock.Paragraph(listOf(KbSpan("相机与物体的相对运动可能导致拖影，削弱细节。"))),
                KbBlock.Figure(R.drawable.kb_041, "运动成像示意图"),
                KbBlock.Heading("核心结论", 3),
                KbBlock.Paragraph(listOf(KbSpan("用真实样本统计漏检和误检。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("概念示意｜实际能力以现场拍样验证"))),
            )
        ),
        KbArticle(
            "同一处划伤，换个角度打光会怎样",
            listOf(
                KbBlock.Quote(listOf("先让目标缺陷与正常背景分开。", "工业相机选型 | 06/10")),
                KbBlock.Heading("① 垂直照明：缺陷不明显", 3),
                KbBlock.Paragraph(listOf(KbSpan("光线从正上方照射，镜面反射回到相机，划伤与正常背景亮度接近。"))),
                KbBlock.Bullets(listOf(listOf(KbSpan("入射方向：垂直向下；表面反射：垂直向上回到相机")), listOf(KbSpan("正常背景与缺陷对比度："), KbSpan("低", bold = true)))),
                KbBlock.Figure(R.drawable.kb_042, "垂直照明示意"),
                KbBlock.Heading("② 斜向照明：缺陷更明显", 3),
                KbBlock.Paragraph(listOf(KbSpan("光线从侧上方照射，镜面反射方向发生改变，划伤产生明暗差，与背景形成对比。"))),
                KbBlock.Bullets(listOf(listOf(KbSpan("入射方向：侧上方斜射；表面反射：偏向另一侧")), listOf(KbSpan("正常背景与缺陷对比度："), KbSpan("高", bold = true)))),
                KbBlock.Figure(R.drawable.kb_043, "斜向照明示意"),
                KbBlock.Quote(listOf("特定照明可能突出某些表面缺陷；", "材质和缺陷不同，应分别拍样确认。")),
                KbBlock.Heading("③ 划伤：适合斜向照明", 3),
                KbBlock.Paragraph(listOf(KbSpan("表面细长、浅的划伤，斜向照明更容易形成明暗对比。"))),
                KbBlock.Figure(R.drawable.kb_044, "划伤斜向照明"),
                KbBlock.Heading("④ 凹坑：适合低角度照明", 3),
                KbBlock.Paragraph(listOf(KbSpan("表面有凹陷的缺陷，低角度照明能产生明显的阴影。"))),
                KbBlock.Figure(R.drawable.kb_045, "凹坑低角度照明"),
                KbBlock.Heading("⑤ 污渍：适合均匀照明", 3),
                KbBlock.Paragraph(listOf(KbSpan("表面颜色或反光差异的污渍，通常采用均匀照明更稳定。"))),
                KbBlock.Figure(R.drawable.kb_046, "污渍均匀照明"),
                KbBlock.Paragraph(listOf(KbSpan("光源的任务，是把要检的特征稳定显出来。", bold = true))),
                KbBlock.Paragraph(listOf(KbSpan("概念示意｜实际能力以现场拍样验证"))),
            )
        ),
    )

}
