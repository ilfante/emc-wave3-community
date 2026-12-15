# Build, install, test and roll back

[Italiano](install.it.md) · [English index](../README.md)

## Prerequisites

Windows PowerShell, Android Studio JDK (or compatible JDK supporting `javac --release 8`), Android SDK platform 35, Build Tools 36.0.0 and platform-tools (ADB). These versions match the original build workflow. Use a trusted local connection to your own head unit; never expose ADB publicly. Enable debugging only for testing and disable it afterward if not needed.

## Build locally

From the repository directory:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
```

Optional: pass `-App steering` or `-App brightness`, `-Sdk`, `-Jdk` and `-KeyDirectory`. The script prompts for local signing passwords; keep the keys and passwords private and back them up securely. The output is `dist/emc-steering.apk` and `dist/emc-brightness.apk`. No device operation is performed. This rearranged build script has not been run on Windows in the release preparation environment.

**Existing private test installations:** the public build uses your own signing keys. It cannot update a previously installed APK signed with a different key. The brightness manifest is V4, so it also cannot upgrade a newer private version without an appropriate migration. Do not uninstall a working build merely to try this draft. Export your settings if needed and explicitly decide whether to replace it.

## Check the head unit

```powershell
adb devices -l
$serial = Read-Host 'Enter your ADB device serial from the list'
adb -s $serial shell getprop ro.build.fingerprint
adb -s $serial shell getprop ro.build.version.sdk
```

Stop if the hardware/firmware does not match; review the interfaces on the actual device first. Install only the app you intend to test:

```powershell
adb -s $serial install .\dist\emc-steering.apk
adb -s $serial install .\dist\emc-brightness.apk
```

## Steering bridge authorization (Android 9)

```powershell
adb -s $serial shell pm grant local.emc.steeringbridge android.permission.READ_LOGS
adb -s $serial shell "cmd notification allow_listener 'local.emc.steeringbridge/.MainActivity`$MediaAccess' 0"
adb -s $serial shell settings get secure enabled_notification_listeners
adb -s $serial shell am start -n local.emc.steeringbridge/.MainActivity
```

These are powerful permissions; grant only after inspecting the source. On firmware where `cmd notification` is unavailable, use the system notification access screen and select EMC Steering Bridge - Media. The enabled component must end in `MainActivity$MediaAccess`, not just `MainActivity`. On some firmware the log permission grant may be refused. Do not bypass platform security if refused.

Activate the bridge in its UI (ATTIVA = enable; DISATTIVA = disable; Accesso media = media access; Avvia all’accensione = start on boot). Start AutoKit and music; check Next and Previous, then test with AutoKit in the background. Stop playback and verify no unwanted commands. Switch to the radio and verify it behaves normally. The bridge only forwards when a unique playing media session belongs to AutoKit. Very rapid taps may be lost; a paused session will not be forwarded by this version. CarPlay needs a separate test. Enable boot startup only after passing the manual tests.

```powershell
adb -s $serial shell dumpsys activity services local.emc.steeringbridge
adb -s $serial logcat -d -s EMC_STEER
```

For an optional reboot test (parked only), `adb -s $serial reboot`; reconnect using your local setup. Do not manually launch the bridge before checking its service and logs. A process ID alone does not establish that the forwarding service works. Sleep/resume and physical ignition cycles require further testing.

## Brightness

Open EMC Luminosita while parked. Verify the initial value against Vehicle > Meter Setting > Backlight. Change by one step, check actual cluster and readback. Test Giorno 7 (day) and Notte 1 (night) only when visibility remains adequate. Tap the numeric value to refresh. Restore a comfortable brightness with + / - or the original menu before driving. This public build has no automatic brightness mode.

## Rollback

For the bridge, turn off startup and press DISATTIVA. To remove it completely:

```powershell
adb -s $serial shell "cmd notification disallow_listener 'local.emc.steeringbridge/.MainActivity`$MediaAccess' 0"
adb -s $serial shell pm revoke local.emc.steeringbridge android.permission.READ_LOGS
adb -s $serial uninstall local.emc.steeringbridge
```

For brightness, restore the desired value via the app or OEM menu before uninstalling (uninstallation does not reset the stored cluster brightness):

```powershell
adb -s $serial uninstall local.emc.brightnessui
```

No system APK restoration should be necessary because none is replaced. These procedures are device-specific; firmware recovery is outside the scope of the project.
