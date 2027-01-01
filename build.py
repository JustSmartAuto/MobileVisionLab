#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
移动视觉实验室 · Android 构建脚本
=================================

一键构建 release APK 并复制到 dist/ 目录（文件名带时间戳）。

用法：
    python build.py              # 增量构建
    python build.py --clean      # 先清理再构建
    python build.py --verbose    # 输出完整 Gradle 日志

产物：
    dist/MobileVisionLab-<versionName>-<yyyyMMdd-HHmm>.apk
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import subprocess
import sys
import time
from pathlib import Path

# ---------------------------------------------------------------- 路径常量

ROOT = Path(__file__).resolve().parent          # MobileVisionLab/
SRC = ROOT / "src"                              # Gradle 工程根
DIST = ROOT / "dist"
APP_BUILD = SRC / "app" / "build.gradle.kts"
GRADLE_PROPS = SRC / "gradle.properties"
LOCAL_PROPS = SRC / "local.properties"
APK_OUT = SRC / "app" / "build" / "outputs" / "apk" / "release" / "app-release.apk"

IS_WINDOWS = os.name == "nt"
GRADLEW = SRC / ("gradlew.bat" if IS_WINDOWS else "gradlew")

# Gradle 8.x 支持的最高 JDK 主版本
MAX_JDK = 23
MIN_JDK = 17


class BuildError(RuntimeError):
    pass


# ---------------------------------------------------------------- 小工具

def log(msg: str) -> None:
    print(f"[build] {msg}", flush=True)


def fail(msg: str) -> "NoReturn":  # type: ignore[name-defined]
    print(f"\n[build][错误] {msg}\n", file=sys.stderr, flush=True)
    sys.exit(1)


def run(cmd: list[str], cwd: Path, env: dict, verbose: bool) -> int:
    cmdline = " ".join(str(c) for c in cmd)
    log(f"$ {cmdline}")
    try:
        if verbose:
            return subprocess.call(cmd, cwd=str(cwd), env=env)
        proc = subprocess.Popen(
            cmd,
            cwd=str(cwd),
            env=env,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            encoding="utf-8",
            errors="replace",
        )
        assert proc.stdout is not None
        tail: list[str] = []
        for line in proc.stdout:
            line = line.rstrip()
            print("    " + line, flush=True)
            tail.append(line)
            if len(tail) > 60:
                tail.pop(0)
        code = proc.wait()
        if code != 0:
            print("\n---- Gradle 输出尾部 ----", file=sys.stderr)
            for line in tail:
                print(line, file=sys.stderr)
        return code
    except FileNotFoundError as exc:
        raise BuildError(f"无法执行 {cmd[0]}：{exc}") from exc


def read_prop(path: Path, key: str) -> str | None:
    if not path.is_file():
        return None
    for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
        line = line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        k, v = line.split("=", 1)
        if k.strip() == key:
            return v.strip()
    return None


def write_prop(path: Path, key: str, value: str) -> None:
    text = path.read_text(encoding="utf-8") if path.is_file() else ""
    pattern = re.compile(rf"^{re.escape(key)}\s*=.*$", re.MULTILINE)
    new_line = f"{key}={value}"
    if pattern.search(text):
        text = pattern.sub(new_line, text)
    else:
        if text and not text.endswith("\n"):
            text += "\n"
        text += new_line + "\n"
    path.write_text(text, encoding="utf-8")


# ---------------------------------------------------------------- JDK 探测

def java_major(jdk_home: Path) -> int | None:
    release = jdk_home / "release"
    if release.is_file():
        for line in release.read_text(encoding="utf-8", errors="replace").splitlines():
            if line.startswith("JAVA_VERSION="):
                ver = line.split("=", 1)[1].strip().strip('"')
                parts = ver.split(".")
                try:
                    if parts[0] == "1":
                        return int(parts[1])
                    return int(parts[0])
                except (IndexError, ValueError):
                    return None
    return None


def jdk_candidates() -> list[Path]:
    cands: list[Path] = []
    env_home = os.environ.get("JAVA_HOME")
    if env_home:
        cands.append(Path(env_home))
    temp = Path(os.environ.get("TEMP", r"C:\Users\Public\Temp"))
    cands.append(temp / "jdk21")
    cands += [
        Path(r"C:\Program Files\Zulu\zulu-21"),
        Path(r"C:\Program Files\Zulu\zulu-17"),
        Path(r"C:\Program Files\Eclipse Adoptium\jdk-21"),
    ]
    for base in (
        Path(r"C:\Program Files\Eclipse Adoptium"),
        Path(r"C:\Program Files\Java"),
        Path(r"C:\Program Files\Microsoft"),
        Path(r"C:\Program Files\Zulu"),
    ):
        if base.is_dir():
            for child in sorted(base.iterdir(), reverse=True):
                cands.append(child)
    return cands


