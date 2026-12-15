# EMC Wave 3 / Kaiyi X3 Pro — community infotainment tools

![EMC Wave 3 Community — project cover](docs/images/emc-community-cover.jpg)

*Illustrative community artwork, not a photograph of the installed system. CarPlay compatibility has not yet been independently tested.*

Independent, unofficial research and small Android utilities for the AutoAI-based Android 9 head unit. Built to make steering-wheel media buttons and instrument-cluster brightness usable without replacing OEM firmware.

[Italiano — documentazione completa](README.it.md) · [Technical findings](docs/technical-findings.md) · [Build and install](docs/install.md) · [Open issues](docs/open-issues.md)

## Why this repository exists

After troubleshooting an infotainment system for months, we found working solutions that other owners might otherwise have to rediscover. This repository shares our own app source code, a local build procedure and the relevant interface findings. It is intended for owners and developers working on their own equipment, not as a universal compatibility claim.

## What works

| Feature | Evidence / status |
| --- | --- |
| Next / Previous with AutoKit + Android Auto | Confirmed on the vehicle, including background playback |
| Ottocast | Track changing reported working; exact model and independent routing not established |
| Boot startup of steering bridge | Confirmed after a full reboot without opening the app; initial delay observed |
| Earlier startup via notification listener | Included in V2 source; improvement not independently timed |
| Instrument-cluster brightness | Manual +/- and day 7 / night 1 presets tested on the vehicle |
| Apple CarPlay | Not yet tested independently |
| Automatic ambient-light brightness | Not implemented in public build; position-light status is unsuitable |
| Custom EQ restoration | Investigation only |

## The two applications

### EMC Steering Bridge

![Steering Bridge promotional artwork](docs/images/steering-bridge-cover.jpg)

<img src="apps/steering/res/mipmap-nodpi/ic_launcher.png" width="72" alt="Steering Bridge app icon">

Restores the Next / Previous steering-wheel media controls for the tested AutoKit / Android Auto setup. Ottocast track changing was also observed. CarPlay remains to be tested separately.

[Source code](apps/steering/) · [Installation](docs/install.md)

### EMC Brightness Control

![Brightness Control promotional artwork](docs/images/brightness-control-cover.jpg)

<img src="apps/brightness/res/mipmap-nodpi/emc_icon.png" width="72" alt="Brightness Control app icon">

Manual instrument-cluster brightness adjustment with quick day and night presets. Automatic switching is not part of this source preview.

[Source code](apps/brightness/) · [Installation](docs/install.md)

## Tested platform

- Vehicle: EMC Wave 3, related Kaiyi X3 Pro platform (other variants unverified).
- Head unit: AutoAI (Dalian), XAUTO M01, NXP i.MX8QuadXPlus; Android 9 / API 28, ARM64.
- Observed firmware: `Android/m01cbu2/m01cbu2:9/M0.20.00.03.00105.S01/20220609:userdebug/dev-keys`.
- AutoKit package: `cn.manstep.phonemirrorBox`. Carlinkit 2 was used for Android Auto testing.

## Contents

- `apps/steering/`: foreground steering bridge with targeted MediaSession dispatch, opt-in boot startup, and local diagnostics.
- `apps/brightness/`: manual cluster brightness client using the original Binder service. Reads before writes and checks the value afterward.
- `build.ps1`: Windows Android SDK build and local signing; does not touch the vehicle.
- `tools/observe-steering.ps1`: read-only diagnostic filter.
- `docs/`: interface mapping, installation/rollback, limitations and open issues.

## Safety and privacy

Test only while safely parked. Confirm the exact firmware and interface before installing; transaction numbers are not portable APIs. Brightness level 1 may be too dark in some conditions; the driver must retain a readable instrument cluster. No bootloader, firmware, MCU, CAN, SELinux, OEM APK, or system partition changes are required by these utilities. Do not repurpose cruise-control or other driving-related controls.

The steering bridge requests sensitive `READ_LOGS` and notification-listener access for media sessions. Review the source before granting them. It does not read notification contents, persist raw log lines, or send data to a network. Neither app declares Internet permission. Log output contains bridge status. Disable or uninstall the app to revoke its operational access; see the rollback instructions.

No original manufacturer binaries, raw logs, serial numbers, network addresses, private signing keys, account information or personal photos are included. Names of OEM components are used only for interoperability and identification.

## Build status and licensing

The app interface currently uses Italian labels; English documentation includes the button meanings. The Java sources were recovered from the working development scripts. The public brightness build intentionally uses the manual V4 logic, with the later icon. The steering source is V2 (version code 4); the earlier V1 behavior was verified live. The reorganized public build script and combined public package have been statically checked but have **not** been built or installed in this release environment. No signed APK is supplied. Build locally following the guide.

Original source code and documentation are provided under the [MIT license](LICENSE). OEM software is not part of this project. This is a source preview, not a fully validated binary release.

Developed through vehicle testing and AI-assisted coding/research (ChatGPT and Codex). Contributions and additional firmware test reports are welcome; redact personal data before posting.
