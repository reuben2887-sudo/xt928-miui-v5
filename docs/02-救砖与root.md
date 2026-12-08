# 02 · 救砖与 Root

## 变砖的两种形态

1. **Invalid Flash Mode (S) (Boot Failure) / Invalid CG OTV (CG: system)**
   `system` 分区内容与 HAB 签名不匹配（通常是整块 `dd` 或刷了不完整镜像）。
   修法：用官方 fastboot 包刷回签名 `system.img`。

2. **卡 MIUI 开机动画 / 桌面起不来**
   `/system` 里出现了半套文件。修法：按文件覆盖回官方版本，或补全缺的文件。

## 救砖步骤（官方签名镜像可用）

```sh
# 官方包里是 fastboot 风格的分段镜像
cd fastboot-p1a_dinara-dinara_cg-user-4.1.2-6.7.2_GC-404-423-release-keys-ChinaTelecom-CN
fastboot flash system system.img
fastboot flash boot   boot.img          # 仅在内核也被改坏时才需要
fastboot reboot
```

要点：

- 这些都是**摩拖官方签过名**的镜像，锁死的 BL 会接受；
- 刷完第一次开机会重建 `/data`，root 和所有改动都会丢，属于预期；
- 不要试图用 `fastboot flash` 刷任何自编译或第三方镜像，必然 `Preflash validation failure`。

## Root：CVE-2013-6282

内核里 `put_user()` / `get_user()` 缺少 `access_ok()` 校验，可以往任意内核地址写。利用思路：

1. 定位 `ptmx_fops` 或 `ashmem_fops` 对应的内核地址；
2. 拿 `commit_creds(prepare_kernel_cred(0))` 的地址；
3. 改写一个 fops 指针做跳板，触发后进程拿到 uid 0；
4. 立刻把自编译的 `su`（`setuid(0)` + `execve` shell）写进 `/system/xbin/su`，`chmod 4755`，以后走正常 su 路径。

持久化要点：

- `/system` 平时只读：`mount -o remount,rw /system` 写完再 `sync`，然后 `mount -o remount,ro /system`；
- 设备 shell 极简（没有 `grep/wc/tail/head/stat/settings`），所有脚本里都显式用 `/system/xbin/busybox` 前缀；
- `toolbox rm -f` 会失败，必须 `busybox rm -f`。

## 为什么不用 SuperSU zip

三方 recovery 刷不进去（签名限制），SuperSU 的 zip 没有任何执行入口。rom 里自带的 `SuperSU.apk` 可以留作前端，但 su 二进制必须是上面这个。
