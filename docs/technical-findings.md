# Technical findings

[Italiano](technical-findings.it.md) · [English index](../README.md)

## Steering-wheel input: observed architecture

The OEM steering input is not equivalent to Linux input events. `getevent` did not show the tested controls even with root access. OEM callbacks and routing logs did show right-side controls. The relevant path is `RpcKeyManager` / `IRpcKeyListener` → `CommonService` (`RpcContext`) → `HKService` / `CmdManager` → `BroadCastCmdExecutor`. The OEM broadcast action is `com.autoai.action.MEDIA_BUTTON`; it may be targeted to a package, so registering an ordinary broadcast receiver in another application is not sufficient. `com.autoai.action.HK` is a separate OEM path.

| Physical control | Observed OEM key code | Forwarding command where verified |
|---|---:|---|
| Mode | 4 | Not forwarded by our bridge |
| Volume down | 5 | Native volume |
| Volume up | 6 | Native volume |
| Mute | 7 | Not forwarded |
| Previous | 8 | CmdManager 258 / Android 88 |
| Next | 9 | CmdManager 259 / Android 87 |
| Answer | 10 | Not forwarded |
| Hang up | 11 | Not forwarded |

Observed phases: 0 down, 1 short release, 2 long-press threshold, 3 long release. Some callbacks are duplicated in several processes; counting all of them would risk duplicate actions. Long seek paths 274/275 are outside scope. Left-hand rocker and cruise controls were not visible in tested log streams; absence of logs does not prove that no interface exists.

Example of the log pattern (only normalized fields; no raw timestamps, process identifiers or device data):

```text
[CommonService][CmdManager] : doCmd pcgName cn.manstep.phonemirrorBox cmd 259 state 0 source 0
[CommonService][CmdManager] : doCmd pcgName cn.manstep.phonemirrorBox cmd 259 state 1 source 0
[CommonService][CmdManager] : doCmd pcgName cn.manstep.phonemirrorBox cmd 258 state 0 source 0
[CommonService][CmdManager] : doCmd pcgName cn.manstep.phonemirrorBox cmd 258 state 1 source 0
```

Live tests proved that the OEM did target AutoKit, even though static analysis alone had not established it. Injecting standard Android Next/Previous via ADB worked as a diagnostic; the permanent app instead sends the down/up pair to the **specific** active AutoKit `MediaController`, and requires a unique playing session. It rejects other packages, other sources and non-short events, clears incomplete pairs, and limits the down-to-up interval to 1800 ms. It discards the first historical Logcat record and restarts the reader after failure. The UI counters report acceptance of both dispatch calls, not independent proof of a track change. Observe the actual player as well.

The V2 startup path uses both `BOOT_COMPLETED` and `NotificationListenerService.onListenerConnected()`, with an opt-in preference and one worker per service. Logs include uptime to measure startup delay. It may still wait for the OS and media session to be ready. No guarantee of instantaneous boot or wake from sleep is made.

Avoid OEM `registerCmdChangeListener`: static inspection indicated that it can alter routing and the paired unregister implementation was a no-op in the inspected build. Our bridge does not register that callback, modify OEM routing, or use global dispatch.

## Instrument-cluster brightness

The cluster (in front of the steering wheel) is distinct from the main touchscreen. On the observed firmware, the OEM menu routes its cluster slider through `RpcClaManager` / `RpcClsManager` to:

| Interface field | Value |
|---|---|
| Action | `com.autoai.rpcservice.cls` |
| Service component | `com.autoai.rpcservice/com.autoai.rpcservice.RpcService` |
| Binder descriptor | `com.autoai.rpcservice.sdk.cls.aidl.IRpcServiceCls` |
| Read transaction | 20 (`getBackLightLevel()`, int) |
| Write transaction | 3 (`setBackLightLevel(int)`, int dispatch result) |
| Observed UI domain | 1–10 |

The ordinary local APK successfully bound to this service and read and changed the cluster brightness on the tested device. A missing value can be -1000. Setter result 0 was observed, but is a dispatch result, not a physical acknowledgment. The app verifies the descriptor, reads before every operation, restricts targets to 1–10, then reads back after a delay and retries reads if necessary. Manual read/write and day/night presets were tested while parked. Never reuse these transaction numbers on another firmware without verification.

The central display instead uses `CommonNativeManager.setBrightness` / `ComNative.setMainBrightness` and `m01-backlight`. The normal Android `screen_brightness` setting did not track the observed OEM slider. Do not write the driver directly. The central display stored distinct light-on/off profiles; the cluster retained a shared setpoint with native attenuation.

Light status RPC returns 0/1 and follows `gid [280:position_light]`. Full capture showed it stays at 1 across multiple lighting modes. `EXTRA_HEADLIGHT_STATE` has opposite polarity in the observed navigation broadcast. Neither signal is a proven direct ambient lux measurement. No standard Android light sensor was identified. A previous automatic test was therefore suspended, and deliberately omitted from public code.

## Bluetooth audio interruption: diagnostic finding

Two independent playback attempts showed the same sequence (normalized excerpt):

```text
BtServiceSDK[BtAudioManager]: onPlaybackStatusChanged state = true
##Music---BT###-BtAudio->: onPlaybackStatusChanged---->true----currentPlaying:false
BtService[BtAudioCommand]: button_pause onClicked
NforeServiceWrapper: reqAvrcpPause()
bt_btif: pause_ct
bt_btif: send_passthrough_cmd: key-code: 70, key-state: 0
##Music###-BtAudio->: focus false, no sendMeter
```

The OEM Bluetooth stack sends an AVRCP PAUSE after the phone reports playback. This explains the immediate interruption while using Android Auto with the original Bluetooth connection. The suspected caller is OEM `com.autoai.m01cbu.music.btaudio.BtAudio`; the precise conditional path has not been confirmed. Disabling only the media-audio profile was suggested, but it had already been disabled on the test device. Playback later recovered and remained working after reboot; the cause of recovery is unknown. This is **not** a confirmed permanent fix. Do not disable or replace the OEM Bluetooth service casually.

## Equalizer: diagnostic finding (unresolved)

The owner reports that saved Custom EQ is not applied on startup; visiting Sound restores it. Live capture showed `getSoundEffect :: value = 6` followed by three `SettingsService.setTune` calls and audio HAL/DSP activity. Observed bands were 100 Hz, 800 Hz and 10000 Hz. Personal preset values are omitted; they are not constants for a future fix. The bass operation also emitted a fallback-frequency warning; no conclusion about hardware register state is made.

The next read-only diagnostic is:

```powershell
adb -s $serial shell dumpsys activity services | Select-String -Pattern 'SettingsService|SettingService' -Context 3,10
```

This command had not yet been executed at the end of the session. A future implementation should read the stored user's EQ values and apply them once the audio service is ready, not hardcode a preset or repeatedly overwrite changes. No EQ code is shipped.
