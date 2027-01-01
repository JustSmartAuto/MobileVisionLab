package com.justsmartauto.mobilevisionlab.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 所有选型公式与数值格式化集中在这里，逐段对应 index.html 内的同名函数
 * （calcArea / calcLine / calcLens / calcAperture / calcDof / calcRing /
 *   calcFly / calcReader / calcRot3 / calcRot2 / calcRotPoint / paintLight）。
 *
 * 本文件由安卓端 app/Calc.kt 逐行搬到 commonMain：公式与数值一字未改，
 * 仅把 java.math.BigDecimal / java.text.DecimalFormat / String.format 换成了
 * 等价的纯 Kotlin 实现（见 fmt / big / fieldNum / group），以便 JVM 与 iOS 共用。
 */
object Calc {

    /* ================= 常量与数据 ================= */

    const val MB_UNIT = 1048576.0
    const val MIL_MM = 0.0254

    /** 靶面尺寸库（迁移自 ChipSize.xlsx，1/4″ ~ 1.2″ + In-Sight 8900 系列靶面） */
    val CHIPS: List<Chip> = listOf(
        Chip("1/4\"", 3.2, 2.4),
        Chip("1/3\"", 4.8, 3.6),
        Chip("1/2.5\"", 5.76, 4.29),
        Chip("1/2.3\"", 6.16, 4.62),
        Chip("1/2\"", 6.4, 4.8),
        Chip("1/1.8\"", 7.18, 5.32),
        Chip("2/3\"", 8.8, 6.6),
        Chip("1\"", 12.8, 9.6),
        Chip("1.2\"", 14.08, 10.56),
        Chip("IS8900 靶面", 2.192, 1.644),
        Chip("IS8902 靶面", 5.261, 3.288),
        Chip("IS8905 靶面", 6.708, 5.612),
        Chip("IS8912 靶面", 11.223, 8.22)
    )

    const val DEFAULT_CHIP_INDEX = 5

    /** In-Sight 8900 系列机型预设（数据手册 IS8900DS-CN-04-2025）：靶面 = 像元 2.74 μm × 像素数 */
    val IS_MODELS: List<IsModel> = listOf(
        IsModel("8900", 800.0, 600.0, 9, "In-Sight 8900M/C"),
        IsModel("8902", 1920.0, 1200.0, 10, "In-Sight 8902M/C"),
        IsModel("8905", 2448.0, 2048.0, 11, "In-Sight 8905M/C"),
        IsModel("8912", 4096.0, 3000.0, 12, "In-Sight 8912M/C")
    )

    val STD_RES: List<StdRes> = listOf(
        StdRes(752, 480, "0.4 MP"),
        StdRes(1280, 1024, "1.3 MP"),
        StdRes(1600, 1200, "2 MP"),
        StdRes(2048, 1536, "3 MP"),
        StdRes(2448, 2048, "5 MP")
    )

    val MIL_PRESETS = listOf(3.0, 5.0, 7.5, 10.0, 15.0, 20.0)

    /* ================= 格式化 ================= */

    private val TRAIL_ZERO = Regex("(\\.\\d*?)0+$")
    private val TRAIL_DOT = Regex("\\.$")

    fun chipAt(index: Int): Chip = CHIPS.getOrElse(index) { CHIPS.last() }

    fun group(n: Long): String {
        val negative = n < 0
        val digits = (if (negative) -n else n).toString()
        val sb = StringBuilder()
        digits.forEachIndexed { index, ch ->
            if (index > 0 && (digits.length - index) % 3 == 0) sb.append(',')
            sb.append(ch)
        }
        return if (negative) "-$sb" else sb.toString()
    }

    /** HALF_UP（远离零）取整，等价于 BigDecimal.setScale(d, RoundingMode.HALF_UP) 的取整步骤。 */
    private fun roundHalfUp(v: Double): Long =
        if (v >= 0) floor(v + 0.5).toLong() else -floor(-v + 0.5).toLong()

    private fun pow10(d: Int): Double {
        var r = 1.0
        repeat(d) { r *= 10.0 }
        return r
    }

