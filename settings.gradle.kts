// KMP 根构建：core（共享计算核心）+ windows（Compose Desktop）+ darwin（Compose Multiplatform iOS）
// 注意：安卓工程仍在 src/ 下独立构建（src/settings.gradle.kts），不纳入本构建，
// 以免影响 build.py 的 APK 流程。
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

rootProject.name = "MobileVisionLab-KMP"

include(":core")
include(":windows")
include(":darwin")
