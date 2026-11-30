# Scrcpy for Android

- This application is android port to desktop applicaton [**Scrcpy**](https://github.com/Genymobile/scrcpy).

- This application mirrors display and touch controls from a remote android device to android device.

- Scrcpy for Android uses the ADB interface to connect to the android device to be mirrored, either over the network (WiFi) or over a USB cable.

## Download

- [IzzyOnDroid](https://apt.izzysoft.de/fdroid/index/apk/org.client.scrcpy)
- [GitHub APK: scrcpy-release.apk](https://github.com/zwc456baby/ScrcpyForAndroid/releases)

## Screenshot

![home](home.jpg)

## Instructions to use (WiFi)

- Make sure both devices are on same local network.
- Enable **ADB-connect/ADB-wireless/ADB over network** on the device to be mirrored. 
- Open scrcpy-android app and enter ip address of device to be mirrored.
- Select display parameters and bitrate from drop-down menu(1280x720 and 2Mbps works best).
- Set **Navbar** switch if the device to be mirrored has only hardware navigation buttons.
- Hit **start** button.
- Accept and trust(check always allow from this computer) the ADB connection prompt on target device(Some custom roms don't have this prompt).
- Thats all! You should be seeing the screen of remote android device.
- To wake up the remote device, **double tap anywhere on screen**.
- To put the remote device to sleep, **close proxmity sensor and double tap anywhere on the screen**. 
- To bring back the local android system navbar while mirroring the remote device, **swipe up from the bottom edge of screen**.



## Instructions to use (USB)

- Connect the target device to this phone with a USB cable (USB-C to USB-C, or an OTG adapter).
- Enable **USB debugging** in Developer options on the target device.
- Open the app. When an ADB-capable USB device is detected, the address field is automatically pre-selected to `USB: <device>`.
  - You can also tap the address drop-down and choose the `USB:` entry manually.
- Select display parameters and bitrate from the drop-down menus, same as the WiFi flow.
- Hit **start**.
- Grant the USB permission prompt on this phone, then accept the **Allow USB debugging?** prompt on the target device (check *Always allow from this computer* to skip it next time).


## Connecting to public network devices



>  The public network port of the device needs to be open for access



### Connection Example

- 192.168.1.222

- host.example.com:5555

- [2000:2000:2000:2000::2000]:5555

## Code Reference

- [scrcpy-android](https://gitlab.com/las2mile/scrcpy-android)
- [scrcpy](https://github.com/Genymobile/scrcpy)

## Bundled adb binary

The `libadb.so` files in `app/src/main/jniLibs/` are built from
[lzhiyong/android-sdk-tools](https://github.com/lzhiyong/android-sdk-tools).

That project's sources are vendored in [`platform-tools/`](platform-tools)
(see [VENDOR.md](platform-tools/VENDOR.md)), and
[`.github/workflows/build-adb.yml`](.github/workflows/build-adb.yml) builds the four ABIs
from the vendored copy. The build no longer downloads the upstream repository,
so force-pushes there can't break it.

> Note: [`platform-tools/`](platform-tools) builds platform-tools **36.0.0**
> (API 30, Android 11+), while [`platform-tools-34/`](platform-tools-34)
> builds platform-tools **34.0.0** for **API 24 (Android 7.0+)**, matching the
> existing `jniLibs` binaries. Their workflows are
> [`build-adb.yml`](.github/workflows/build-adb.yml) and
> [`build-adb-34.yml`](.github/workflows/build-adb-34.yml).

## Full ADB command support

The bundled `libadb.so` is the full AOSP adb binary, so **every adb command
that works on a Windows PC also works in this app**. Open
**ADB Terminal / Pair** and either:

- type any command with **autocomplete** (over ~150 templates: `pair`,
  `connect`, `devices -l`, `shell …`, `push`, `pull`, `install`, `logcat`,
  `forward`, `reverse`, `tcpip`, `mdns`, `reboot`, `getprop`, `dumpsys`,
  `settings`, `input`, `uiautomator`, …), or
- tap **Cmds** to open the full command picker.

Long-running commands (`logcat`, `top`, …) can be stopped with the **Stop**
button; `shell` opens the interactive ADB Shell screen.

## scrcpy CLI arguments

The **scrcpy CLI arguments** field on the main screen accepts the same
command-line syntax as the official desktop scrcpy client. Arguments override
the GUI dropdowns. Supported:

```
-m, --max-size <value>        limit width/height (e.g. 800)
-b, --video-bit-rate <value>  bitrate: 8M, 2000K or 8000000
--max-fps <value>             limit framerate (e.g. 30)
--video-codec <name>          h264 or h265
--video-encoder <name>        MediaCodec encoder name
--no-audio                    disable audio forwarding
--force-adb-forward           always use adb forward (default here)
-n, --no-control              read-only mirror
-h, --help                    list supported arguments
-v, --version                 show version
```

Example: `-m 1280 -b 4M --max-fps 30 --video-codec h265 --no-audio`

All other official scrcpy options (`--record`, `--window-title`, `--serial`,
`--crop`, `--camera-*`, …) are accepted but ignored, because the server
bundled in this fork does not implement them; unknown options report an error
before connecting.