    /** 把数值按 d 位小数输出（末位 0 保留），用于后续裁剪。 */
    private fun fixedPlain(v: Double, d: Int): String {
        if (d <= 0) return roundHalfUp(v).toString()
        val n = roundHalfUp(v * pow10(d))
        val negative = n < 0
        val a = if (negative) -n else n
        val scale = pow10(d).toLong()
        val intPart = a / scale
        val frac = (a % scale).toString().padStart(d, '0')
        return (if (negative) "-" else "") + intPart + "." + frac
    }

    /**
     * 对应 JS 的 f(x, d)：小数位裁剪；|x| ≥ 1000 时取整并加千分位。
     * 舍入按 HALF_UP 与 JS toFixed 的行为一致（例如 1.005 → "1"、999.999(0位) → "1000"）。
     */
    fun fmt(x: Double, d: Int = 2): String {
        if (!x.isFinite()) return "—"
        var v = x
        if (abs(v) < 1e-12) v = 0.0
        if (abs(v) >= 1000) return group(v.roundToLong())
        var s = fixedPlain(v, d)
        s = TRAIL_ZERO.replace(s, "$1")
        s = TRAIL_DOT.replace(s, "")
        return s
    }

    /** 对应 JS 的 big(x)：取整 + 千分位。 */
    fun big(x: Double): String {
        if (!x.isFinite()) return "—"
        return group(x.roundToLong())
    }

    /** 对应 JS 的 setVal()：写回输入框时的数值文本（保留 3 位小数，去掉多余的 0）。 */
    fun fieldNum(v: Double): String {
        if (!v.isFinite()) return ""
        val k = (v * 1000.0).roundToLong()
        val r = k / 1000.0
        if (abs(r) < 1e-12) return "0"
        if (k % 1000L == 0L) return (k / 1000L).toString()
        val negative = k < 0
        val a = if (negative) -k else k
        val frac = (a % 1000L).toString().padStart(3, '0').trimEnd('0')
        return (if (negative) "-" else "") + (a / 1000L) + "." + frac
    }

    /** 靶面宽高显示：与 JS 数值转字符串结果一致（3.2 / 5.76 / 2.192 …）。 */
    fun plainNum(v: Double): String {
        if (!v.isFinite()) return "—"
        if (v == v.roundToLong().toDouble()) return v.roundToLong().toString()
        return v.toString()
    }

    /** 对应 JS 的 parseFloat：非法输入返回 NaN。 */
    fun parseNum(s: String): Double {
        val t = s.trim()
        if (t.isEmpty()) return Double.NaN
        t.toDoubleOrNull()?.let { return it }
        t.removeSuffix(".").toDoubleOrNull()?.let { return it }
        return Double.NaN
    }

    /* ================= 接口推荐（对齐原程序 P4HKjDrot 阈值） ================= */

    fun recommendInterface(mb: Double, dist: Double): String {
        if (!mb.isFinite() || !dist.isFinite() || mb <= 0 || dist <= 0) return "—"
        if (mb > 680 || dist > 100) return "10GigE / CoaXPress"
        if (dist <= 5) return if (mb <= 400) "USB3.0" else "Camera Link"
        if (dist <= 10) return if (mb <= 60) "IEEE 1394b" else "Camera Link"
        if (mb <= 100) return "GigE"
        return "10GigE / CoaXPress"
    }

    /* ================= 相机 · 面阵 ================= */

    data class AreaResult(
        val fovW: Double,
        val nw: String,
        val nh: String,
        val n: String,
        val mp: String,
        val mb: String,
        val bw: String,
        val sugFps: String,
        val iface: String,
        val exposure: String,
        val colorText: String
    )

    fun area(
        fovW: Double,
        fovH: Double,
        acc: Double,
        fps: Double,
        dist: Double,
        color: Boolean,
        motion: Boolean
    ): AreaResult {
        val nw = fovW / acc
        val nh = fovH / acc
        val n = nw * nh
        val mb = (if (color) n * 3 else n) / MB_UNIT
        val sugFps = fps * 1.1
        return AreaResult(
            fovW = fovW,
            nw = big(nw) + " px",
            nh = big(nh) + " px",
            n = big(n) + " px",
            mp = fmt(n / 1e4, 0) + " 万 / " + fmt(n / 1e6, 2) + " MP",
            mb = fmt(mb, 2) + " MB",
            bw = fmt(mb * sugFps, 1) + " MB/s",
            sugFps = fmt(sugFps, 0) + " fps",
            iface = recommendInterface(mb, dist),
            exposure = if (motion) "全局曝光（Global）" else "卷帘曝光（Rolling）",
            colorText = if (color) "彩色" else "黑白"
        )
    }

