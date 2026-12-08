#!/bin/sh
# 构建 xtfx.jar —— 只需要 JRE（不用 JDK / Android SDK）
# 依赖：ecj（Eclipse 编译器）、R8 的 D8（dex 生成）、android.jar（编译用的是 API16 桩）
set -e
cd "$(dirname "$0")"

V=vendor
mkdir -p "$V" out
PROXY="${PROXY:-}"          # 例：PROXY="-x http://127.0.0.1:12450"
CURL="curl -sSL $PROXY"

[ -f "$V/ecj.jar" ]              || $CURL -o "$V/ecj.jar"              https://repo1.maven.org/maven2/org/eclipse/jdt/ecj/3.33.0/ecj-3.33.0.jar
[ -f "$V/android-4.1.1.4.jar" ]  || $CURL -o "$V/android-4.1.1.4.jar"  https://repo1.maven.org/maven2/com/google/android/android/4.1.1.4/android-4.1.1.4.jar
[ -f "$V/r8.jar" ]               || $CURL -o "$V/r8.jar"               https://dl.google.com/dl/android/maven2/com/android/tools/r8/8.2.42/r8-8.2.42.jar

rm -rf build dex
java -jar "$V/ecj.jar" -source 1.8 -target 1.8 -nowarn \
     -cp "$V/android-4.1.1.4.jar" -d build xtfx/FxMain.java
mkdir -p dex
java -cp "$V/r8.jar" com.android.tools.r8.D8 \
     --min-api 16 --lib "$V/android-4.1.1.4.jar" --output dex build/xtfx/FxMain.class
( cd dex && zip -q ../out/xtfx.jar classes.dex )
echo "built: $(pwd)/out/xtfx.jar"
