# Next Prayer (Android)

A one-screen Jetpack Compose app that shows the next prayer and a live countdown to it, built on [`org.muslimtify.libmuslim:prayertimes`](https://central.sonatype.com/artifact/org.muslimtify.libmuslim/prayertimes). It is the companion project for the article "Prayer times on Android, offline, with Kotlin and Compose".

<img src="docs/screenshot.png" alt="Next Prayer, Makkah, KEMENAG method" width="320">

## Run it

You need the Android SDK with platform 37 and JDK 21. The library's AAR already contains the compiled C, so no NDK is needed.

```sh
./gradlew installDebug                 # build and install on a device or emulator
./gradlew connectedDebugAndroidTest    # run the UI tests on it
```

All the app code is in `app/src/main/kotlin/org/muslimtify/nextprayer/MainActivity.kt`. The tests in `app/src/androidTest` pin the clock to check the countdown before and after Isha. They run on a device or emulator, because the library's native code is built for Android only.
