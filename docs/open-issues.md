# Roadmap and known limitations

[Italiano](open-issues.it.md) · [English index](../README.md)

- **Custom EQ on boot:** investigate SettingsService; no fix yet.
- **Google voice / microphone with Carlinkit 2:** commands reportedly not heard; trace the input path and determine whether the original microphone is accessible. No solution verified.
- **Android Auto debug overlay:** the developer option “Enable debug overlay” was found enabled and identified as likely cause of green template/debug text. Disable it on the phone; reconnection still needs confirmation.
- **Auto brightness:** investigate a trustworthy ambient signal or an opt-in solar calculation. Position lights alone are not suitable. Keep manual controls available.
- **Steering brightness shortcuts:** left rocker input remains unidentified. Avoid modifying controls for cruise/limiter/other driving functions.
- **Steering bridge:** measure V2 boot latency, test ignition sleep/resume, CarPlay and additional Ottocast configurations. Extremely fast taps can be lost. Do not claim universal compatibility.
- **Launcher:** external icons appeared smaller than OEM icons; changing the PNG to 212 × 212 nodpi did not visibly solve it. Keep launcher untouched.
- **Italian OEM localization:** deferred. Original firmware remains unmodified.

For a useful contribution, include only vehicle/head-unit model, Android version, firmware build, precise symptoms, a minimal sanitized log excerpt, and test/rollback results. Do not upload complete logcat dumps, original firmware images, personal screenshots or keys.
