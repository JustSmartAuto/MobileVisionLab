package com.justsmartauto.mobilevisionlab.app.ui.rot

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
import com.justsmartauto.mobilevisionlab.app.ui.PairInputRow
import com.justsmartauto.mobilevisionlab.app.ui.RowDivider
import com.justsmartauto.mobilevisionlab.app.ui.ResultRow

@Composable
fun RotScreen() {
    val n: (String) -> Double = { Calc.parseNum(it) }

    // 三点定圆
    var x1 by rememberSaveable { mutableStateOf("1") }
    var y1 by rememberSaveable { mutableStateOf("0") }
    var x2 by rememberSaveable { mutableStateOf("0") }
    var y2 by rememberSaveable { mutableStateOf("1") }
    var x3 by rememberSaveable { mutableStateOf("-1") }
    var y3 by rememberSaveable { mutableStateOf("0") }

    val c3 = Calc.circleFrom3Points(n(x1), n(y1), n(x2), n(y2), n(x3), n(y3))

    // 两点定圆
    var ax1 by rememberSaveable { mutableStateOf("1") }
    var ay1 by rememberSaveable { mutableStateOf("0") }
    var ax2 by rememberSaveable { mutableStateOf("0") }
    var ay2 by rememberSaveable { mutableStateOf("1") }
    var ang2 by rememberSaveable { mutableStateOf("90") }

    val c2 = Calc.circleFrom2Points(n(ax1), n(ay1), n(ax2), n(ay2), n(ang2))

    // 绕点旋转
    var cx by rememberSaveable { mutableStateOf("0") }
    var cy by rememberSaveable { mutableStateOf("0") }
    var px by rememberSaveable { mutableStateOf("1") }
    var py by rememberSaveable { mutableStateOf("0") }
    var angP by rememberSaveable { mutableStateOf("90") }

    val rotated = Calc.rotatePoint(n(cx), n(cy), n(px), n(py), n(angP))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 12.dp)
    ) {
        AppCard(
            title = "三点计算旋转中心",
            hint = "同一特征在三个角度下的坐标，外接圆圆心即旋转中心。"
        ) {
            PairInputRow("第 1 点 X / Y", "/", x1, { x1 = it }, y1, { y1 = it })
            PairInputRow("第 2 点 X / Y", "/", x2, { x2 = it }, y2, { y2 = it })
            PairInputRow("第 3 点 X / Y", "/", x3, { x3 = it }, y3, { y3 = it })

            RowDivider()
            ResultRow("旋转中心", c3.center, emphasis = true)
            ResultRow("旋转半径", c3.radius)
        }

        AppCard(
            title = "两点计算旋转中心",
            hint = "已知旋转角（逆旋转为正），两点即可定圆心。"
        ) {
            PairInputRow("第 1 点 X / Y", "/", ax1, { ax1 = it }, ay1, { ay1 = it })
            PairInputRow("第 2 点 X / Y", "/", ax2, { ax2 = it }, ay2, { ay2 = it })
            InputRow("逆旋转角度", "°", ang2, { ang2 = it })

            RowDivider()
            ResultRow("旋转中心", c2.center, emphasis = true)
            ResultRow("旋转半径", c2.radius)
        }

        AppCard(title = "计算绕中心旋转之后的点") {
            PairInputRow("旋转中心 X / Y", "/", cx, { cx = it }, cy, { cy = it })
            PairInputRow("旋转前 X / Y", "/", px, { px = it }, py, { py = it })
            InputRow("旋转角度", "°", angP, { angP = it })

            RowDivider()
            ResultRow("旋转后坐标", rotated, emphasis = true)
        }
    }
}
