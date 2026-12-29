#!/bin/bash
# Run only on a fresh emulator. This changes the emulator display size.
set -eu
pkg=io.github.intensivefootcream.cove
mkdir -p captures
trap 'adb logcat -b crash -d > captures/crashes.log; adb shell wm density reset; adb shell wm size reset' EXIT
adb shell input keyevent 82
adb shell settings put system screen_off_timeout 1800000
adb shell wm size 800x1600
adb shell wm density 320
adb install -r "$1"
adb shell am start -W -n "$pkg/.Home"
sleep 3
adb exec-out screencap -p > captures/phone.png
adb shell pidof "$pkg"
adb shell input keyevent KEYCODE_SPACE
sleep 3
adb shell dumpsys media_session > captures/media.txt
adb shell dumpsys activity services "$pkg" > captures/service.txt
adb exec-out screencap -p > captures/playing.png
grep -q 'isForeground=true' captures/service.txt
adb shell input keyevent KEYCODE_SPACE
sleep 2
adb shell wm size 1920x1200
adb shell wm density 280
sleep 4
adb exec-out screencap -p > captures/tablet.png
adb shell pidof "$pkg"
