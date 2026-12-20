# Lockbizz TV Helper

A small phone app for shop owners. One button puts the Lockbizz TV app on a TV over Wi-Fi and
switches protection on, so the customer cannot remove it. No cable and no computer.

## What the shop owner does
1. Phone and TV on the same Wi-Fi (or the TV on the phone's hotspot).
2. On the TV: Settings -> Developer options -> USB debugging ON (and Network debugging, if the TV shows it).
3. Open this app, tap **Install and activate TV**, press OK on the TV when it asks.
4. Type the binding code from the Lockbizz website on the TV.

## Build (Android Studio)
1. File -> Open -> choose this folder. Let Gradle sync finish (JDK 17).
2. Build -> Generate Signed Bundle / APK -> APK -> use your existing .jks -> release.
3. Install `app/release/app-release.apk` on the shop owner's phone.

## Settings
`app/src/main/java/pk/lockbizz/helper/Config.kt` holds the website address. The app asks
`<API_BASE>tv-app` for the TV app's download link and checksum, so the website must have that
address live and the TV app link saved in Super Admin.

## Limits
- Works only on TVs that accept debugging over the network (port 5555). Some TVs do not.
- A Google account on the TV must be removed before protection can be switched on.
- Tests: `app/src/test` (run with Gradle `testDebugUnitTest`).