def resolve_jdk(verbose: bool) -> Path:
    """返回一个 Gradle 8.x 能用的 JDK（17~23）。"""
    configured = read_prop(GRADLE_PROPS, "org.gradle.java.home")
    if configured:
        p = Path(configured.replace("\\\\", "\\"))
        major = java_major(p) if (p / "bin").is_dir() else None
        if major is not None and MIN_JDK <= major <= MAX_JDK:
            log(f"使用 gradle.properties 指定的 JDK {major}：{p}")
            return p
        log(f"gradle.properties 指定的 JDK 不可用或版本过高（{configured}），尝试自动探测…")

    for cand in jdk_candidates():
        if not (cand / "bin").is_dir():
            continue
        major = java_major(cand)
        if major is not None and MIN_JDK <= major <= MAX_JDK:
            log(f"探测到可用 JDK {major}：{cand}")
            write_prop(GRADLE_PROPS, "org.gradle.java.home", cand.as_posix())
            log("已把该路径写回 src/gradle.properties")
            return cand

    fail(
        "找不到 Gradle 8.11 可用的 JDK（需要 17~23，当前系统只有 JDK 25）。\n"
        "        解决办法：下载 Temurin JDK 21 并解压到任意目录，例如\n"
        "          https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse\n"
        "        然后在 src/gradle.properties 里写：org.gradle.java.home=<解压目录>"
    )


# ---------------------------------------------------------------- 工程检查

def ensure_android_sdk() -> None:
    sdk = read_prop(LOCAL_PROPS, "sdk.dir")
    if sdk:
        path = Path(sdk.replace("\\\\", "\\").replace("\\:", ":"))
        if (path / "platforms").is_dir():
            log(f"Android SDK：{path}")
            return
        log(f"local.properties 里的 sdk.dir 无效：{path}，重新探测…")

    env_sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    candidates = [Path(env_sdk)] if env_sdk else []
    candidates.append(Path(os.environ.get("LOCALAPPDATA", "")) / "Android" / "Sdk")

    for cand in candidates:
        if cand and (cand / "platforms").is_dir():
            LOCAL_PROPS.write_text(
                "sdk.dir=" + str(cand).replace("\\", "\\\\").replace(":", "\\:") + "\n",
                encoding="utf-8",
            )
            log(f"已写入 local.properties：sdk.dir={cand}")
            return
    fail("找不到 Android SDK（platforms 目录缺失），请安装 SDK 或设置 ANDROID_HOME。")


def project_version() -> tuple[str, str]:
    text = APP_BUILD.read_text(encoding="utf-8")
    name = re.search(r'versionName\s*=\s*"([^"]+)"', text)
    code = re.search(r"versionCode\s*=\s*(\d+)", text)
    if not name:
        raise BuildError("无法从 app/build.gradle.kts 读取 versionName")
    return name.group(1), (code.group(1) if code else "0")


# ---------------------------------------------------------------- 主流程

def main() -> int:
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8")  # type: ignore[attr-defined]
        except Exception:
            pass

    parser = argparse.ArgumentParser(
        description="构建移动视觉实验室 Android APK 并复制到 dist/",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="示例：python build.py --clean",
    )
    parser.add_argument("--clean", action="store_true", help="构建前执行 gradle clean")
    parser.add_argument("--verbose", action="store_true", help="输出完整 Gradle 日志")
    parser.add_argument("--task", default="assembleRelease", help="Gradle 任务名（默认 assembleRelease）")
    args = parser.parse_args()

    started = time.time()

    if not SRC.is_dir():
        fail(f"工程目录不存在：{SRC}")
    if not GRADLEW.is_file():
        fail(f"缺少 Gradle Wrapper：{GRADLEW}（请确认 src/gradlew.bat 存在）")

    try:
        jdk = resolve_jdk(args.verbose)
        ensure_android_sdk()
        version_name, version_code = project_version()
        log(f"版本：{version_name}（versionCode {version_code}）")

        env = dict(os.environ)
        env["JAVA_HOME"] = str(jdk)
        env["PATH"] = str(jdk / "bin") + os.pathsep + env.get("PATH", "")
        env.setdefault("GRADLE_OPTS", "")

        base_cmd = [str(GRADLEW), "--no-daemon", "--console=plain"]
        if args.clean:
            log("执行 clean …")
            code = run(base_cmd + ["clean"], SRC, env, args.verbose)
            if code != 0:
                fail(f"gradle clean 失败（退出码 {code}）")

        log("开始构建 APK …")
        code = run(base_cmd + [args.task], SRC, env, args.verbose)
        if code != 0:
            fail(f"Gradle 构建失败（退出码 {code}），请检查上面的编译错误。")

        if not APK_OUT.is_file():
            fail(f"构建成功但找不到 APK：{APK_OUT}")

        DIST.mkdir(parents=True, exist_ok=True)
        stamp = time.strftime("%Y%m%d-%H%M")
        target = DIST / f"MobileVisionLab-{version_name}-{stamp}.apk"
        shutil.copy2(APK_OUT, target)

        size_mb = target.stat().st_size / (1024 * 1024)
        elapsed = time.time() - started
        log("构建完成 ✅")
        log(f"APK：{target}")
        log(f"体积：{size_mb:.2f} MB    耗时：{elapsed:.1f}s")
        return 0

    except BuildError as exc:
        fail(str(exc))
    except KeyboardInterrupt:
        fail("已取消")
    return 1


if __name__ == "__main__":
    sys.exit(main())
