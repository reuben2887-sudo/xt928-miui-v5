#!/system/bin/sh
# 用 wpa_cli 手动连一个 WPA2 热点（MIUI 的 WifiManager 抢不到时用）
# 用法： wifi_join.sh <SSID> <PSK>
BB=/system/xbin/busybox
W=/system/bin/wpa_cli
SSID="$1"
PSK="$2"
[ -z "$SSID" ] && { echo "usage: $0 SSID PSK"; exit 1; }

ID=$($W -i wlan0 add_network | $BB tail -1)
$W -i wlan0 set_network $ID ssid "\"$SSID\""
$W -i wlan0 set_network $ID psk  "\"$PSK\""
$W -i wlan0 set_network $ID key_mgmt WPA-PSK
$W -i wlan0 enable_network $ID
$W -i wlan0 select_network $ID
$W -i wlan0 save_config
$W -i wlan0 status

# 关联成功后若拿不到 IP，手动补一次 DHCP
dhcpcd -h xt928 wlan0
