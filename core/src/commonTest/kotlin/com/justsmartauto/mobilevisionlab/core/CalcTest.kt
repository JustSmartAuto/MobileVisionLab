package com.justsmartauto.mobilevisionlab.core

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * 公式回归测试：期望值全部由 index.html 里的原始 JS 逻辑算出（node 对照），
 * 用于保证 Compose 版与 Web 版数值完全一致。
 */
class CalcTest {

    @Test
    fun cameraArea() {
        val r = Calc.area(120.0, 90.0, 0.09, 60.0, 50.0, color = false, motion = true)
        assertEquals("1,333 px", r.nw)
        assertEquals("1,000 px", r.nh)
        assertEquals("1,333,333 px", r.n)
        assertEquals("133 万 / 1.33 MP", r.mp)
        assertEquals("1.27 MB", r.mb)
        assertEquals("83.9 MB/s", r.bw)
        assertEquals("66 fps", r.sugFps)
        assertEquals("GigE", r.iface)
        assertEquals("全局曝光（Global）", r.exposure)
        assertEquals("黑白", r.colorText)

        val c = Calc.area(120.0, 90.0, 0.09, 120.0, 3.0, color = true, motion = false)
        assertEquals("3.81 MB", c.mb)
        assertEquals("503.5 MB/s", c.bw)
        assertEquals("132 fps", c.sugFps)
        assertEquals("USB3.0", c.iface)
        assertEquals("卷帘曝光（Rolling）", c.exposure)
    }

    @Test
    fun cameraVerify() {
        val v = Calc.verify(Calc.chipAt(5), 1400.0, 1200.0, 120.0)
        assertEquals("7.18 × 5.32 mm", v.chipWh)
        assertEquals("5.13 μm", v.pixelSize)
        assertEquals("97.5 lp/mm", v.lp)
        assertEquals("0.0857 mm/px", v.realAcc)
        assertEquals("1,680,000 px（168 万）", v.realPix)
    }

    @Test
    fun cameraLine() {
        val r = Calc.line(75.0, 0.02, 1000.0, 4.0, color = true)
        assertEquals("3,750 px（3.8 K）", r.px)
        assertEquals("50 KHz", r.khz)
        assertEquals("55 KHz", r.khzSug)
        assertEquals("536.4 MB/s", r.bw)
        assertEquals("Camera Link", r.iface)
    }

    @Test
    fun interfaceTable() {
        val cases = listOf(
            Triple(50.0, 3.0, "USB3.0"),
            Triple(400.0, 5.0, "USB3.0"),
            Triple(401.0, 5.0, "Camera Link"),
            Triple(50.0, 8.0, "IEEE 1394b"),
            Triple(120.0, 8.0, "Camera Link"),
            Triple(60.0, 10.0, "IEEE 1394b"),
            Triple(61.0, 10.0, "Camera Link"),
            Triple(50.0, 50.0, "GigE"),
            Triple(100.0, 20.0, "GigE"),
            Triple(101.0, 20.0, "10GigE / CoaXPress"),
            Triple(690.0, 3.0, "10GigE / CoaXPress"),
            Triple(50.0, 150.0, "10GigE / CoaXPress")
        )
        cases.forEach { (mb, dist, expect) ->
            // kotlin.test 的 assertEquals 是 (expected, actual, message)，与 JUnit 的 (message, expected, actual) 相反
            assertEquals(expect, Calc.recommendInterface(mb, dist), "mb=$mb dist=$dist")
        }
    }

    @Test
    fun lensModes() {
        val chip = Calc.chipAt(5)
        val focal = Calc.lens(chip, 2448.0, 2048.0, Calc.LensMode.FOCAL, 300.0, 100.0, 80.0, 16.0)
        assertEquals("7.18 × 5.32 mm", focal.chipWh)
        assertEquals("2.93 μm", focal.pixelSize)
        assertEquals("5,013,504 px（501 万）", focal.pixels)
        assertEquals("19.95 mm", focal.fout)
        assertEquals("100 × 80 mm", focal.fovOut)
        assertEquals("300 mm", focal.wdOut)
        assertEquals("20.4° / 15.2°", focal.angle)
        assertEquals("0.067×", focal.beta)
        assertEquals("0.0391 mm/px", focal.acc)
        assertEquals("12.8 lp/mm", focal.lp)
        assertEquals("19.95", Calc.fieldNum(focal.fl))

        val fov = Calc.lens(chip, 2448.0, 2048.0, Calc.LensMode.FOV, 300.0, 100.0, 80.0, 19.95)
        assertEquals("108 × 80 mm", fov.fovOut)
        assertEquals("107.97", Calc.fieldNum(fov.fovW))

        val wd = Calc.lens(chip, 2448.0, 2048.0, Calc.LensMode.WD, 300.0, 100.0, 80.0, 16.0)
        assertEquals("240.6 mm", wd.wdOut)
        assertEquals("108 × 80 mm", wd.fovOut)
        assertEquals("25.3° / 18.9°", wd.angle)
    }

