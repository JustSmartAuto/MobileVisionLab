<p align="center">
  <img src="assets/prism.png" alt="移动视觉实验室 Logo" width="104" height="104">
</p>

# 移动视觉实验室 · Mobile Vision Lab

**一套机器视觉选型与计算工具，覆盖 Web、Android、Windows 与 iOS（规划中）。** 相机、镜头、光源选型，读码 PPM 换算，飞拍参数、旋转中心求解，外加精度与缺陷检测知识库——现场调试时掏出手机就能算，回到工位打开桌面端继续对参数。

计算逻辑只有一份（`core/` 共享模块），界面按平台各写：手机是触屏单页，桌面是多页签工作台。离线可用、无授权、无账号、不联网。

## 功能模块

| 页签 | 能做什么 |
|---|---|
| 相机选型 | 面阵/线阵「初步估算」（视野、精度、帧率、通信距离、颜色、拍照方式 → 最小像素、数据量、带宽、推荐接口、曝光方式）；「实际选型校验」支持靶面库与 **In-Sight 8900 系列机型预设**；底部「选型常识」8 篇图文 |
| 镜头选型 | 焦距 / FOV / WD 三模式互算、视场角、光学倍率、精度、lp/mm；光圈 ↔ 进光孔径；前后景深；接圈 ↔ 物距；**Cobra（19 款）/ WWK 大靶面远心（224 款）预设** |
| 精度 | 精度基础与误差传递：像素精度、重复精度、定位精度、测量精度与机械误差链，3 篇图文 |
| 缺陷检测 | 产品本体干扰（纹理、曲面、反光）、缺陷标准定义、成像对比度与打光角度，7 篇图文 |
| 光源 | 四步选型（形状 / 覆盖 / 颜色 / 角度）联动结论；明暗视场、点条背碗环同轴六种结构；色环与反射/偏振要点 |
| 读码 | PPM =（水平像素 × 模块 mm）÷ 视野 mm，附判定、最小可读 mil、反推像素/视野、mil 速查、工距对照与选型三要素（含原图） |
| 飞拍 | 限速求最大曝光、定曝光求最大速度（按允许拖影像素与运动方向换算） |
| 中心 | 三点定圆、两点 + 逆旋转角度定圆、绕点旋转 |

## 平台与产物

| 平台 | 位置 | 技术栈 | 构建 | 产物 |
|---|---|---|---|---|
| Web | [index.html](index.html) | 原生 HTML/CSS/JS，零依赖 | 直接打开或 `python -m http.server 8080` | 单文件，可加到主屏离线用 |
| Android | [src/](src) | Kotlin + Jetpack Compose（Material3） | `python build.py`（`--clean` 全量） | `dist/MobileVisionLab-<版本>-<时间戳>.apk` |
| Windows | [windows/](windows) | Compose Desktop（Compose Multiplatform 1.7.3） | `python windows/build.py` | `dist/MobileVisionLab-win-<版本>-<时间戳>.zip`（app image，**内嵌 JRE**） |
| iOS | [darwin/](darwin) | Compose Multiplatform（`MobileVisionLabKit` framework） | 需 macOS + Xcode：`./gradlew :darwin:linkDebugFrameworkIosSimulatorArm64` | 未在 Windows 上编译验证 |

Web 版是原型与最快迭代面；Android 版是主力交付形态；Windows 版面向工位长期使用，自带运行时，拷走即用。

## 架构

```
core/          纯 Kotlin 计算核心（commonMain，无 UI/平台依赖）
├─ Calc.kt            相机 / 镜头 / 光圈 / 景深 / 接圈 / 飞拍 / 旋转中心 / 读码 PPM
├─ LensPresets.kt     OPT Cobra 19 款 + WWK 远心 224 款
└─ KnowledgeData.kt   18 篇知识文章（camera 8 / precision 3 / defect 7）
src/           Android：8 个页签 + 知识页，独立 Gradle 构建
windows/       Windows：左侧页签 + 滚动内容区，jpackage 内嵌运行时
darwin/        iOS：DarwinApp() + MainViewController()，静态 framework
docs/          资料整理：数据手册、光学参数、知识页长图、上架方案
assets/        品牌图与读码页插图（knowledge/ 为知识页原图）
dist/          全部构建产物（已 gitignore）
```

三条原则：
1. **公式只有一份**：`core/` 是唯一真源，Web 的 `index.html` 内联 JS 与之逐条对齐（移植时用 202 组输出对拍验证）。
2. **界面各写各的**：触屏用卡片 + 底部页签，桌面用侧栏 + 宽表格，不强行做成同一套布局。
3. **先能离线**：没有任何网络请求、埋点与账号体系，计算全在本地。

