#!/system/bin/sh
BB=/system/xbin/busybox
BK=/sdcard/_removed_system_apps
$BB mkdir -p $BK
mount -o remount,rw /system
for p in GuardProvider AirkanPhoneService Stats xTension xCoreModule xT9Module SuperSU SuperSU_Pro; do
  if [ -f /system/app/$p.apk ]; then
    $BB mv /system/app/$p.apk $BK/ && echo "moved $p.apk"
  fi
  if [ -f /system/app/$p.odex ]; then
    $BB mv /system/app/$p.odex $BK/ && echo "moved $p.odex"
  fi
done
for d in com.tencent.tmsprovider com.duokan.airkan.phone com.kdgdev.stats com.kdgdev.xtension.manager com.kdgdev.xtension.mods.coremodule com.kdgdev.xtension.mods.t9kdg eu.chainfire.supersu eu.chainfire.supersu.pro; do
  if [ -d /data/data/$d ]; then
    $BB rm -rf /data/data/$d && echo "cleared $d"
  fi
done
sync
mount -o remount,ro /system
echo "--- backup dir ---"
$BB ls -l $BK
