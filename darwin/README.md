# darwin · iOS（Compose Multiplatform）说明

本模块把 `:core` 的纯 Kotlin 计算核心接到 iOS 界面，界面用 Compose Multiplatform 编写
（`darwin/src/iosMain/.../App.kt`），对外暴露 `MainViewController()`。

> ⚠️ **当前开发机是 Windows，无法编译/链接 iOS 产物**。本模块在 Windows 上只能被 Gradle
> 正常配置（依赖全部是 multiplatform 产物，JVM/桌面相关依赖都留在 `:windows`，不会污染 iOS 配置），
> 编译与真机验证必须在 macOS + Xcode 上完成。

## 需要环境

- macOS 13+，Xcode 15+（含 Command Line Tools）
- JDK 17~23（本仓库根 `gradle.properties` 里写死了 Windows 的 JDK 21 路径，**在 macOS 上要先改/删掉** `org.gradle.java.home`）
- Kotlin/Native 工具链（首次 `link*` 会自动下载）

## 最小步骤

```bash
# 1. 在仓库根（有 settings.gradle.kts 的那一层）
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # 或任意 17~23
# 若 org.gradle.java.home 指向 Windows 路径，请先注释掉

# 2. 模拟器（Apple Silicon）
./gradlew :darwin:linkDebugFrameworkIosSimulatorArm64
#   Intel 机器：./gradlew :darwin:linkDebugFrameworkIosX64
#   真机：      ./gradlew :darwin:linkDebugFrameworkIosArm64

# 3. 产物
#   darwin/build/bin/iosSimulatorArm64/debugFramework/MobileVisionLabKit.framework
```

## 接进 Xcode

1. 新建 iOS App 工程（SwiftUI 或 UIKit 均可）。
2. Build Settings → Framework Search Paths 加上
   `$(SRCROOT)/../darwin/build/bin/iosSimulatorArm64/debugFramework`（真机换成 `iosArm64`）。
3. 在 Run Script（Build Phases 里放在最前）加入：
   ```bash
   cd "$SRCROOT/.."
   ./gradlew :darwin:embedAndSignAppleFrameworkForXcode
   ```
   （KMP 标准集成方式，需在 Xcode 里设置 `KOTLIN_PROJECT_PATH` 或直接在脚本里 cd 到仓库根）
4. Swift 侧：
   ```swift
   import UIKit
   import MobileVisionLabKit

   final class ViewController: UIViewController {
       override func viewDidLoad() {
           super.viewDidLoad()
           let vc = MainViewControllerKt.MainViewController()
           addChild(vc)
           vc.view.frame = view.bounds
           view.addSubview(vc.view)
           vc.didMove(toParent: self)
       }
   }
   ```

## 已写但未在本机验证的部分

- `darwin/build.gradle.kts` 的 iOS 目标 / framework 配置：只在 Windows 上验证了「可配置」，未实际 `link`。
- `App.kt` 全部 Compose 界面（8 个页签：相机选型 / 镜头选型 / 精度 / 缺陷检测 / 光源 / 读码 / 飞拍 / 中心）：
  公式全部来自已验证的 `:core`（同一份 `Calc`，10 条单测在 JVM 上通过），但 iOS 渲染、手势、
  输入法行为未在设备上验证。
- 知识库页在 iOS 上目前只渲染文字 / 表格 / 引用，插图位置显示为占位文字（未接入图片资源打包），
  与 Android / Windows 版的图文效果有差异。
- `MainViewController()` 的 `ComposeUIViewController` 集成方式与 Xcode 工程骨架：仅给出步骤说明，
  未生成 `.xcodeproj`。