## 版本与发布

- 当前版本 **27.1.1.8**（Android `versionCode 27010108`，包名 `com.justsmartauto.mobilevisionlab.app`）。
- release 使用固定证书签名：证书与口令在 [src/keystore/](src/keystore)（`mobilevisionlab-release.jks` + `keystore.properties`），签名 SHA-256 `cb7bf6d1…93eced`。**换证书会导致老用户无法覆盖升级**，如要公开仓库，务必把该目录移出并另存备份。
- APK / 压缩包等产物统一落 `dist/`，文件名带时间戳；`.gitignore` 已忽略 `*.apk`、`*.aab`、`dist/`、各平台构建目录与 `local.properties`。
- 安卓 minSdk 24 / targetSdk 34；Windows 端通过 Compose `nativeDistributions` 生成 app image（`runtime/` 内为 JDK 21 运行时）。

## 快速开始

```sh
# Web：直接打开，或起静态服务供手机同局域网访问
start index.html
python -m http.server 8080

# Android：出 APK（需 JDK 21，路径写在 src/gradle.properties）
python build.py            # 增量
python build.py --clean    # 全量

# Windows：出内嵌运行时的压缩包
python windows/build.py

# 共享核心单测（10 条公式断言）
gradlew.bat :core:jvmTest
```

两个与中文路径有关的环境坑（脚本内已处理）：JDK 21 启动器解析 `@argfile` 会丢中文字符（核心测试用 ASCII 镜像目录绕过）；Compose 的 jlink/jpackage 在中文路径下会静默失败（`windows` 的 `buildDirectory` 指向 `%LOCALAPPDATA%`，并关闭 `stripNativeCommands` 以保留 `java.exe`）。

## 项目由来

- 起点是 Windows 桌面工具 `机器视觉工具箱V4.0.exe`（自解压包，主程序 `MVHelper.exe`，C# / .NET Framework 4.8 / WinForms，带机器码 + 注册码授权与试用次数限制）。
- 功能梳理方式：`ilspycmd` 反编译 + 反射实例化主窗体遍历控件树取真实文案（程序做了字符串混淆），再逐段核对计算公式。
- 之后把同一套算法重写为 Web 单页，再抽出 `core/` 供 Android / Windows / iOS 复用——**同一套公式、更少的界面负担**。

计算模型（相机最小像素与接口查表、镜头 `f = WD × 靶面 / FOV`、景深 `ΔL = FδL²/(f² ± FδL)`、接圈薄透镜互换、飞拍 `t = 精度 × 拖影像素 / 速度`、旋转中心三点外接圆与 `R = (d/2)/sin(θ/2)`、读码 `PPM = 像素 × 模块 ÷ 视野`）在 `core/Calc.kt` 中逐条落地，Web 版 `index.html` 保留同一份实现便于对照。

## 文档与技能

- [docs/In-Sight-8900-数据手册.md](docs/In-Sight-8900-数据手册.md)：康耐视 In-Sight 8900 数据手册的中文整理版（含 28 张配图）。
- [docs/应用商店上架实施方案.md](docs/应用商店上架实施方案.md)：国内安卓商店 / Google Play / App Store 的上架差距清单、6 阶段实施步骤、MVP 勾选表与合规话术。
- `docs/公众号-*.md`：SensoPart 与度申科技的 Wafer ID 读码方案整理（保留 30 张原文配图）。
- `docs/` 下另有 OPT 测量系统与 Cobra 镜头资料整理、精度/缺陷检测/相机选型知识页长图，以及与机型对应的光学参数表（`*.xlsx`）。
- [.trae/skills/wenshushu-upload/SKILL.md](.trae/skills/wenshushu-upload/SKILL.md)：把构建产物打包上传文叔叔取分享链接的项目技能（APK/EXE 先打 zip 再传）。

## 说明

本项目仅迁移自有工具的计算能力与交互形态；知识库文章与配图来自公开资料整理，引用处保留原始出处，商业使用时请自行确认授权。Cognex、In-Sight、OPT、Cobra、WWK、Moritex 等为各自权利人的商标，文中提及仅用于说明选型对象，不表示存在隶属或授权关系。反编译仅用于梳理自有程序的功能与公式，不包含原程序的授权、加密与注册逻辑。

许可证见 [LICENSE](LICENSE)。
