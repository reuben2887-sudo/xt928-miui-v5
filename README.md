# XT928 · MIUI V5 移植与调优记录

摩托罗拉 XT928（dinara_cg，中国电信定制，TI OMAP4430）在 **Bootloader 锁死**、无法刷写任何未签名分区的前提下，通过 root + 文件级替换跑上 MIUI V5，并做了性能调度、全局音效链、相机校色等改动。

这不是一个可以直接刷的 ROM 包（硬件层面刷不了），而是一套**可复现的记录、脚本和补丁**。

> 一台朋友送的电子垃圾，扔了可惜、卖了十块钱没人要，最后被我刷成了 MIUI V5。技术记录看下面，故事在最后的[后记](#后记为什么折腾一台电子垃圾)。

## 设备现状

| 项目 | 状态 |
|---|---|
| 系统 | MIUI V5 3.9.20（基于 Android 4.1.2，移植自 XT910/RAZR 的 `miuirussia_umts_spyder_3.9.20`） |
| 底包 | 官方 4.1.2 `p1a_dinara-dinara_cg-user-4.1.2-6.7.2_GC-404-423-release-keys-ChinaTelecom-CN` |
| Root | CVE-2013-6282 提权后持久化的 `/system/xbin/su`（BL 锁死，无法刷 SuperSU zip） |
| CPU | 三档智能调度守护进程 `cpud`（sleep / light / game），开机由 `install-recovery.sh` 拉起 |
| 音效 | 自研全局音效链 `xtfx`，挂在 AudioFlinger **output mix session 0**，全应用生效 |
| 相机 | MotCamera，采集参数已校色（`scenemode=landscape`、`exposure=1`、`flash=off`） |
| 输入法 | QQ输入法 5.19.1（默认）；黄页换成小米 1S 的中文版 |

## 仓库结构

```
docs/       逐项记录：设备限制、救砖与 root、MIUI 移植、性能调度、音效链、相机校色、验证清单
device/     从真机抓出来的最终脚本与配置
src/        自研组件的 Java 源码（全局音效守护进程、网络探针）
scripts/    一次性运维脚本（去预装、WiFi 连接）
releases/   ROM 校验和与获取方式说明
```

## 三件事必须先知道

1. **不能刷分区。** BL 是锁死的（`Device is LOCKED, Status Code: 0`），`fastboot flash system/boot/recovery` 一律 `Preflash validation failure`。任何改动都是 root 下 remount `/system` 后做文件级替换，**绝对不要 `dd` 整个分区**——官方 `system.img` 尾部带 HAB 签名，整块覆写会导致不进内核。
2. **没有 Dolby。** 原厂与 MIUI 移植包里都不含任何杜比组件（`android.media.dolby.*`、`libdolbymobileeffect.so`、`audio_effects.conf` 条目全部缺失）。现有的方案是普通 AudioEffect 链做出的近似曲线，不是杜比。
3. **没有 FLAC 解码器。** 系统只有 `libstagefright_soft_flacenc.so`（编码器），无 `flacdec`。FLAC 只有 MIUI 自带播放器能放（走它自己的 `libffmpeg_xm.so`），微信/QQ/浏览器一律不行。

## 快速上手（在已 root 的同款设备上）

```sh
# 1. 推送调度与音效守护进程
adb push device/install-recovery.sh /data/local/tmp/
adb push device/xbin/cpud device/xbin/fxd /data/local/tmp/
adb shell su -c 'mount -o remount,rw /system'
adb shell su -c 'cp /data/local/tmp/cpud /data/local/tmp/fxd /system/xbin/ && chmod 755 /system/xbin/cpud /system/xbin/fxd'
adb shell su -c 'cp /data/local/tmp/install-recovery.sh /system/etc/ && chmod 755 /system/etc/install-recovery.sh'

# 2. 构建并安装全局音效链（宿主机只需要 JRE，不需要 JDK）
./src/build.sh
adb push out/xtfx.jar /data/local/tmp/
adb shell su -c 'cp /data/local/tmp/xtfx.jar /system/framework/android.supl.jar'
adb shell su -c 'chmod 644 /system/framework/android.supl.jar'
adb shell su -c 'nohup /system/bin/sh /system/xbin/fxd </dev/null >/dev/null 2>&1 &'

# 3. 验证
adb shell dumpsys media.audio_flinger | grep -A2 'Effects for session 0'   # 期望 Num fx 03
```

音效参数热改，改完 5 秒生效，不用重启：

```sh
adb shell su -c 'cat > /data/local/fx.ini' <<'EOF'
enabled=true
bass=700
virt=550
EOF
```

## 版权与分发

本仓库只包含我们自己写的文档、脚本和 Java 源码，**不分发任何摩托罗拉 / 小米的版权镜像**。

需要的官方底包和 MIUI V5 移植源，请按 `releases/README.md` 里给的来源链接自行下载，并用其中列出的 SHA256 校验。本项目与这些镜像的版权方无关，也不提供任何形式的镜像下载。

## 后记：为什么折腾一台电子垃圾

这台 XT928 是朋友送的，扔了可惜、卖了十块钱没人要，正好拿来练手。

第一次进它的 recovery、看着屏幕上那串 `Invalid Flash Mode (S) (Boot Failure)` 的时候，我突然想起了 2012 年那个除夕夜——我妈充话费送的那台联想手机，被我折腾成了砖，卡在开机第一屏一动不动。那天晚上我抱着手机，照着当时网上的教程一行一行往下敲，最后真给我救回来了。那种"化腐朽为神奇"的快感，我记了十几年。

这次也一样。Bootloader 锁死、三方 recovery 刷不进、杜比组件一件都没有、FLAC 解码器压根不存在——每一条都足够劝退。但一条条绕过去之后，它真的跑起来了：MIUI V5、全局音效链、三档智能调度、校过色的相机。

要感谢几个地方：

- [台湾论坛 android.game2.tw](https://android.game2.tw/android/8753)：那个官改包的帖子，是这轮折腾的起点；
- **爱黑武论坛（ihei5）**：从坟里挖出来的摩托官方 4.1.2 fastboot 包，救砖全靠它；
- [XDA 上 2012 年那份泄露包的帖子](https://xdaforums.com/t/leaked-4-1-2-official-rom-of-mt917-and-xt928-on-china.2058311/)：把机型和底包版本对上了；
- **百度网盘**：我讨厌百度，但这事上它真办事——十年前的老链接还能下，而且确实有 Linux 客户端。比某些国外网盘一个包收 5 美元，良心太多了。

最后感谢 AI。没有它，我大概不会再有耐心去啃 `BOOTCLASSPATH`、去发现 `getBandFreqRange()` 返回的居然是毫赫兹。它让我重新找回了当年搞机的那种快乐。

我就是那种"给 QQ 塞一台法拉利发动机"的疯子。这台机器现在的声音，就是这么来的。

最后补一句：马上 2027 年了，哪天雷军打开 MIUI 的后台统计，发现一台 2013 年的 MIUI V5 设备突然活跃起来，型号还特么是摩托罗拉——那多半就是我。这台机器从来没进过任何适配列表，但它现在确实在跑，还在出声，还在拍照。
