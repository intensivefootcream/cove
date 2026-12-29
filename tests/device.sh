#!/bin/bash
# Run only on a fresh emulator. This changes the emulator display size.
set -eu
pkg=io.github.intensivefootcream.cove
mkdir -p captures
trap 'timeout 10 adb logcat -b crash -d > captures/crashes.log; adb shell wm density reset; adb shell wm size reset' EXIT
adb shell input keyevent 82
adb shell settings put system screen_off_timeout 1800000
adb shell wm size 800x1600
adb shell wm density 320
adb install --no-incremental -r "$1"
adb shell am start -W -n "$pkg/.Home"
sleep 3
adb shell screencap -p /data/local/tmp/capture.png
adb pull /data/local/tmp/capture.png captures/phone.png
adb shell pidof "$pkg"
adb shell input keyevent KEYCODE_SPACE
sleep 3
adb shell dumpsys media_session > captures/media.txt
adb shell dumpsys activity services "$pkg" > captures/service.txt
adb shell screencap -p /data/local/tmp/capture.png
adb pull /data/local/tmp/capture.png captures/playing.png
grep -q 'isForeground=true' captures/service.txt
adb shell input keyevent KEYCODE_SPACE
sleep 2
adb shell wm size 1920x1200
adb shell wm density 280
sleep 4
adb shell screencap -p /data/local/tmp/capture.png
adb pull /data/local/tmp/capture.png captures/tablet.png
adb shell pidof "$pkg"
