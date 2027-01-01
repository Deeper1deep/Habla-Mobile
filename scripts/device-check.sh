#!/usr/bin/env bash
# Runs the UI checks on a booted emulator and saves screenshots to ./shots.
set -euo pipefail
RUNNER=com.deeper.habla.test/androidx.test.runner.AndroidJUnitRunner
rm -rf shots && mkdir -p shots

run() { # method shot-prefix
  echo "== $1 ($2)"
  adb shell am instrument -w -e class "com.deeper.habla.AppFlowTest#$1" -e shot "$2" "$RUNNER" | tee out.txt
  if ! grep -q "^OK (" out.txt; then
    echo "::error title=UI test $1 ($2)::$(grep -m8 -E 'Error|Exception|Assert|FAIL|crash' out.txt | tr '\n' ' ')"
    adb exec-out screencap -p > "shots/FAIL_$2.png" || true
    failed=1
  fi
}

adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell mkdir -p /sdcard/Download/habla
# Everything below runs with no network at all.
adb shell cmd connectivity airplane-mode enable
failed=0

run lessonFromStartToSummary light
adb shell am force-stop com.deeper.habla
adb root >/dev/null && sleep 3
adb shell settings put global auto_time 0
adb shell "date @$(( $(adb shell date +%s | tr -d '\r') + 90000 ))"
run progressSurvivesRestartAndReviewWorks light
run tourAllDestinations light

adb shell cmd uimode night yes
run tourAllDestinations dark
adb shell cmd uimode night no

adb shell settings put system font_scale 1.5
run tourAllDestinations bigfont
adb shell settings put system font_scale 1.0

adb shell wm size 720x1280 && adb shell wm density 320
run tourAllDestinations small
adb shell wm size 1600x2560 && adb shell wm density 320
run tourAllDestinations large
adb shell wm size reset && adb shell wm density reset

# Cold start, to see the splash screen.
sleep 5
adb shell am force-stop com.deeper.habla
adb shell am start -n com.deeper.habla/.app.MainActivity >/dev/null && sleep 1
adb exec-out screencap -p > shots/splash.png

# Launcher icon as the system masks it, and the splash screen.
adb shell input keyevent KEYCODE_HOME && sleep 2
adb shell input swipe 500 1800 500 400 300 && sleep 2
adb exec-out screencap -p > shots/launcher.png

adb pull /sdcard/Download/habla/. shots/
adb logcat -d -b crash | tail -40 > shots/crash.txt || true
exit $failed
