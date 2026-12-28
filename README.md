# ZTE Linux Booster

Native Android companion app for automating a Termux + Debian (proot-distro) + XFCE setup on a non-root Android phone.

## What it does

- Starts Termux commands through the documented Termux `RUN_COMMAND` interface.
- Installs common Termux prerequisites (X11 repo, proot-distro, Termux:X11 and CLI tools).
- Installs Debian and an XFCE desktop with Thunar, terminal, Mousepad and basic utilities.
- Offers a lightweight XFCE compositing toggle.
- Starts Termux:X11 and the XFCE session.

## Important limitations

This is **not** a kernel or Android memory optimizer. Without root, Android apps cannot safely change CPU governors/frequencies, kernel ZRAM/swap, thermal limits or Android's process killer. The app does not promise extra physical RAM or faster hardware. On a 4 GB device, desktop workloads and large builds can still be killed by Android.

The app does not silently install Termux or run commands on first launch. The user must install Termux and Termux:X11 from compatible, trusted sources, grant the Termux command permission, and enable Termux's external-app command setting.

## Requirements

- Android 8.0+ (API 26+), ARM64 recommended.
- Termux installed (use the same signing/source family for Termux and its add-ons).
- Termux:X11 installed for graphical desktop use.
- Internet connection and sufficient free storage.
- In Termux, edit `~/.termux/termux.properties` and set:

```properties
allow-external-apps=true
```

Then restart Termux.

## Build the APK

Open the repository in Android Studio with JDK 17 and Gradle 8.13, or build from a shell:

```bash
gradle --no-daemon assembleDebug
```

The APK is created at:

`app/build/outputs/apk/debug/app-debug.apk`

Every push and pull request also triggers the GitHub Actions workflow. Download the generated APK from **Actions → Android APK → Artifacts**.

The CI artifact is a **debug APK**, not a Play Store release. For public release builds, configure a private signing key in GitHub Actions secrets and add a release signing configuration. Never commit keystore files or passwords.

## First launch

1. Install and open Termux once; let its initial setup finish.
2. Install Termux:X11 from its official release source.
3. Open ZTE Linux Booster.
4. Tap **Termux-Basis vorbereiten**.
5. If Android asks, grant **Run commands in Termux environment** to ZTE Linux Booster.
6. In Termux, set `allow-external-apps=true` in `~/.termux/termux.properties`, then restart Termux.
7. Tap the setup actions in order: Debian, then XFCE.
8. Start X11, then start XFCE.

Commands execute in Termux. Watch its terminal for package prompts, errors and completion. Do not tap multiple installation actions at once.

## Performance advice for 4 GB RAM

- Keep one XFCE panel and disable compositing.
- Avoid browser tabs and heavy IDEs while XFCE is running.
- Use `make -j2` or fewer parallel jobs.
- Keep Android battery optimization in mind; do not assume background sessions will remain alive.
- Do not create swap files inside a PRoot rootfs expecting them to act as real Android swap.

## Security

The app can request the Termux `RUN_COMMAND` permission. This is powerful: it lets this app execute commands inside the Termux environment. Review the source before granting it. This project sends only fixed, built-in setup commands; it has no analytics, ads, network client or remote command endpoint.

## License

MIT. See [LICENSE](LICENSE).
