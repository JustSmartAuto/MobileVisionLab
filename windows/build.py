#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
移动视觉实验室 · Windows（Compose Desktop）打包脚本
==================================================

调用 Gradle 的 :windows:createDistributable 生成内嵌运行时的 AppImage，
再把产物压缩到仓库根的 dist/ 目录（文件名带时间戳）。

用法：
    python windows/build.py            # 增量构建 + 打包 zip
    python windows/build.py --clean    # 先清理再构建
    python windows/build.py --verbose  # 输出完整 Gradle 日志

产物：
    dist/MobileVisionLab-win-27.1.1.8-<yyyyMMdd-HHmm>.zip
    （zip 内为 MobileVisionLab/ 目录，含 MobileVisionLab.exe + runtime/ + app/）
"""

from __future__ import annotations

import argparse
import os
import re
import subprocess
import sys
import time
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent      # 仓库根 MobileVisionLab/
WINDOWS = ROOT / "windows"
DIST = ROOT / "dist"
GRADLE_PROPS = ROOT / "gradle.properties"
GRADLEW = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")

# windows/build.gradle.kts 把 build 目录改到了 ASCII 路径，避免中文路径破坏 jlink/jpackage 的 @argfile
ASCII_BUILD_ROOT = Path(os.environ.get("LOCALAPPDATA") or Path.home()) / "MobileVisionLab-kmp-build" / "windows"
APP_IMAGE = ASCII_BUILD_ROOT / "compose" / "binaries" / "main" / "app" / "MobileVisionLab"

PACKAGE_NAME = "MobileVisionLab"


class BuildError(RuntimeError):
    pass


def log(msg: str) -> None:
    print(f"[windows] {msg}", flush=True)


def fail(msg: str) -> "NoReturn":  # type: ignore[name-defined]
    print(f"\n[windows][错误] {msg}\n", file=sys.stderr, flush=True)
    sys.exit(1)


def run(cmd: list[str], cwd: Path, env: dict, verbose: bool) -> int:
    log("$ " + " ".join(str(c) for c in cmd))
    try:
        if verbose:
            return subprocess.call(cmd, cwd=str(cwd), env=env)
        proc = subprocess.Popen(
            cmd, cwd=str(cwd), env=env,
            stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
            text=True, encoding="utf-8", errors="replace",
        )
        assert proc.stdout is not None
        tail: list[str] = []
        for line in proc.stdout:
            line = line.rstrip()
            print("    " + line, flush=True)
            tail.append(line)
            if len(tail) > 40:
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


def resolve_jdk() -> Path:
    """gradle.properties 里的 org.gradle.java.home（Temurin 21，含 jpackage）。"""
    configured = read_prop(GRADLE_PROPS, "org.gradle.java.home")
    candidates: list[Path] = []
    if configured:
        candidates.append(Path(configured.replace("\\\\", "\\")))
    temp = Path(os.environ.get("TEMP", r"C:\Users\Public\Temp"))
    candidates.append(temp / "jdk21")
    env_home = os.environ.get("JAVA_HOME")
    if env_home:
        candidates.append(Path(env_home))
    for cand in candidates:
        if (cand / "bin" / "jpackage.exe").is_file():
            log(f"使用 JDK：{cand}")
            return cand
    fail("找不到带 jpackage 的 JDK 21，请检查 gradle.properties 的 org.gradle.java.home。")


def project_version() -> str:
    text = (WINDOWS / "build.gradle.kts").read_text(encoding="utf-8")
    m = re.search(r'packageVersion\s*=\s*"([^"]+)"', text)
    if not m:
        raise BuildError("无法从 windows/build.gradle.kts 读取 packageVersion")
    return m.group(1)


def check_runtime_image() -> None:
    """确认 AppImage 内嵌了运行时（runtime/bin/java.exe 存在即说明带 JRE）。"""
    if not APP_IMAGE.is_dir():
        fail(f"找不到产物目录：{APP_IMAGE}")
    java_exe = APP_IMAGE / "runtime" / "bin" / "java.exe"
    if not java_exe.is_file():
        fail(f"产物里没有内嵌运行时：{java_exe} 不存在")
    total = sum(p.stat().st_size for p in APP_IMAGE.rglob("*") if p.is_file())
    runtime = sum(p.stat().st_size for p in (APP_IMAGE / "runtime").rglob("*") if p.is_file())
    log(f"内嵌运行时：{java_exe.relative_to(APP_IMAGE)}（{java_exe.stat().st_size} 字节）")
    log(f"产物总大小 {total / 1024 / 1024:.1f} MB（其中 runtime {runtime / 1024 / 1024:.1f} MB）")


def make_zip(version: str) -> Path:
    DIST.mkdir(parents=True, exist_ok=True)
    stamp = time.strftime("%Y%m%d-%H%M")
    target = DIST / f"MobileVisionLab-win-{version}-{stamp}.zip"
    log(f"压缩到 {target} …")
    with zipfile.ZipFile(target, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=6) as zf:
        for path in sorted(APP_IMAGE.rglob("*")):
            if path.is_file():
                zf.write(path, Path(PACKAGE_NAME) / path.relative_to(APP_IMAGE))
    return target


def main() -> int:
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8")  # type: ignore[attr-defined]
        except Exception:
            pass

    parser = argparse.ArgumentParser(description="构建 Windows 桌面版并打包到 dist/")
    parser.add_argument("--clean", action="store_true", help="构建前执行 gradle clean")
    parser.add_argument("--verbose", action="store_true", help="输出完整 Gradle 日志")
    parser.add_argument("--task", default="createDistributable", help="Gradle 任务名")
    args = parser.parse_args()

    started = time.time()
    if not GRADLEW.is_file():
        fail(f"缺少 Gradle Wrapper：{GRADLEW}")
    if not WINDOWS.is_dir():
        fail(f"缺少 windows 模块：{WINDOWS}")

    try:
        jdk = resolve_jdk()
        log(f"版本：{project_version()}（AppImage 只包含内嵌运行时的可执行程序）")

        env = dict(os.environ)
        env["JAVA_HOME"] = str(jdk)
        env["PATH"] = str(jdk / "bin") + os.pathsep + env.get("PATH", "")

        base_cmd = [str(GRADLEW), "--no-daemon", "--console=plain"]
        if args.clean:
            log("执行 clean …")
            if run(base_cmd + [":windows:clean"], ROOT, env, args.verbose) != 0:
                fail("gradle clean 失败")

        log("开始构建 Windows 产物 …")
        if run(base_cmd + [f":windows:{args.task}"], ROOT, env, args.verbose) != 0:
            fail("Gradle 构建失败，请检查上面的编译错误。")

        check_runtime_image()
        target = make_zip(project_version())

        size_mb = target.stat().st_size / 1024 / 1024
        log("构建完成 ✅")
        log(f"ZIP：{target}")
        log(f"体积：{size_mb:.1f} MB    耗时：{time.time() - started:.1f}s")
        return 0
    except BuildError as exc:
        fail(str(exc))
    except KeyboardInterrupt:
        fail("已取消")
    return 1


if __name__ == "__main__":
    sys.exit(main())