    /** 实际选型校验（实际精度沿用面阵卡片的视野宽） */
    data class VerifyResult(
        val chipWh: String,
        val pixelSize: String,
        val lp: String,
        val realAcc: String,
        val realPix: String
    )

    fun verify(chip: Chip, pixW: Double, pixH: Double, fovW: Double): VerifyResult {
        val pixelSizeUm = chip.w / pixW * 1000
        val total = pixW * pixH
        return VerifyResult(
            chipWh = plainNum(chip.w) + " × " + plainNum(chip.h) + " mm",
            pixelSize = fmt(pixelSizeUm, 2) + " μm",
            lp = fmt(1 / (2 * (chip.w / pixW)), 1) + " lp/mm",
            realAcc = fmt(fovW / pixW, 4) + " mm/px",
            realPix = big(total) + " px（" + fmt(total / 1e4, 0) + " 万）"
        )
    }

    /* ================= 相机 · 线阵 ================= */

    data class LineResult(
        val px: String,
        val khz: String,
        val khzSug: String,
        val bw: String,
        val iface: String,
        val colorText: String
    )

    fun line(width: Double, acc: Double, speed: Double, dist: Double, color: Boolean): LineResult {
        val px = width / acc
        val khz = speed / acc / 1000
        val mbps = (if (color) px * 3 else px) * khz * 1000 / MB_UNIT
        return LineResult(
            px = big(px) + " px（" + fmt(px / 1000, 1) + " K）",
            khz = fmt(khz, 2) + " KHz",
            khzSug = fmt(khz * 1.1, 2) + " KHz",
            bw = fmt(mbps, 1) + " MB/s",
            iface = recommendInterface(mbps, dist),
            colorText = if (color) "彩色" else "黑白"
        )
    }

    /* ================= 镜头 ================= */

    enum class LensMode { FOCAL, FOV, WD }

    data class LensResult(
        val chipWh: String,
        val pixelSize: String,
        val pixels: String,
        val fl: Double,
        val fovW: Double,
        val fovH: Double,
        val wd: Double,
        val fout: String,
        val fovOut: String,
        val wdOut: String,
        val angle: String,
        val beta: String,
        val acc: String,
        val lp: String
    )

    fun lens(
        chip: Chip,
        pixW: Double,
        pixH: Double,
        mode: LensMode,
        wdIn: Double,
        fovWIn: Double,
        fovHIn: Double,
        flIn: Double
    ): LensResult {
        var wd = wdIn
        var fovW = fovWIn
        var fovH = fovHIn
        var fl = flIn

        when (mode) {
            LensMode.FOCAL -> fl = wd * chip.h / fovH
            LensMode.FOV -> {
                fovH = wd * chip.h / fl
                fovW = chip.w / chip.h * fovH
            }
            LensMode.WD -> {
                wd = fl * fovH / chip.h
                fovW = chip.w / chip.h * fovH
            }
        }

        val acc = fovH / pixH
        val total = pixW * pixH
        return LensResult(
            chipWh = plainNum(chip.w) + " × " + plainNum(chip.h) + " mm",
            pixelSize = fmt(chip.w / pixW * 1000, 2) + " μm",
            pixels = big(total) + " px（" + fmt(total / 1e4, 0) + " 万）",
            fl = fl,
            fovW = fovW,
            fovH = fovH,
            wd = wd,
            fout = fmt(fl, 2) + " mm",
            fovOut = fmt(fovW, 1) + " × " + fmt(fovH, 1) + " mm",
            wdOut = fmt(wd, 1) + " mm",
            angle = fmt(2 * atan(chip.w / 2 / fl) * 180 / PI, 1) + "° / " +
                fmt(2 * atan(chip.h / 2 / fl) * 180 / PI, 1) + "°",
            beta = fmt(chip.h / fovH, 3) + "×",
            acc = fmt(acc, 4) + " mm/px",
            lp = fmt(1 / (2 * acc), 1) + " lp/mm"
        )
    }

    enum class ApertureMode { APERTURE, DIAMETER }

