# Smart Alarm — source and build (v4.1+)

Source for `com.kira.smartalarm`, the Android app released from this repo.
Package `com.kira.smartalarm`, minSdk 24, targetSdk 33, versionCode 26 / versionName 4.1.

## How an alarm actually fires

1. `Store.scheduleMaster()` registers the next enabled alarm with `AlarmManager.setAlarmClock()`
   (exact, wakes the device, and the PendingIntent survives the process being killed).
2. `AlarmReceiver` → `AlarmService` (foreground, full-screen intent) → `RingActivity` (the math gate).
3. The phone's own Clock app gets a copy of the same alarm through `SysClock.set()`
   (`ACTION_SET_ALARM`, `SKIP_UI`). **This is the copy that survives when the OEM force-stops
   the app**, because it belongs to another package. `SysClock.copyState()` reads back the truth
   from `AlarmManager.getNextAlarmClock()` and checks who owns that alarm (the clock app, us, or
   a third app), and `SysClock.ensureCopy()` repairs the copy from the foreground only.

A force-stopped package loses its own alarms and gets no broadcasts, so nothing inside the app
can promise a ring in that state. Only the clock app's copy can.

## Building

Needs a JDK 17, Android build-tools (aapt2, d8, zipalign, apksigner) and a platform `android.jar`.
No Gradle, no Android Studio: resources are reused from the previous release APK and only
`classes.dex` and the version in the manifest are replaced.

```bash
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath $ANDROID_JAR -d classes app/src/*.java
d8 --release --min-api 24 --lib $ANDROID_JAR --output dexout $(find classes -name '*.class')
# assemble: previous APK, minus META-INF, with the new classes.dex
python3 app/patch_manifest.py in.apk out.apk <versionCode> <oldVersionName> <newVersionName>
zipalign -p -f 4 unsigned.apk aligned.apk
apksigner sign --ks <keystore> --out SmartAlarm-Pro-v<version>.apk aligned.apk
```

The signing keystore lives in the private repo `touba-quran-app/smart-alarm-keys` (alias
`smartalarm`, CN=Kira). Every build from v4.0 on must use it so the update installs over the
previous version; only the versionCode needs bumping.
