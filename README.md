# MONOLABS

An original Android prototype for configuring shared download and upload speed limits. The interface includes `Mb/s` and `Kb/s` selectors and a demo start/stop state.

## Important limitation

This prototype does not change network traffic. Android does not expose a general API for an app to cap another app's or the device's connection speed. A working limiter needs a properly implemented VPN/tunnel and its packet-forwarding and traffic-shaping components. The Start button is explicitly a visual demo and does not request VPN permissions.

## Build

Open this project in Android Studio and build the `app` debug variant. It targets Android 15 (API 35) and supports Android 8.0 (API 26) and later.
