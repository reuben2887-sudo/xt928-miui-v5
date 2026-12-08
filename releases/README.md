# ROM 与底包（只给来源，不分发文件）

本仓库**不包含、也不以 Release 附件形式分发**任何摩托罗拉 / 小米的版权镜像。下面只给来源和校验和，请自行下载。

## 1. 官方 4.1.2 fastboot 底包

- 用途：救砖。`release-keys` 签名，锁死的 BL 也会放行
- 包名：`fastboot-p1a_dinara-dinara_cg-user-4.1.2-6.7.2_GC-404-423-release-keys-ChinaTelecom-CN.tar.gz`（约 416 MB）
- SHA256：`2aab8f9c66deed35673870c796eb019df14a5b859e1e0aa39fd5d13a34680147`
- 来源：爱黑武论坛（ihei5）的官方包存档；机型版本对应关系可对照 [XDA 2012 年泄露包帖子](https://xdaforums.com/t/leaked-4-1-2-official-rom-of-mt917-and-xt928-on-china.2058311/)

## 2. MIUI V5 移植源

- 用途：只取其中 `system/` 的文件，**不要刷这个 zip**
- 包名：`miuirussia_umts_spyder_3.9.20.zip`（约 238 MB，面向 XT910 / RAZR，同为 OMAP4430）
- SHA256：`d986a16b82954f2fb94695dcd425842c70d07701086fa79d230d09250c1c77ba`
- 来源：台湾论坛 [android.game2.tw 的官改包帖子](https://android.game2.tw/android/8753)及其网盘链接

## 用法摘要

1. 变砖先用官方包刷回：`fastboot flash system system.img`
2. 拿 root（CVE-2013-6282，见 `docs/02-救砖与root.md`）
3. 按 `docs/03-MIUI-V5移植.md` 的文件清单覆盖 `/system`
4. 部署 `device/` 下的脚本与 `src/` 构建出的音效守护进程

## 校验

下载后用上面的 SHA256 比对，避免拿到被重新打包过的版本。