    @Test
    fun apertureDofRing() {
        assertEquals("4", Calc.fieldNum(Calc.aperture(50.0, 4.0, 12.5, Calc.ApertureMode.APERTURE).first))
        assertEquals("12.5", Calc.fieldNum(Calc.aperture(50.0, 4.0, 12.5, Calc.ApertureMode.DIAMETER).second))

        val dof = Calc.dof(50.0, 2.8, 5000.0, 0.0035)
        assertEquals("96.12 mm", dof.front)
        assertEquals("99.96 mm", dof.back)
        assertEquals("196.08 mm", dof.total)

        val ring = Calc.ring(50.0, Calc.RingMode.RING, 16.67, 200.0)
        assertEquals("16.667", Calc.fieldNum(ring.r))
        assertEquals("16.67 mm", ring.rOut)
        assertEquals("66.67 mm", ring.v)
        assertEquals("200 mm", ring.wdOut)
        assertEquals("0.333×", ring.mag)

        val back = Calc.ring(50.0, Calc.RingMode.WD, 16.67, 200.0)
        assertEquals("199.97", Calc.fieldNum(back.wd))
        assertEquals("200 mm", back.wdOut)
    }

    @Test
    fun flyCapture() {
        val w = Calc.fly(2448.0, 2048.0, 300.0, 250.0, 0.5, true, 100.0, 2000.0)
        assertEquals("0.1225 mm/px", w.prec)
        assertEquals("0.0613 mm", w.blur)
        assertEquals("613 us", w.maxExpUs)
        assertEquals("30.6 mm/s", w.maxSpeed)

        val h = Calc.fly(2448.0, 2048.0, 300.0, 250.0, 0.5, false, 100.0, 2000.0)
        assertEquals("0.1221 mm/px", h.prec)
        assertEquals("0.061 mm", h.blur)
        assertEquals("610 us", h.maxExpUs)
        assertEquals("30.5 mm/s", h.maxSpeed)
    }

    @Test
    fun readerPpm() {
        val r = Calc.reader(1280.0, 100.0, 10.0, 2.5)
        assertEquals("0.0781 mm/px", r.pxSize)
        assertEquals("0.254 mm", r.mod)
        assertEquals("3.25", r.ppm)
        assertEquals("可稳定读取", r.verdict)
        assertEquals(Calc.VerdictKind.OK, r.verdictKind)
        assertEquals("7.7 mil", r.minMil)
        assertEquals("130 mm", r.maxFov)

        assertEquals(Calc.VerdictKind.WARN, Calc.reader(1280.0, 140.0, 10.0, 2.5).verdictKind)
        assertEquals(Calc.VerdictKind.BAD, Calc.reader(1280.0, 240.0, 10.0, 2.5).verdictKind)

        val small = Calc.reader(1280.0, 100.0, 3.0, 2.5)
        assertEquals("0.0762 mm", small.mod)
        assertEquals("0.98", small.ppm)
        assertEquals("39 mm", small.maxFov)

        val rev = Calc.reverse(Calc.ReverseMode.PIX, 100.0, 1280.0, 10.0, 2.5)
        assertEquals("984 px", rev.needPix)
        assertEquals("1280 × 1024（1.3 MP）", rev.std)
        assertEquals("100 mm", rev.maxFov)
        assertEquals("2.5", rev.ppm)
    }

    @Test
    fun rotationCenter() {
        val c3 = Calc.circleFrom3Points(1.0, 0.0, 0.0, 1.0, -1.0, 0.0)
        assertEquals("0, 0", c3.center)
        assertEquals("1", c3.radius)

        val c3b = Calc.circleFrom3Points(10.0, 20.0, 60.0, 15.0, 33.0, -12.0)
        assertEquals("34.591, 13.409", c3b.center)
        assertEquals("25.459", c3b.radius)

        val collinear = Calc.circleFrom3Points(0.0, 0.0, 1.0, 1.0, 2.0, 2.0)
        assertEquals("三点共线", collinear.center)
        assertEquals("—", collinear.radius)

        val c2 = Calc.circleFrom2Points(1.0, 0.0, 0.0, 1.0, 90.0)
        assertEquals("0, 0", c2.center)
        assertEquals("1", c2.radius)

        val c2neg = Calc.circleFrom2Points(1.0, 0.0, 0.0, 1.0, -90.0)
        assertEquals("1, 1", c2neg.center)
        assertEquals("1", c2neg.radius)

        val c2c = Calc.circleFrom2Points(120.0, 35.0, 95.0, 88.0, 45.0)
        assertEquals("43.523, 31.322", c2c.center)
        assertEquals("76.565", c2c.radius)

        assertEquals("0, 1", Calc.rotatePoint(0.0, 0.0, 1.0, 0.0, 90.0))
        assertEquals("149.641, 55.981", Calc.rotatePoint(100.0, 50.0, 140.0, 80.0, -30.0))
    }

    @Test
    fun numberFormatting() {
        assertEquals("0", Calc.fmt(0.0, 2))
        assertEquals("1", Calc.fmt(1.005, 2))
        assertEquals("1,235", Calc.fmt(1234.5678, 2))
        assertEquals("1000", Calc.fmt(999.999, 0))
        assertEquals("1,000", Calc.fmt(1000.0, 1))
        assertEquals("0", Calc.fmt(1e-7, 2))
        assertEquals("1,333", Calc.fmt(120.0 / 0.09, 0))
        assertEquals("0.333", Calc.fmt(1.0 / 3, 3))
        assertEquals("-12.35", Calc.fmt(-12.3456, 2))

        assertEquals("1", Calc.big(1.4))
        assertEquals("1,333,333", Calc.big(1333333.33))
        assertEquals("999", Calc.big(999.4))
        assertEquals("—", Calc.big(Double.NaN))

        assertEquals("16.667", Calc.fieldNum(16.6666666))
        assertEquals("200", Calc.fieldNum(200.0))
        assertEquals("", Calc.fieldNum(Double.NaN))
    }
}
