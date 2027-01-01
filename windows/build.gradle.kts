import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

// jvmTarget 跟随当前 JDK 21（与 jpackage 打包用的运行时一致），不额外声明 toolchain。

// 仓库路径含中文（cameraTool机器视觉助手_...）：Compose 的 jlink/jpackage 通过 java 的 @argfile
// 传参，而 JDK 21 启动器无法正确解析 @argfile 里的非 ASCII 路径（同 :core 测试遇到的问题是同一个）。
// 这里把本模块的 build 目录放到纯 ASCII 路径，保证 jlink 生成 runtime 与 jpackage 打包都能正常完成。
// 产物位置：%LOCALAPPDATA%\MobileVisionLab-kmp-build\windows\compose\binaries\main\app\MobileVisionLab
val asciiBuildRoot: File = File(
    System.getenv("LOCALAPPDATA") ?: System.getProperty("java.io.tmpdir"),
    "MobileVisionLab-kmp-build/windows"
)
layout.buildDirectory.set(asciiBuildRoot)

dependencies {
    implementation(project(":core"))
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
}

compose.desktop {
    application {
        mainClass = "com.justsmartauto.mobilevisionlab.windows.MainKt"

        nativeDistributions {
            // 只出 AppImage：MSI 需要 WiX 工具链，这里不引入
            targetFormats(TargetFormat.AppImage)
            packageName = "MobileVisionLab"
            packageVersion = "27.1.1.8"
            description = "移动视觉实验室 · 机器视觉工具箱桌面版"
            vendor = "JustSmartAuto"
            copyright = "© JustSmartAuto"
            // 内嵌运行时取 jpackage 默认的 jlink 结果（产物目录里的 runtime/），
            // 用户机器无需安装 JDK。这里显式列出 Compose Desktop / Skiko 需要的模块。
            modules(
                "java.desktop",
                "java.logging",
                "java.xml",
                "java.naming",
                "jdk.unsupported"
            )
            windows {
                menuGroup = "MobileVisionLab"
                dirChooser = false
                perUserInstall = true
                shortcut = true
            }
        }
    }
}

// 默认的 jlinkArg 带 --strip-native-commands，会删掉 runtime/bin/java.exe。
// 这里用反射把插件的内部开关 stripNativeCommands 关掉，让内置运行时保留标准启动器
// （runtime/bin/java.exe、javaw.exe），便于自检「运行时确实内嵌且可独立启动」。
tasks.withType<org.jetbrains.compose.desktop.application.tasks.AbstractJLinkTask>().configureEach {
    val getter = javaClass.methods.firstOrNull { it.name.startsWith("getStripNativeCommands") }
    @Suppress("UNCHECKED_CAST")
    val strip = getter?.invoke(this) as? org.gradle.api.provider.Property<Boolean>
    strip?.set(false)
}
