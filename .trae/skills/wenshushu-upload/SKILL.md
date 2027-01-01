---
name: wenshushu-upload
description: Upload a local file to Wenshu (文叔叔 wenshushu.cn) and return the public share link. Use when the user asks to 上传文件到文叔叔, 发个文叔叔链接, or share a file via wenshushu. Do not use for other cloud drives or permanent hosting.
---

# 上传文件到文叔叔

把本地文件通过文叔叔「发送」流程上传，产出公共下载链接。全程用浏览器操作，不需要账号。

## 前置检查

1. 确认待传文件真实存在（本项目 APK 形如 `dist/MobileVisionLab-<version>-<timestamp>.apk`），并记录绝对路径与大小。
2. 文叔叔「发送」模式面向临时分享，免费用户链接约 24 小时后自动销毁；若用户要长期下载地址，先说明这一点，再建议服务器/对象存储或 GitHub Release。

## 操作步骤

1. 打开 `https://www.wenshushu.cn/`，等首屏完全加载（有云朵插画和「发送文件」区域）。
2. 点击「发送文件 / 选择文件」触发上传入口。文件输入通常是隐藏的 `input[type=file]`，先点按钮弹出文件选择器，再用上传能力提交上面记录的**绝对路径**（路径含中文属正常，不要重命名文件）。
3. 等进度跑到 100%，直到页面出现「文件发送成功 / 已全部发送成功」以及文件数量、体积、倒计时。
4. 读取页面上的「公共链接」，形如 `https://c.wss.ink/f/xxxxx`。页面若另外提供「生成取件码」，尝试一次即可。
5. 用链接是否出现来判定成功，而不是只看点击是否执行。

## 已知坑

- APK / EXE 等可执行文件容易被平台判定为不可分享或下载被拦。**默认先打 zip 再传**：`tar -a -c -f <同名>.zip <文件>` 或 `python -c "import zipfile;..."`，压缩包内保留原文件名，上传 zip 即可。
- 「生成取件码」可能返回「生成失败，请重试」；此时**公共链接本身即可直接下载**，不要因为取件码失败就判定上传失败。
- 页面有倒计时（约 23:59:xx 起），说明该链接是临时链接，报告时必须带上有效期结论。
- 上传大文件时页面不会立刻跳转，靠进度条与文件名出现判断，不要重复点击导致重复上传。
- 若出现登录、扫码或人机验证，不要尝试绕过，直接把当前状态交回用户处理。

## 汇报格式

返回四要素：公共链接、文件名、体积、有效期（含「是否需要提取码」）。示例：

> 已上传 `MobileVisionLab-27.1.1.8-20270101-0911.apk`（13.3 MB）
> 链接 https://c.wss.ink/f/xxxxx （无需提取码，约 24 小时后自动销毁）