    /** F = f ÷ D 互换 */
    fun aperture(f: Double, apertureIn: Double, diameterIn: Double, mode: ApertureMode): Pair<Double, Double> {
        return if (mode == ApertureMode.APERTURE) {
            val d = diameterIn
            val a = f / d
            a to d
        } else {
            val a = apertureIn
            val d = f / a
            a to d
        }
    }

    data class DofResult(val front: String, val back: String, val total: String)

    /** ▲L1 = FδL² ÷ (f² + FδL)，▲L2 = FδL² ÷ (f² − FδL) */
    fun dof(f: Double, aperture: Double, l: Double, delta: Double): DofResult {
        val k = aperture * delta * l * l
        val den = f * f
        val front = k / (den + aperture * delta * l)
        val back = k / (den - aperture * delta * l)
        return DofResult(
            front = fmt(front, 2) + " mm",
            back = fmt(back, 2) + " mm",
            total = fmt(front + back, 2) + " mm"
        )
    }

    enum class RingMode { RING, WD }

    data class RingResult(
        val r: Double,
        val wd: Double,
        val rOut: String,
        val v: String,
        val wdOut: String,
        val mag: String
    )

    /** 薄透镜 1/f = 1/L + 1/L'，接圈后像距 L' = f + R */
    fun ring(f: Double, mode: RingMode, rIn: Double, wdIn: Double): RingResult {
        var r: Double
        var wd: Double
        if (mode == RingMode.RING) {
            wd = wdIn
            val v = 1 / (1 / f - 1 / wd)
            r = v - f
        } else {
            r = rIn
            val v2 = f + r
            wd = 1 / (1 / f - 1 / v2)
        }
        return RingResult(
            r = r,
            wd = wd,
            rOut = fmt(r, 2) + " mm",
            v = fmt(f + r, 2) + " mm",
            wdOut = fmt(wd, 1) + " mm",
            mag = fmt(r / f, 3) + "×"
        )
    }

    /* ================= 飞拍 ================= */

    data class FlyResult(
        val prec: String,
        val blur: String,
        val maxExpUs: String,
        val maxSpeed: String
    )

    fun fly(
        pixW: Double,
        pixH: Double,
        fovW: Double,
        fovH: Double,
        drag: Double,
        dirWidth: Boolean,
        speed: Double,
        expUs: Double
    ): FlyResult {
        val prec = if (dirWidth) fovW / pixW else fovH / pixH
        return FlyResult(
            prec = fmt(prec, 4) + " mm/px",
            blur = fmt(prec * drag, 4) + " mm",
            maxExpUs = fmt(prec * drag / speed * 1e6, 0) + " us",
            maxSpeed = fmt(prec * drag / expUs * 1e6, 1) + " mm/s"
        )
    }

    /* ================= 读码 ================= */

    enum class VerdictKind { NONE, OK, WARN, BAD }

    data class ReaderResult(
        val pxSize: String,
        val mod: String,
        val ppm: String,
        val verdict: String,
        val verdictKind: VerdictKind,
        val minMil: String,
        val maxFov: String
    )

    fun reader(pix: Double, fov: Double, mil: Double, target: Double): ReaderResult {
        val pxSizeRaw = fov / pix
        val modRaw = mil * MIL_MM
        val ppm = modRaw / pxSizeRaw

        val verdict: String
        val kind: VerdictKind
        if (!ppm.isFinite()) {
            verdict = "—"
            kind = VerdictKind.NONE
        } else if (ppm >= target) {
            verdict = "可稳定读取"
            kind = VerdictKind.OK
        } else if (ppm >= target * 0.85) {
            verdict = "临界，建议提升 PPM"
            kind = VerdictKind.WARN
        } else {
            verdict = "不足，易 No Read"
            kind = VerdictKind.BAD
        }

        return ReaderResult(
            pxSize = fmt(pxSizeRaw, 4) + " mm/px",
            mod = fmt(modRaw, 4) + " mm",
            ppm = fmt(ppm, 2),
            verdict = verdict,
            verdictKind = kind,
            minMil = fmt(target * pxSizeRaw / MIL_MM, 1) + " mil",
            maxFov = fmt(pix * modRaw / target, 1) + " mm"
        )
    }

    enum class ReverseMode { PIX, FOV }

    data class ReverseResult(
        val need: Double,
        val pix: Double,
        val fov: Double,
        val needPix: String,
        val std: String,
        val maxFov: String,
        val ppm: String
    )

