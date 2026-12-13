package com.winlator.core;

import android.content.Context;

import com.winlator.xenvironment.RootFS;

import java.io.File;

/**
 * Applies Windows XP font settings to the container's Wine registry:
 * ClearType font smoothing and the default console font.
 */
public abstract class XpFontManager {
    public static void install(Context context) {
        File rootDir = RootFS.find(context).getRootDir();
        File userRegFile = new File(rootDir, RootFS.WINEPREFIX + "/user.reg");
        if (!userRegFile.isFile()) return;

        try (WineRegistryEditor registryEditor = new WineRegistryEditor(userRegFile)) {
            // ClearType font smoothing (XP default).
            registryEditor.setStringValue("Control Panel\\\\Desktop", "FontSmoothing", "2");
            registryEditor.setDwordValue("Control Panel\\\\Desktop", "FontSmoothingType", 2);
            registryEditor.setDwordValue("Control Panel\\\\Desktop", "FontSmoothingGamma", 0x578); // 1400
            registryEditor.setDwordValue("Control Panel\\\\Desktop", "FontSmoothingOrientation", 1);

            // Default console font (Lucida Console, 12pt-ish).
            registryEditor.setStringValue("Console", "FaceName", "Lucida Console");
            registryEditor.setDwordValue("Console", "FontSize", 0x000c0000);
            registryEditor.setDwordValue("Console", "FontWeight", 400);
        }
    }
}
