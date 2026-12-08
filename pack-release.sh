#!/bin/sh
# 打成可上传 GitHub Releases 的包（ROM 体积大且涉版权，不要 commit 进仓库）
set -e
cd "$(dirname "$0")"
SRC="${SRC:-$HOME/Downloads}"
STAMP=$(date +%Y%m%d)
OUT="releases/xt928-miui-v5-$STAMP.tar.gz"
BASE=$(pwd)
mkdir -p releases

tar -czf "$OUT" \
    -C "$BASE" README.md docs device src scripts \
    -C "$SRC" \
    "fastboot-p1a_dinara-dinara_cg-user-4.1.2-6.7.2_GC-404-423-release-keys-ChinaTelecom-CN.tar.gz" \
    "miuirussia_umts_spyder_3.9.20 (1).zip"
ls -lh "$OUT"
shasum -a 256 "$OUT" 2>/dev/null || sha256sum "$OUT"
