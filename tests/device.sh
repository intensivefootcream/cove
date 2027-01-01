#!/bin/bash
# Run only on a fresh emulator. This changes the emulator display size.
set -eu
pkg=io.github.intensivefootcream.cove
mkdir -p captures
trap 'timeout 10 adb logcat -b crash -d > captures/crashes.log; adb shell wm density reset; adb shell wm size reset' EXIT
sleep 10
adb shell input keyevent 224
adb shell wm dismiss-keyguard
adb shell input keyevent 82
adb shell settings put system screen_off_timeout 1800000
for setting in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global "$setting" 0; done
adb shell wm size
adb shell wm density
adb install --no-incremental -r "$1"
adb shell pm grant "$pkg" android.permission.POST_NOTIFICATIONS
zip -0jq /tmp/fields.zip docs/nature/v1/01-*.ogg docs/nature/v1/02-*.ogg docs/nature/v1/03-*.ogg
adb shell run-as "$pkg" mkdir -p files
adb shell -T "run-as $pkg sh -c 'cat > files/fields.zip'" < /tmp/fields.zip
python3 tests/touch.py
adb shell settings put global animator_duration_scale 1
adb shell pm clear "$pkg"
adb shell pm grant "$pkg" android.permission.POST_NOTIFICATIONS
adb shell am start -W -n "$pkg/.Home"
sleep 7
adb shell screencap -p /data/local/tmp/capture.png
adb pull /data/local/tmp/capture.png captures/phone.png
adb shell pidof "$pkg"
adb shell input tap 136 594
sleep 7
adb shell dumpsys media_session > captures/media.txt
adb shell dumpsys activity services "$pkg" > captures/service.txt
adb shell screencap -p /data/local/tmp/capture.png
adb pull /data/local/tmp/capture.png captures/playing.png
sleep 2
adb exec-out screencap -p > captures/second.png
adb logcat -d -t 1500 | grep -i cove > captures/activity.txt || true
adb shell input tap 136 594
sleep 3
grep -q 'isForeground=true' captures/service.txt
adb shell dumpsys activity services "$pkg" > captures/paused.txt
if grep -q 'isForeground=true' captures/paused.txt; then exit 1; fi
# On Android the initial navigation key can switch from touch to keyboard mode.
adb shell input keyevent KEYCODE_TAB
adb shell input keyboard keyevent KEYCODE_SPACE
sleep 3
adb shell dumpsys activity services "$pkg" > captures/keyboard.txt
grep -q isForeground=true captures/keyboard.txt
# Opening the shade can be slow on a CPU-only emulator. Exercise keyboard
# resume before taking system screenshots so taps never land on SystemUI.
adb shell cmd statusbar expand-notifications
sleep 9
adb exec-out screencap -p > captures/notification.png
sleep 1
adb exec-out screencap -p > captures/drift.png
sleep 1
adb exec-out screencap -p > captures/third.png
adb shell dumpsys notification > captures/card.txt
adb shell cmd statusbar collapse
sleep 7
adb shell input keyevent KEYCODE_SLEEP
sleep 3
adb shell input keyevent KEYCODE_WAKEUP
sleep 6
adb exec-out screencap -p > captures/lock.png
adb shell wm dismiss-keyguard
sleep 3
adb shell pm clear "$pkg"
adb shell am force-stop "$pkg"
adb shell wm size 1280x800
sleep 3
adb shell wm density 200
sleep 4
adb shell am start -W -n "$pkg/.Home"
sleep 6
timeout 15 adb shell screencap -p /data/local/tmp/tablet.png
adb pull /data/local/tmp/tablet.png captures/tablet.png
adb shell pidof "$pkg"
