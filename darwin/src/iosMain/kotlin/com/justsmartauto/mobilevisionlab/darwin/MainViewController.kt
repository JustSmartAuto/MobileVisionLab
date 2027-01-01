package com.justsmartauto.mobilevisionlab.darwin

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/**
 * iOS 侧入口：Swift 侧调用 `MainViewControllerKt.MainViewController()` 得到一个
 * UIViewController（内部是 Compose 渲染树），直接放进 UIHostingController 或 window.rootViewController。
 */
fun MainViewController(): UIViewController = ComposeUIViewController { DarwinTheme { DarwinApp() } }