    fun stdRes(px: Double): String {
        for (s in STD_RES) {
            if (s.px >= px) return "${s.px} × ${s.py}（${s.label}）"
        }
        return "≥ " + big(px) + " px（需更高分辨率）"
    }

    fun reverse(mode: ReverseMode, fovIn: Double, pixIn: Double, mil: Double, target: Double): ReverseResult {
        val mod = mil * MIL_MM
        var fov = fovIn
        var pix = pixIn
        val need: Double
        if (mode == ReverseMode.PIX) {
            need = fov * target / mod
            pix = need
        } else {
            fov = pix * mod / target
            need = pix
        }
        return ReverseResult(
            need = need,
            pix = pix,
            fov = fov,
            needPix = big(need) + " px",
            std = stdRes(need),
            maxFov = fmt(pix * mod / target, 1) + " mm",
            ppm = fmt(mod / (fov / pix), 2)
        )
    }

    /* ================= 中心 / 旋转 ================= */

    data class CircleResult(val center: String, val radius: String, val ok: Boolean)

    /** 三点定圆：外接圆圆心即旋转中心 */
    fun circleFrom3Points(
        x1: Double, y1: Double,
        x2: Double, y2: Double,
        x3: Double, y3: Double
    ): CircleResult {
        val a = 2 * (x1 - x2)
        val b = 2 * (y1 - y2)
        val c = 2 * (x1 - x3)
        val d = 2 * (y1 - y3)
        val e = x1 * x1 - x2 * x2 + y1 * y1 - y2 * y2
        val g = x1 * x1 - x3 * x3 + y1 * y1 - y3 * y3
        val det = a * d - b * c
        if (!det.isFinite() || abs(det) < 1e-9) {
            return CircleResult("三点共线", "—", false)
        }
        val cx = (e * d - b * g) / det
        val cy = (a * g - e * c) / det
        val r = sqrt((cx - x1) * (cx - x1) + (cy - y1) * (cy - y1))
        return CircleResult(fmt(cx, 3) + ", " + fmt(cy, 3), fmt(r, 3), true)
    }

    /** 两点 + 逆旋转角：R = (d/2) ÷ |sin(θ/2)|，圆心在弦的中垂线上 */
    fun circleFrom2Points(
        x1: Double, y1: Double,
        x2: Double, y2: Double,
        angDeg: Double
    ): CircleResult {
        val dx = x2 - x1
        val dy = y2 - y1
        val d = sqrt(dx * dx + dy * dy)
        val theta = angDeg * PI / 180
        val sinHalf = sin(theta / 2)
        if (!d.isFinite() || d < 1e-9 || abs(sinHalf) < 1e-9) {
            return CircleResult("参数无效", "—", false)
        }
        val r = (d / 2) / abs(sinHalf)
        val h = r * cos(theta / 2) * (if (theta >= 0) 1 else -1)
        val cx = (x1 + x2) / 2 - h * dy / d
        val cy = (y1 + y2) / 2 + h * dx / d
        return CircleResult(fmt(cx, 3) + ", " + fmt(cy, 3), fmt(r, 3), true)
    }

    /** 绕点旋转后的坐标 */
    fun rotatePoint(cx: Double, cy: Double, x: Double, y: Double, angDeg: Double): String {
        val t = angDeg * PI / 180
        val nx = (x - cx) * cos(t) - (y - cy) * sin(t) + cx
        val ny = (y - cy) * cos(t) + (x - cx) * sin(t) + cy
        return fmt(nx, 3) + ", " + fmt(ny, 3)
    }

    /* ================= 光源选型联动结论 ================= */

    data class LightState(
        val shape: String = "ok",
        val cover: String = "ok",
        val color: String = "orig",
        val angle: String = "high",
        val fov: String = "bright",
        val struct: String = "ring"
    )

    fun lightLabelShape(v: String) = if (v == "ok") "边缘清晰" else "边缘发虚"
    fun lightLabelCover(v: String) = if (v == "ok") "完整覆盖" else "有暗角"
    fun lightLabelColor(v: String) = when (v) {
        "red" -> "红光"
        "blue" -> "蓝光"
        else -> "原图（白光）"
    }

    fun lightLabelAngle(v: String) = when (v) {
        "0" -> "0° 环光（垂直）"
        "low" -> "低角度照明"
        "high" -> "高角度照明"
        else -> "90° 侧光"
    }

