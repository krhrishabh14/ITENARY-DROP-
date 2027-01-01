set -x
mkdir -p smoke
AAPT=$(ls $ANDROID_HOME/build-tools/*/aapt2 | tail -1)
$AAPT dump badging $1 | grep -E "^package|sdkVersion|application-label:" | tee smoke/info.txt
PKG=$($AAPT dump packagename $1)
adb install $1 || exit 1
adb logcat -c
adb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1
sleep 6; adb exec-out screencap -p > smoke/1.png
sleep 20; adb exec-out screencap -p > smoke/2.png
adb logcat -d > smoke/log.txt
adb shell pidof $PKG || { grep -A30 "FATAL EXCEPTION" smoke/log.txt; exit 1; }
if grep -q "FATAL EXCEPTION" smoke/log.txt; then grep -A30 "FATAL EXCEPTION" smoke/log.txt; fi
