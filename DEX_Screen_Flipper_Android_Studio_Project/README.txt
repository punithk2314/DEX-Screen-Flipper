DEX SCREEN FLIPPER — ANDROID STUDIO PROJECT

Target: Bliss OS / Android 9 (x86_64), minimum Android 6.

FEATURES
- Requests 0, 90, 180 and 270 degree global rotation through Android Settings.
- Automatic rotation toggle.
- Saves the previous accelerometer_rotation and user_rotation values before the first manual rotation.
- Restore saved settings button.
- Checks root access.

IMPORTANT LIMITATIONS
1. This project source is not a precompiled APK.
2. The app uses `su -c` and therefore requires a working root manager/su binary and user approval.
   ADB root (`adb root`) does NOT automatically guarantee that an installed app can use `su`.
3. Bliss OS may still enforce a fixed display orientation. In earlier tests on this Dell OptiPlex 3060,
   Android accepted a requested 90 degree rotation but mCurrentRotation stayed at ROTATION_0.
   This app cannot bypass a firmware/framework restriction by itself.
4. Automatic rotation requires a supported orientation sensor and firmware support.
5. The Restore button restores the settings captured before the first manual rotation. If no backup
   exists, it requests normal 0 degree rotation.

BUILD
- Open this folder in Android Studio.
- Allow Gradle sync.
- Build > Build Bundle(s) / APK(s) > Build APK(s).
- Install the generated APK on Bliss OS.
- On first use, approve the root request if prompted.

ADB connection used in prior troubleshooting (change IP if it changes):
adb connect 192.168.1.25:5555
