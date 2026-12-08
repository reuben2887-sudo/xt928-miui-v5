# 03 · MIUI V5 移植（文件级）

## 思路

不能刷 zip，就把 MIUI zip 当"文件清单"用：把包里 `system/` 的内容按文件覆盖到设备 `/system`，**保留与硬件强绑定的部分**。

- 来源包：`miuirussia_umts_spyder_3.9.20`（XT910 / RAZR，同为 OMAP4430 平台）
- 底包：官方 `6.7.2_GC-404-423`（中国电信 4.1.2）

## 保留摩托的部分（关键）

| 组件 | 原因 |
|---|---|
| `boot.img` / 内核 | BL 锁死刷不了，只能用原厂内核 |
| `radio` / modem 固件 | 同上，且频段表在 modem 侧 |
| `lib/hw/`、`audio.primary.omap4.so` | 与 OMAP4 硬件绑定，实测与出厂 md5 一致（`ceacb62c8484b07c8340b572ee6c7562`） |
| `/system/etc/firmware/*` | 传感器/触屏/WiFi 固件 |
| `/system/bin/ap_gain.bin` | TI AudioPostProcessor 的系数表（50371 字节） |

## 覆盖 MIUI 的部分

- `framework.jar`、`framework-ext.jar`、`services.jar`、`android.policy.jar`
- `/system/app/` 下 MIUI 全套（桌面、主题、音乐、相机、设置等）
- `/system/fonts/`、`/system/media/`（开机动画）
- `/system/etc/permissions/` 里 MIUI 需要的声明

## 去摩托残留（Blur / 底座 / 智能模式）

按下面的清单移走（脚本见 `scripts/clean_bloat.sh`，会先备份到 `/sdcard/_removed_system_apps`）：

```
com.motorola.blur.service.blur      Blur 云服务，后台反复连已下线的服务器，费电
com.motorola.dockservice           / dockhelperservice 需要插底座才有用
com.motorola.smartmode             智能模式
com.motorola.android.provisioning  CDMA 开通引导，退网后无用
```

## 中文化与适配

- 黄页换成小米 1S 的 `YellowPage.apk`（`CJK 3759` / `Cyrillic 0`），旧俄文版备份在 `/sdcard/_removed_system_apps/YellowPage.ru.apk`；
- 输入法：QQ输入法 5.19.1（`com.tencent.qqpinyin`，`ime set` 设为默认）；小米定制搜狗版要求 Android 5.2+，装不上；
- 分辨率：720x1280 @ 320dpi，桌面布局恢复 V5 默认（无空隙、按网格排列）。

## 已知残留问题

- 开机第一屏的摩托地球动画分辨率没适配（内核阶段的 logo，改不了，除非重打包 boot.img）；
- 部分摩托 APK 与 MIUI 的组件同名冲突，需要按日志逐个移走。