    fun lightAdvice(s: LightState): String {
        val tips = ArrayList<String>(4)
        tips += if (s.shape == "ok") {
            "形状：边缘过渡清晰，可继续用当前结构验证。"
        } else {
            "形状：边缘发虚说明角度不对，降低角度或改用条光/低角度环光，让缺陷产生定向散射。"
        }
        tips += if (s.cover == "ok") {
            "覆盖：光源已覆盖整个视野，仍建议留出约 20% 余量。"
        } else {
            "覆盖：存在暗角，需增大光源尺寸或提高安装高度，避免边缘照度不足。"
        }
        tips += when (s.color) {
            "orig" -> "颜色：白光通用性好，可先做基准图像再换单色光比较对比度。"
            "red" -> "颜色：红色单色光对红/暖色工件提亮明显，可配合红色滤光片压环境光。"
            else -> "颜色：蓝色单色光分辨率更高（波长更短），常用于金属表面细微划痕。"
        }
        tips += when (s.angle) {
            "0" -> "角度：0° 垂直环光适合平面字符与色差检测，会放大表面反光。"
            "low" -> "角度：低角度掠射可凸显划痕、毛刺与凹凸。"
            "high" -> "角度：高角度斜射兼顾均匀性与边缘，是外观检测的常用起点。"
            else -> "角度：90° 侧光近似掠射，用于边缘增强与轮廓提取。"
        }
        return tips.joinToString("")
    }

    data class DiagInfo(val title: String, val desc: String)

    val DIAG_FOV: Map<String, DiagInfo> = mapOf(
        "bright" to DiagInfo(
            "高角度照明 · 表面缺陷与字符",
            "明视场：光源与镜头同侧、高角度斜射，工件表面反射进入镜头，目标呈亮底深色特征，适合字符、划痕、外观检测。"
        ),
        "dark" to DiagInfo(
            "低角度掠射 · 划痕与凹凸",
            "暗视场：光源贴近工件低角度掠射，平整表面几乎不反光呈暗底，只有划痕、毛刺、凸起把光散射进镜头而发亮。"
        ),
        "back" to DiagInfo(
            "背光 · 轮廓与尺寸测量",
            "背光：光源置于工件背面，镜头只接收到透射光，工件成为纯黑剪影，边缘对比度最高，适合外形尺寸与有无检测。"
        )
    )

    val DIAG_STRUCT: Map<String, DiagInfo> = mapOf(
        "ring" to DiagInfo(
            "环光 · 通用均匀照明",
            "环光：环绕镜头一周，安装方便、均匀性尚可，是外观检测的默认选择；角度可选 0°/低角度/高角度。"
        ),
        "bar" to DiagInfo(
            "条光 · 侧向掠射/长条工件",
            "条光：长条光源单向照射，亮度高、指向性强，常用于划痕、边缘增强或配合线阵相机的长条视野。"
        ),
        "spot" to DiagInfo(
            "点光 · 小视野/局部高亮",
            "点光（同轴/聚光筒）：光束集中，适合小视野、远距离或需局部强照明的场合。"
        ),
        "dome" to DiagInfo(
            "碗光 · 弧面/高反光工件",
            "碗光（半球漫射）：光线经内壁多次漫反射后从各方向均匀照射，消除高反光与阴影，适合弧面、金属件。"
        ),
        "back" to DiagInfo(
            "背光 · 剪影测量",
            "背光：平行/漫射背光板置于工件下方，得到高对比剪影，用于外形尺寸、孔位、有无与轮廓缺陷检测。"
        ),
        "coax" to DiagInfo(
            "同轴光 · 镜面/平面检测",
            "同轴光：光线经半透半反镜与镜头同轴射向工件，镜面反射原路返回，适合平面、镜面、BGA/玻璃等。"
        )
    )
}

data class Chip(val name: String, val w: Double, val h: Double) {
    val display: String get() = "$name（${Calc.plainNum(w)}×${Calc.plainNum(h)}）"
}

data class IsModel(
    val code: String,
    val pixW: Double,
    val pixH: Double,
    val chipIndex: Int,
    val name: String
) {
    val display: String
        get() = "IS$code（${pixW.roundToLong()}×${pixH.roundToLong()}）"
}

data class StdRes(val px: Int, val py: Int, val label: String)
