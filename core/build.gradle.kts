plugins {
    id("org.jetbrains.kotlin.multiplatform")
}

kotlin {
    val jvmTarget = jvm()
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }

    // 仓库路径含中文（cameraTool机器视觉助手_...），而 JDK 21 的 java 启动器无法正确解析
    // Gradle 传给测试工作进程的 @argfile（~/.gradle/.tmp/gradle-worker-classpath*.txt）里的
    // 非 ASCII 路径，测试类会 ClassNotFoundException。这里把编译产物镜像到一段纯 ASCII 的
    // 临时目录，并放到测试 classpath 最前面，绕开启动器缺陷（编译产物本身仍在原路径）。
    val asciiRoot = File(System.getProperty("java.io.tmpdir"), "mvl-kmp-classes/jvm")
    val mirrorMain by tasks.registering(Sync::class) {
        from(jvmTarget.compilations.getByName("main").output.allOutputs)
        into(File(asciiRoot, "main"))
    }
    val mirrorTest by tasks.registering(Sync::class) {
        from(jvmTarget.compilations.getByName("test").output.allOutputs)
        into(File(asciiRoot, "test"))
    }

    tasks.named<Test>("jvmTest") {
        dependsOn(mirrorMain, mirrorTest)
        classpath = files(File(asciiRoot, "test"), File(asciiRoot, "main")) + classpath
    }
}
