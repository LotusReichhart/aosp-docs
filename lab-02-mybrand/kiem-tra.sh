#!/usr/bin/env bash
# Kiểm tra độc lập mã mẫu, không ghi vào out của AOSP.
set -euo pipefail
cd "$(dirname "$0")/../.."
sample=docs/lab-02-mybrand/mau
sdk=prebuilts/sdk/36/public
aidl=prebuilts/build-tools/linux-x86/bin/aidl
aapt2=prebuilts/sdk/tools/linux/bin/aapt2
prebuilts/build-tools/linux-x86/bin/bpfmt -l "$sample"/*/Android.bp.in >/dev/null
for f in "$aidl" "$aapt2" "$sdk/android.jar" "$sdk/android.car.jar"; do
    [[ -f "$f" ]] || { echo "Thiếu $f" >&2; exit 1; }
done
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
mkdir -p "$tmp/gen" "$tmp/classes"
for module in PlatformInfo Theme; do
    dir="$sample/$module"
    "$aapt2" compile --dir "$dir/res" -o "$tmp/$module.zip"
    "$aapt2" link -I "$sdk/android.jar" --manifest "$dir/AndroidManifest.xml" \
        --java "$tmp/gen" -o "$tmp/$module.apk" "$tmp/$module.zip"
done
src="$sample/PlatformInfo/src"
"$aidl" --lang=java -I"$src" -o"$tmp/gen" "$src/com/mybrand/platforminfo/IProbe.aidl"
prebuilts/jdk/jdk21/linux-x86/bin/javac -Xlint:deprecation -encoding UTF-8 -classpath "$sdk/android.jar:$sdk/android.car.jar" -d "$tmp/classes" \
    "$tmp/gen/com/mybrand/platforminfo/"*.java "$src/com/mybrand/platforminfo/"*.java
echo "Đạt bước aapt2, aidl và javac với API 36. Chưa kiểm tra Soong, cài đặt hoặc runtime."
