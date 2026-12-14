# OneButton Keyboard

An Android keyboard (`InputMethodService`) with **only 1 button**.
The button says **`Suprise :3`** and tapping it types **`ဂျီရို့ကိုချစ်တယ်`**.

## Download APK
- Signed production APK: [`releases/OneButtonKeyboard-v1.0.0-release.apk`](releases/OneButtonKeyboard-v1.0.0-release.apk)

## Setup on Android
1. Install `OneButtonKeyboard-v1.0.0-release.apk`.
2. Open **OneButton Keyboard** and tap **Open Android Keyboard Settings** to enable it.
3. Tap **Switch Active Keyboard** and select **OneButton Keyboard (1 Key)**.
4. Use the built-in **Test Sandbox** or any app to tap **`Suprise :3`**.

## Build from Source
```bash
./gradlew assembleDebug
# Or for a signed release build (requires local keystore.properties):
./gradlew assembleRelease
```
