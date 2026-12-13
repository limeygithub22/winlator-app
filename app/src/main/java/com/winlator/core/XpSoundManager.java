package com.winlator.core;

import android.content.Context;

import com.winlator.xenvironment.RootFS;

import java.io.File;

/**
 * Installs the bundled Windows XP sounds into the container's Media folder and
 * writes the default Windows XP sound scheme (HKCU\AppEvents) to user.reg.
 * The WAV files are extracted from the Windows XP x64 media by the rootfs.
 */
public abstract class XpSoundManager {
    /* Default XP sound scheme, as defined by HIVEDEF.INF on the XP x64 CD. */
    private static final String[][] DEFAULT_SCHEME = {
        {"\\.Default", "Windows XP Ding.wav"},
        {"CriticalBatteryAlarm", "Windows XP Battery Critical.wav"},
        {"DeviceConnect", "Windows XP Hardware Insert.wav"},
        {"DeviceDisconnect", "Windows XP Hardware Remove.wav"},
        {"DeviceFail", "Windows XP Hardware Fail.wav"},
        {"LowBatteryAlarm", "Windows XP Battery Low.wav"},
        {"MailBeep", "Windows XP Notify.wav"},
        {"SystemAsterisk", "Windows XP Error.wav"},
        {"SystemExclamation", "Windows XP Exclamation.wav"},
        {"SystemExit", "Windows XP Shutdown.wav"},
        {"SystemHand", "Windows XP Critical Stop.wav"},
        {"SystemNotification", "Windows XP Balloon.wav"},
        {"SystemStart", "Windows XP Startup.wav"},
        {"WindowsLogoff", "Windows XP Logoff Sound.wav"},
        {"WindowsLogon", "Windows XP Logon Sound.wav"},
        {"Explorer\\EmptyRecycleBin", "Windows XP Recycle.wav"},
        {"Explorer\\Navigating", "Windows XP Start.wav"},
    };

    public static void install(Context context) {
        File rootDir = RootFS.find(context).getRootDir();
        File srcDir = new File(rootDir, "opt/xpsounds");
        if (!srcDir.isDirectory()) return;

        File mediaDir = new File(rootDir, RootFS.WINEPREFIX + "/drive_c/windows/Media");
        if (!mediaDir.isDirectory() && !mediaDir.mkdirs()) return;

        File[] sounds = srcDir.listFiles();
        if (sounds == null) return;
        for (File sound : sounds) {
            if (!sound.isFile() || !sound.getName().toLowerCase().endsWith(".wav")) continue;
            File dst = new File(mediaDir, sound.getName());
            if (!dst.isFile() || dst.length() != sound.length()) FileUtils.copy(sound, dst);
        }

        File userRegFile = new File(rootDir, RootFS.WINEPREFIX + "/user.reg");
        try (WineRegistryEditor registryEditor = new WineRegistryEditor(userRegFile)) {
            for (String[] entry : DEFAULT_SCHEME) {
                String key = "AppEvents\\Schemes\\Apps\\" + entry[0];
                String value = "C:\\windows\\Media\\" + entry[1];
                setIfEmpty(registryEditor, key + "\\.Default", value);
                setIfEmpty(registryEditor, key + "\\.Current", value);
            }
        }
    }

    private static void setIfEmpty(WineRegistryEditor registryEditor, String key, String value) {
        String current = registryEditor.getStringValue(key, "");
        if (current == null || current.isEmpty()) registryEditor.setStringValue(key, "", value);
    }
}
