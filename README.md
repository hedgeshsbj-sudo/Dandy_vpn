# Dandy VPN

Android VPN client project for phones and tablets.

## Current implementation

- Android-first interface with country and server selection.
- Manual import of supported server URI links.
- HTTPS subscription import with Base64 decoding for URI-list subscriptions.
- Imported server links are stored locally in app preferences.
- APK build workflows are configured through GitHub Actions.

## VPN engine status

**The VPN tunnel is not integrated yet.** The Connect action does not establish a VPN connection. Cloudflare WARP is shown as a planned integration entry, but device registration and the sing-box/libbox runtime are still required before WARP or imported profiles can connect.

The planned engine is sing-box/libbox. Its Android integration requires an Android `VpnService`, a libbox `PlatformInterface` implementation, and the engine command/service lifecycle. See the official [libbox Android library](https://github.com/singbox-android/libbox) and [sing-box for Android](https://github.com/SagerNet/sing-box-for-android).

## Subscription import limitations

The current importer accepts HTTPS subscription responses containing newline-separated VLESS, VMess, Trojan, Shadowsocks, Hysteria2, TUIC, SOCKS, or WireGuard URI links, including Base64-encoded URI lists. It does not yet parse Clash YAML or sing-box JSON subscriptions, refresh subscriptions automatically, or validate connectivity.

## Requirements for real connections

A client needs valid server endpoints and credentials. Dandy VPN does not provide third-party VPN accounts or guarantee public servers. WARP will require a successful Cloudflare WARP device registration.

## Build

The repository includes GitHub Actions workflows that build a debug APK on pushes to `main` and on manual workflow dispatch.
