package org.client.scrcpy;

/**
 * Catalog of adb commands available in the ADB terminal.
 *
 * <p>The bundled {@code libadb.so} is the full AOSP adb binary, so every adb
 * command that works on a Windows PC also works here — this catalog only
 * provides templates for autocomplete and the command list picker.</p>
 */
public final class AdbCommandCatalog {

    private AdbCommandCatalog() {
    }

    public static final String[] COMMANDS = {
            // ---- connection / server ----
            "devices",
            "devices -l",
            "connect 192.168.1.10:5555",
            "disconnect",
            "pair 192.168.1.10:37000 123456",
            "tcpip 5555",
            "usb",
            "mdns services",
            "mdns check",
            "start-server",
            "kill-server",
            "version",
            "help",
            "wait-for-device",
            "wait-for-recovery",
            "wait-for-bootloader",
            "wait-for-sideload",
            "reconnect",
            "reconnect device",
            "reconnect offline",

            // ---- device targeting ----
            "-s <serial> ",
            "-s <serial> shell ",
            "-d ",
            "-e ",

            // ---- install / files ----
            "install -r <apk-path>",
            "install-multiple <apk-part1> <apk-part2>",
            "uninstall <package>",
            "push <local> <remote>",
            "pull <remote> <local>",
            "push . /sdcard/Download/",
            "pull /sdcard/Download/ .",
            "backup -apk -shared -all",
            "restore <backup.ab>",
            "sideload <update.zip>",

            // ---- port forwarding ----
            "forward tcp:7008 tcp:7007",
            "forward --list",
            "forward --remove tcp:7008",
            "forward --remove-all",
            "reverse tcp:7007 tcp:7008",
            "reverse --list",
            "reverse --remove tcp:7007",
            "reverse --remove-all",

            // ---- privileges / reboot ----
            "root",
            "unroot",
            "remount",
            "disable-verity",
            "enable-verity",
            "reboot",
            "reboot bootloader",
            "reboot fastboot",
            "reboot sideload",
            "get-state",
            "get-serialno",
            "get-devpath",
            "getvar product",
            "bugreport",
            "bugreportz",
            "jdwp",
            "keygen /data/local/tmp/adbkey",
            "emu avd name",

            // ---- logcat (adb client command, streams live) ----
            "logcat",
            "logcat -d",
            "logcat -c",
            "logcat -v time *:W",
            "logcat -d -t 100",

            // ---- interactive shell (opens the ADB Shell screen instead) ----
            "shell",

            // ---- package manager ----
            "shell pm list packages",
            "shell pm list packages -3",
            "shell pm list packages -s",
            "shell pm path <package>",
            "shell pm install -r /sdcard/app.apk",
            "shell pm uninstall <package>",
            "shell pm clear <package>",
            "shell pm grant <package> <permission>",
            "shell pm revoke <package> <permission>",
            "shell pm dump <package>",

            // ---- activity manager ----
            "shell am start -n <component>",
            "shell am start -a android.intent.action.VIEW -d http://example.com",
            "shell am broadcast -a <action>",
            "shell am force-stop <package>",
            "shell am kill <package>",
            "shell am stack list",
            "shell am instrument <component>",

            // ---- window / display / settings ----
            "shell wm size",
            "shell wm size 1080x1920",
            "shell wm size reset",
            "shell wm density",
            "shell wm density reset",
            "shell wm dismiss-keyguard",
            "shell settings get system screen_off_timeout",
            "shell settings put system screen_off_timeout 600000",
            "shell settings get global adb_wifi_enabled",
            "shell settings get secure",

            // ---- properties ----
            "shell getprop",
            "shell getprop ro.build.version.release",
            "shell getprop ro.build.version.sdk",
            "shell getprop ro.product.model",
            "shell setprop debug.scrcpy.test 1",

            // ---- diagnostics ----
            "shell dumpsys battery",
            "shell dumpsys battery reset",
            "shell dumpsys window",
            "shell dumpsys display",
            "shell dumpsys input",
            "shell dumpsys package <package>",
            "shell dumpsys activity activities",
            "shell dumpsys media.audio_flinger",
            "shell top -n 1",
            "shell ps -A",
            "shell df -h",
            "shell cat /proc/meminfo",
            "shell cat /system/build.prop",
            "shell ls -la /sdcard/",
            "shell ls /data/local/tmp",
            "shell du -sh /sdcard/Download",
            "shell id",
            "shell whoami",
            "shell date",
            "shell uname -a",
            "shell which pm",
            "shell printenv",

            // ---- input / capture ----
            "shell screencap -p /sdcard/screen.png",
            "shell screenrecord /sdcard/rec.mp4",
            "shell input tap 500 500",
            "shell input swipe 500 1500 500 500 300",
            "shell input text hello",
            "shell input keyevent 26",
            "shell input keyevent KEYCODE_HOME",
            "shell keyevent 3",
            "shell getevent -l",
            "shell uiautomator dump /sdcard/ui.xml",
            "shell monkey -p <package> -c android.intent.category.LAUNCHER 1",

            // ---- services / misc ----
            "shell cmd package list packages",
            "shell cmd overlay list",
            "shell cmd device_config list",
            "shell service list",
            "shell content query --uri content://settings/system",
            "shell notification post -t title 'text'",
            "shell media volume --show --stream 3 --set 5",
            "shell svc power stayon true",
            "shell svc wifi disable",
            "shell svc wifi enable",
            "shell svc data enable",
            "shell setprop sys.powerctl reboot",
    };
}
