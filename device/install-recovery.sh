#!/system/bin/sh
# 开机调优（由 init 的 flash_recovery 服务执行）
# CPU 不再"一脚油门"，交给 cpud 按场景调度

BB=/system/xbin/busybox

# --- 存储 I/O（与场景无关，固定） ---
for d in mmcblk0 mmcblk1; do
  [ -e /sys/block/$d/queue/scheduler ]     && echo deadline > /sys/block/$d/queue/scheduler
  [ -e /sys/block/$d/queue/read_ahead_kb ] && echo 512 > /sys/block/$d/queue/read_ahead_kb
  [ -e /sys/block/$d/queue/nr_requests ]   && echo 128 > /sys/block/$d/queue/nr_requests
done

# --- VM ---
[ -e /proc/sys/vm/vfs_cache_pressure ] && echo 20 > /proc/sys/vm/vfs_cache_pressure
[ -e /proc/sys/vm/min_free_kbytes ]    && echo 8192 > /proc/sys/vm/min_free_kbytes

# --- 启动场景守护进程 ---
chmod 755 /system/xbin/cpud 2>/dev/null
if [ -z "$(ps | $BB grep '[c]pud')" ]; then
  $BB nohup /system/bin/sh /system/xbin/cpud >/dev/null 2>&1 &
fi

# --- 全局音效链（Dolby 风格：低频托底 + 高频补偿 + 声场） ---
[ -f /data/local/fx.ini ] || $BB printf 'enabled=true\nbass=700\nvirt=550\n' > /data/local/fx.ini
if [ -z "$(ps | $BB grep '[x]tfx.FxMain')" ]; then
  $BB nohup /system/bin/sh /system/xbin/fxd </dev/null >/dev/null 2>&1 &
fi
