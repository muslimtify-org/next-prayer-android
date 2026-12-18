# Next Prayer (Android)

This repository is an example project. It is the finished code for the tutorial **[Prayer times on Android, offline, with Kotlin and Compose](https://www.muslimtify.org/blog/prayer-times-on-android-offline-with-libmuslim)**, which builds it step by step with the [`org.muslimtify.libmuslim:prayertimes`](https://central.sonatype.com/artifact/org.muslimtify.libmuslim/prayertimes) library. Read the tutorial first if you want to know why the code is written the way it is.

The same tutorial is on [Medium](https://medium.com/@rizkirakasiwi09/prayer-times-on-android-offline-with-kotlin-and-compose-f2b9823f0504) and [dev.to](https://dev.to/rizukirr/prayer-times-on-android-offline-with-kotlin-and-compose-3ige).

The app is one Jetpack Compose screen that shows the next prayer and a live countdown to it.

<img src="docs/screenshot.png" alt="Next Prayer, Makkah, KEMENAG method" width="320">

## Run it

You need the Android SDK with platform 37 and JDK 21. The library's AAR already contains the compiled C, so no NDK is needed.

```sh
./gradlew installDebug                 # build and install on a device or emulator
./gradlew connectedDebugAndroidTest    # run the UI tests on it
```

All the app code is in `app/src/main/kotlin/org/muslimtify/nextprayer/MainActivity.kt`. The tests in `app/src/androidTest` pin the clock to check the countdown before and after Isha. They run on a device or emulator, because the library's native code is built for Android only.
