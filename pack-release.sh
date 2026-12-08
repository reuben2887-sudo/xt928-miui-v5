#!/bin/sh
# 只打包本项目自有的文档/脚本/源码（不含任何 ROM 镜像）
set -e
cd "$(dirname "$0")"
STAMP=$(date +%Y%m%d)
OUT="releases/xt928-miui-v5-docs-$STAMP.tar.gz"
mkdir -p releases
tar -czf "$OUT" README.md SHA256SUMS docs device src scripts releases/README.md
ls -lh "$OUT"
sha256sum "$OUT"
