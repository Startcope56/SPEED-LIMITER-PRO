# MONOLABS

MONOLABS is an Android per-app network speed limiter. It routes selected apps through an
on-device `VpnService` forwarding engine, applies independent download/upload bandwidth buckets
per selected app, and reports live traffic rates in the ongoing VPN notification. The current
forwarding kernel supports IPv4 only; IPv6 traffic is routed into the VPN and blocked to prevent it
from bypassing the configured limits.

The Android VPN consent screen is shown before traffic is routed. Android displays its VPN key
indicator automatically; apps cannot write custom text into the system status bar.

## Build

Open the project in Android Studio and build the `app` debug variant, or download the debug APK
from the GitHub Actions artifact. The app targets Android 16 (API 36) and requires Android 10
(API 29) or later.

## License

The app and its adapted local VPN forwarding engine are licensed under GPL-3.0. See `LICENSE` and
`THIRD_PARTY_NOTICES.md`.
