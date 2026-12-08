# ROM 与底包

本目录**不包含**这些大文件（GitHub 单文件 100MB 上限，且都是第三方版权镜像）。用 `../pack-release.sh` 在本机打成 tar.gz，再上传到 GitHub Releases。

## 需要的两个文件

| 文件 | 大小 | SHA256 |
|---|---|---|
| `fastboot-p1a_dinara-dinara_cg-user-4.1.2-6.7.2_GC-404-423-release-keys-ChinaTelecom-CN.tar.gz` | 416 MB | `2aab8f9c66deed35673870c796eb019df14a5b859e1e0aa39fd5d13a34680147` |
| `miuirussia_umts_spyder_3.9.20 (1).zip` | 238 MB | `d986a16b82954f2fb94695dcd425842c70d07701086fa79d230d09250c1c77ba` |

## 来源

- **官方底包**：爱黑武论坛（ihei5）挖出来的摩托官方 fastboot 包，`release-keys` 签名，锁死的 BL 也接受；
- **MIUI V5 移植包**：`miuirussia_umts_spyder_3.9.20`，面向 XT910/RAZR（同为 OMAP4430）。本项目只取其中 `system/` 的文件，不刷 zip。

## 用法摘要

1. 变砖先用官方包刷回：`fastboot flash system system.img`（签名镜像，BL 会放行）；
2. 拿 root（CVE-2013-6282，见 `docs/02-救砖与root.md`）；
3. 按 `docs/03-MIUI-V5移植.md` 的文件清单覆盖 `/system`；
4. 部署 `device/` 下的脚本与 `src/` 构建出的音效守护进程。

## 版权

这两个包都是摩托罗拉与小米的版权文件，本项目仅提供校验和与导出方法。是否分发、分发给谁，请自行判断风险。
