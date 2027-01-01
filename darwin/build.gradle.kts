import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

/**
 * iOS 侧（Compose Multiplatform）。
 * 只有 iOS 目标，且所有依赖都是 multiplatform 产物——桌面/JVM 相关依赖一律放在 :windows，
 * 因此本模块在 Windows 主机上可以正常配置（只是无法编译/链接 iOS，属主机限制）。
 *
 * 在 macOS + Xcode 上产出可被 Xcode 引用的 framework：
 *   ./gradlew :darwin:linkDebugFrameworkIosSimulatorArm64   模拟器（Apple Silicon）
 *   ./gradlew :darwin:linkDebugFrameworkIosArm64            真机
 *   ./gradlew :darwin:linkDebugFrameworkIosX64              Intel 模拟器
 */
kotlin {
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "MobileVisionLabKit"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core"))
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
        }
    }
}
