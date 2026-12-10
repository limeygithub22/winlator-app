package com.winlator.core;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

import com.winlator.win32.MSBitmap;
import com.winlator.xenvironment.RootFS;
import com.winlator.xserver.ScreenInfo;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

public abstract class WineThemeManager {
    public enum Theme {LIGHT, DARK, XP}
    public enum BackgroundType {IMAGE, COLOR}
    public static final String DEFAULT_DESKTOP_THEME = Theme.LIGHT+","+BackgroundType.IMAGE+",#0277bd";
    public static final String DEFAULT_WALLPAPER_ID = "wallpaper-1";

    public static class ThemeInfo {
        public final Theme theme;
        public final BackgroundType backgroundType;
        public final int backgroundColor;
        public final String wallpaperId;

        public ThemeInfo(String value) {
            String[] values = value.split(",");
            theme = Theme.valueOf(values[0]);

            if (values.length < 3) {
                backgroundColor = Color.parseColor(values[1]);
                backgroundType = BackgroundType.IMAGE;
            }
            else {
                backgroundType = BackgroundType.valueOf(values[1]);
                backgroundColor = Color.parseColor(values[2]);
            }

            String lastValue = values[values.length-1];
            wallpaperId = lastValue.startsWith("wallpaper-") ? lastValue : (lastValue.equals("0") ? DEFAULT_WALLPAPER_ID : "user-wallpaper");
        }
    }

    public static void apply(Context context, ThemeInfo themeInfo, ScreenInfo screenInfo) {
        File rootDir = RootFS.find(context).getRootDir();
        File userRegFile = new File(rootDir, RootFS.WINEPREFIX+"/user.reg");
        String background = Color.red(themeInfo.backgroundColor)+" "+Color.green(themeInfo.backgroundColor)+" "+Color.blue(themeInfo.backgroundColor);

        if (themeInfo.backgroundType == BackgroundType.IMAGE) createWallpaperBMPFile(context, themeInfo.wallpaperId, screenInfo);

        try (WineRegistryEditor registryEditor = new WineRegistryEditor(userRegFile)) {
            if (themeInfo.backgroundType == BackgroundType.IMAGE) {
                registryEditor.setStringValue("Control Panel\\Desktop", "Wallpaper", RootFS.getDosUserCachePath()+"\\wallpaper.bmp");
            }
            else registryEditor.removeValue("Control Panel\\Desktop", "Wallpaper");

            if (themeInfo.theme == Theme.LIGHT) {
                registryEditor.setStringValue("Control Panel\\Colors", "ActiveBorder", "245 245 245");
                registryEditor.setStringValue("Control Panel\\Colors", "ActiveTitle", "96 125 139");
                registryEditor.setStringValue("Control Panel\\Colors", "Background", background);
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonAlternateFace", "245 245 245");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonDkShadow", "158 158 158");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonFace", "245 245 245");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonHilight", "224 224 224");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonLight", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonShadow", "158 158 158");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonText", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "GradientActiveTitle", "96 125 139");
                registryEditor.setStringValue("Control Panel\\Colors", "GradientInactiveTitle", "117 117 117");
                registryEditor.setStringValue("Control Panel\\Colors", "GrayText", "158 158 158");
                registryEditor.setStringValue("Control Panel\\Colors", "Hilight", "2 136 209");
                registryEditor.setStringValue("Control Panel\\Colors", "HilightText", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "HotTrackingColor", "2 136 209");
                registryEditor.setStringValue("Control Panel\\Colors", "InactiveBorder", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "InactiveTitle", "117 117 117");
                registryEditor.setStringValue("Control Panel\\Colors", "InactiveTitleText", "200 200 200");
                registryEditor.setStringValue("Control Panel\\Colors", "InfoText", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "InfoWindow", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "Menu", "245 245 245");
                registryEditor.setStringValue("Control Panel\\Colors", "MenuBar", "245 245 245");
                registryEditor.setStringValue("Control Panel\\Colors", "MenuHilight", "2 136 209");
                registryEditor.setStringValue("Control Panel\\Colors", "MenuText", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "Scrollbar", "245 245 245");
                registryEditor.setStringValue("Control Panel\\Colors", "TitleText", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "Window", "245 245 245");
                registryEditor.setStringValue("Control Panel\\Colors", "WindowFrame", "158 158 158");
                registryEditor.setStringValue("Control Panel\\Colors", "WindowText", "0 0 0");
            }
            else if (themeInfo.theme == Theme.DARK) {
                registryEditor.setStringValue("Control Panel\\Colors", "ActiveBorder", "48 48 48");
                registryEditor.setStringValue("Control Panel\\Colors", "ActiveTitle", "33 33 33");
                registryEditor.setStringValue("Control Panel\\Colors", "Background", background);
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonAlternateFace", "33 33 33");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonDkShadow", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonFace", "33 33 33");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonHilight", "48 48 48");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonLight", "48 48 48");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonShadow", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonText", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "GradientActiveTitle", "33 33 33");
                registryEditor.setStringValue("Control Panel\\Colors", "GradientInactiveTitle", "33 33 33");
                registryEditor.setStringValue("Control Panel\\Colors", "GrayText", "117 117 117");
                registryEditor.setStringValue("Control Panel\\Colors", "Hilight", "2 136 209");
                registryEditor.setStringValue("Control Panel\\Colors", "HilightText", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "HotTrackingColor", "2 136 209");
                registryEditor.setStringValue("Control Panel\\Colors", "InactiveBorder", "48 48 48");
                registryEditor.setStringValue("Control Panel\\Colors", "InactiveTitle", "33 33 33");
                registryEditor.setStringValue("Control Panel\\Colors", "InactiveTitleText", "117 117 117");
                registryEditor.setStringValue("Control Panel\\Colors", "InfoText", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "InfoWindow", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "Menu", "33 33 33");
                registryEditor.setStringValue("Control Panel\\Colors", "MenuBar", "48 48 48");
                registryEditor.setStringValue("Control Panel\\Colors", "MenuHilight", "2 136 209");
                registryEditor.setStringValue("Control Panel\\Colors", "MenuText", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "Scrollbar", "48 48 48");
                registryEditor.setStringValue("Control Panel\\Colors", "TitleText", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "Window", "48 48 48");
                registryEditor.setStringValue("Control Panel\\Colors", "WindowFrame", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "WindowText", "255 255 255");
            }
            else if (themeInfo.theme == Theme.XP) {
                // Windows XP Luna color scheme
                registryEditor.setStringValue("Control Panel\\Colors", "ActiveBorder", "212 208 200");
                registryEditor.setStringValue("Control Panel\\Colors", "ActiveTitle", "10 36 106");
                registryEditor.setStringValue("Control Panel\\Colors", "Background", background);
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonAlternateFace", "212 208 200");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonDkShadow", "64 64 64");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonFace", "236 233 216");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonHilight", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonLight", "241 239 226");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonShadow", "172 168 153");
                registryEditor.setStringValue("Control Panel\\Colors", "ButtonText", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "GradientActiveTitle", "166 202 240");
                registryEditor.setStringValue("Control Panel\\Colors", "GradientInactiveTitle", "192 192 192");
                registryEditor.setStringValue("Control Panel\\Colors", "GrayText", "128 128 128");
                registryEditor.setStringValue("Control Panel\\Colors", "Hilight", "49 106 197");
                registryEditor.setStringValue("Control Panel\\Colors", "HilightText", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "HotTrackingColor", "0 0 128");
                registryEditor.setStringValue("Control Panel\\Colors", "InactiveBorder", "212 208 200");
                registryEditor.setStringValue("Control Panel\\Colors", "InactiveTitle", "128 128 128");
                registryEditor.setStringValue("Control Panel\\Colors", "InactiveTitleText", "212 208 200");
                registryEditor.setStringValue("Control Panel\\Colors", "InfoText", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "InfoWindow", "255 255 225");
                registryEditor.setStringValue("Control Panel\\Colors", "Menu", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "MenuBar", "236 233 216");
                registryEditor.setStringValue("Control Panel\\Colors", "MenuHilight", "49 106 197");
                registryEditor.setStringValue("Control Panel\\Colors", "MenuText", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "Scrollbar", "212 208 200");
                registryEditor.setStringValue("Control Panel\\Colors", "TitleText", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "Window", "255 255 255");
                registryEditor.setStringValue("Control Panel\\Colors", "WindowFrame", "0 0 0");
                registryEditor.setStringValue("Control Panel\\Colors", "WindowText", "0 0 0");
            }
        }
    }

    public static final String DEFAULT_VISUAL_STYLE_NAME = "xp.msstyles";

    /**
     * Applies a user-supplied Windows XP visual style (.msstyles) to the container's Wine prefix.
     * The file is copied into the prefix resources/themes directory and activated through the
     * Wine ThemeManager registry keys. No copyrighted Microsoft files are bundled by Winlator;
     * the caller must supply a valid .msstyles file.
     *
     * In addition to the ThemeManager keys, the colors, metrics, fonts, flat-menu and gradient
     * caption settings are written directly from the .msstyles [SysMetrics] section into the
     * registry (both Control Panel\Colors and Wine's Temporary System Parameters cache). This
     * mirrors what winecfg does when applying a visual style and avoids relying on Wine's
     * process-start parsing alone, which was leaving the look partially applied.
     */
    public static void applyMSStyles(Context context, File msstylesFile) {
        if (msstylesFile == null || !msstylesFile.isFile()) return;
        File rootDir = RootFS.find(context).getRootDir();
        File themesDir = new File(rootDir, RootFS.WINEPREFIX + "/drive_c/windows/resources/themes");
        if (!themesDir.exists() && !themesDir.mkdirs()) return;
        File dstFile = new File(themesDir, DEFAULT_VISUAL_STYLE_NAME);
        if (!msstylesFile.equals(dstFile)) FileUtils.copy(msstylesFile, dstFile);
        if (!dstFile.isFile()) return;

        String msstylesText = readMsstylesText(msstylesFile);
        String colorName = detectVisualStyleColorName(msstylesFile);
        // Parse the [SysMetrics] section of the msstyles file.
        java.util.Map<String, String> sysMetrics = parseSysMetrics(msstylesText);

        File userRegFile = new File(rootDir, RootFS.WINEPREFIX + "/user.reg");
        try (WineRegistryEditor registryEditor = new WineRegistryEditor(userRegFile)) {
            registryEditor.setStringValue("Software\\Microsoft\\Windows\\CurrentVersion\\ThemeManager", "ThemeActive", "1");
            registryEditor.setStringValue("Software\\Microsoft\\Windows\\CurrentVersion\\ThemeManager", "DllName", "C:\\windows\\resources\\themes\\" + DEFAULT_VISUAL_STYLE_NAME);
            registryEditor.setStringValue("Software\\Microsoft\\Windows\\CurrentVersion\\ThemeManager", "ColorName", colorName);
            registryEditor.setStringValue("Software\\Microsoft\\Windows\\CurrentVersion\\ThemeManager", "SizeName", "NormalSize");
            String[][] colorPairs = buildColorPairs(sysMetrics);
            boolean haveColors = colorPairs.length > 0;
            // If we managed to extract colors from the msstyles, mark as already loaded so Wine
            // keeps our manually-written values; otherwise let Wine parse the file itself.
            registryEditor.setStringValue("Software\\Microsoft\\Windows\\CurrentVersion\\ThemeManager", "LoadedBefore", haveColors ? "1" : "0");

            // Write the color palette to both the standard and Wine's cached location.
            for (String[] pair : colorPairs) {
                registryEditor.setStringValue("Control Panel\\Colors", pair[0], pair[1]);
                registryEditor.setStringValue("Software\\Wine\\Temporary System Parameters\\Control Panel\\Colors", pair[0], pair[1]);
            }

            // WindowMetrics (border widths, caption heights, scrollbars).
            applyWindowMetrics(registryEditor, sysMetrics);

            // Fonts.
            applyFonts(registryEditor, sysMetrics);

            // Flat menus / gradient captions.
            String flatMenus = sysMetrics.get("FlatMenus");
            boolean flat = flatMenus != null && (flatMenus.equalsIgnoreCase("true") || flatMenus.equalsIgnoreCase("1"));
            registryEditor.setDwordValue("Software\\Microsoft\\Windows\\CurrentVersion\\ThemeManager", "FlatMenu", flat ? 1 : 0);
            if (flat) registryEditor.setHexValue("Control Panel\\Desktop", "UserPreferencesMask", "3000028012000000");
            if (sysMetrics.containsKey("GradientActiveCaption")) {
                registryEditor.setDwordValue("Software\\Microsoft\\Windows\\CurrentVersion\\ThemeManager", "GradientCaption", 1);
            }
        }
    }

    private static String readMsstylesText(File msstylesFile) {
        try (FileInputStream in = new FileInputStream(msstylesFile)) {
            byte[] data = new byte[(int) msstylesFile.length()];
            int read = 0;
            while (read < data.length) {
                int n = in.read(data, read, data.length - read);
                if (n < 0) break;
                read += n;
            }
            return new String(data, 0, read, StandardCharsets.UTF_16LE);
        }
        catch (Exception e) {
            return "";
        }
    }

    private static java.util.Map<String, String> parseSysMetrics(String text) {
        java.util.Map<String, String> result = new java.util.LinkedHashMap<>();
        if (text == null) return result;
        int idx = text.indexOf("[SysMetrics]");
        if (idx < 0) return result;
        // Find end of section (next '[' at line start).
        String sub = text.substring(idx);
        int end = sub.length();
        for (int i = "[SysMetrics]".length(); i < sub.length(); i++) {
            if (sub.charAt(i) == '[' && (i == 0 || sub.charAt(i - 1) == '\n')) {
                end = i;
                break;
            }
        }
        String section = sub.substring(0, end);
        for (String line : section.split("\n")) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith(";") || line.startsWith("[")) continue;
            int eq = line.indexOf('=');
            if (eq < 0) continue;
            String key = line.substring(0, eq).trim();
            String val = line.substring(eq + 1).trim();
            if (!key.isEmpty()) result.put(key, val);
        }
        return result;
    }

    private static String[][] buildColorPairs(java.util.Map<String, String> m) {
        // msstyles name -> Control Panel\Colors name
        String[][] mapping = new String[][] {
            {"Scrollbar", "Scrollbar"},
            {"Background", "Background"},
            {"ActiveCaption", "ActiveTitle"},
            {"InactiveCaption", "InactiveTitle"},
            {"Menu", "Menu"},
            {"Window", "Window"},
            {"WindowFrame", "WindowFrame"},
            {"MenuText", "MenuText"},
            {"WindowText", "WindowText"},
            {"CaptionText", "TitleText"},
            {"ActiveBorder", "ActiveBorder"},
            {"InactiveBorder", "InactiveBorder"},
            {"AppWorkspace", "AppWorkSpace"},
            {"AppWorkSpace", "AppWorkSpace"},
            {"Highlight", "Hilight"},
            {"Hilight", "Hilight"},
            {"HighlightText", "HilightText"},
            {"HilightText", "HilightText"},
            {"ButtonFace", "ButtonFace"},
            {"Btnface", "ButtonFace"},
            {"ButtonShadow", "ButtonShadow"},
            {"BtnShadow", "ButtonShadow"},
            {"GrayText", "GrayText"},
            {"ButtonText", "ButtonText"},
            {"BtnText", "ButtonText"},
            {"InactiveCaptionText", "InactiveTitleText"},
            {"ButtonHighlight", "ButtonHilight"},
            {"BtnHighlight", "ButtonHilight"},
            {"ButtonDkShadow", "ButtonDkShadow"},
            {"DkShadow3d", "ButtonDkShadow"},
            {"ButtonLight", "ButtonLight"},
            {"Light3d", "ButtonLight"},
            {"InfoText", "InfoText"},
            {"InfoWindow", "InfoWindow"},
            {"ButtonAlternateFace", "ButtonAlternateFace"},
            {"HotTrackingColor", "HotTrackingColor"},
            {"HotTracking", "HotTrackingColor"},
            {"GradientActiveCaption", "GradientActiveTitle"},
            {"GradientInactiveCaption", "GradientInactiveTitle"},
            {"MenuHilight", "MenuHilight"},
            {"MenuHilight", "MenuHilight"},
            {"MenuBar", "MenuBar"},
        };
        java.util.List<String[]> pairs = new java.util.ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String[] map : mapping) {
            String msVal = m.get(map[0]);
            if (msVal == null) continue;
            // msstyles color value is "r g b"
            if (!msVal.matches("\\d+\\s+\\d+\\s+\\d+")) continue;
            String cpName = map[1];
            if (seen.contains(cpName)) continue;
            seen.add(cpName);
            pairs.add(new String[] {cpName, msVal});
        }
        return pairs.toArray(new String[0][]);
    }

    private static void applyWindowMetrics(WineRegistryEditor re, java.util.Map<String, String> m) {
        // BorderWidth (string)
        re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "BorderWidth", "1");
        re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "PaddedBorderWidth", "0");
        // CaptionHeight
        String cbh = m.get("CaptionBarHeight");
        if (cbh != null) {
            try { re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "CaptionHeight", "-" + (Integer.parseInt(cbh.trim()) * 15)); }
            catch (NumberFormatException e) {}
        }
        String cbw = m.get("CaptionBarWidth");
        if (cbw != null) {
            try { re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "CaptionWidth", "-" + (Integer.parseInt(cbw.trim()) * 15)); }
            catch (NumberFormatException e) {}
        }
        else re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "CaptionWidth", "-300");
        String scbh = m.get("SMCaptionBarHeight");
        if (scbh != null) {
            try { re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "SmCaptionHeight", "-" + (Integer.parseInt(scbh.trim()) * 15)); }
            catch (NumberFormatException e) {}
        }
        String scbw = m.get("SMCaptionBarWidth");
        if (scbw != null) {
            try { re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "SmCaptionWidth", "-" + (Integer.parseInt(scbw.trim()) * 15)); }
            catch (NumberFormatException e) {}
        }
        String sbw = m.get("ScrollbarWidth");
        if (sbw != null) {
            try { re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "ScrollWidth", "-" + (Integer.parseInt(sbw.trim()) * 15)); }
            catch (NumberFormatException e) {}
        }
        String sbh = m.get("ScrollbarHeight");
        if (sbh != null) {
            try { re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "ScrollHeight", "-" + (Integer.parseInt(sbh.trim()) * 15)); }
            catch (NumberFormatException e) {}
        }
        re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "MenuHeight", "-270");
        re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "MenuWidth", "-270");
        re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "IconSpacing", "-1125");
        re.setStringValue("Control Panel\\Desktop\\WindowMetrics", "IconVerticalSpacing", "-1125");
    }

    private static void applyFonts(WineRegistryEditor re, java.util.Map<String, String> m) {
        // CaptionFont
        String cf = m.get("CaptionFont");
        if (cf != null) re.setHexValue("Control Panel\\Desktop\\WindowMetrics", "CaptionFont", buildLogFontHex(cf));
        String scf = m.get("SmallCaptionFont");
        if (scf != null) re.setHexValue("Control Panel\\Desktop\\WindowMetrics", "SmCaptionFont", buildLogFontHex(scf));
        String mf = m.get("MenuFont");
        if (mf != null) re.setHexValue("Control Panel\\Desktop\\WindowMetrics", "MenuFont", buildLogFontHex(mf));
        String sf = m.get("StatusFont");
        if (sf != null) re.setHexValue("Control Panel\\Desktop\\WindowMetrics", "StatusFont", buildLogFontHex(sf));
        String msgf = m.get("MsgBoxFont");
        if (msgf != null) re.setHexValue("Control Panel\\Desktop\\WindowMetrics", "MessageFont", buildLogFontHex(msgf));
        // IconTitleFont: write to both WindowMetrics? Actually IconTitleFont is stored under WindowMetrics and ThemeManager.
        String itf = m.get("IconTitleFont");
        if (itf != null) {
            String hex = buildLogFontHex(itf);
            re.setHexValue("Control Panel\\Desktop\\WindowMetrics", "IconFont", hex);
            re.setHexValue("Software\\Microsoft\\Windows\\CurrentVersion\\ThemeManager", "IconTitleFont", hex);
        }
    }

    private static String buildLogFontHex(String spec) {
        String face = spec.trim();
        int size = 8;
        boolean bold = false, italic = false, underline = false, strike = false;
        String[] parts = spec.split(",");
        if (parts.length >= 1) face = parts[0].trim();
        if (parts.length >= 2) {
            try { size = Integer.parseInt(parts[1].trim()); } catch (NumberFormatException e) { size = 8; }
        }
        for (int i = 2; i < parts.length; i++) {
            String a = parts[i].trim().toLowerCase();
            if (a.equals("bold")) bold = true;
            else if (a.equals("italic")) italic = true;
            else if (a.equals("underline")) underline = true;
            else if (a.equals("strikeout") || a.equals("strike")) strike = true;
        }
        int px = (size * 96 + 36) / 72;
        int lfHeight = -px;
        java.nio.ByteBuffer buf = java.nio.ByteBuffer.allocate(92).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        buf.putInt(lfHeight);
        buf.putInt(0); // width
        buf.putInt(0); // escapement
        buf.putInt(0); // orientation
        buf.putInt(bold ? 700 : 400); // weight
        buf.put((byte) (italic ? 1 : 0));
        buf.put((byte) (underline ? 1 : 0));
        buf.put((byte) (strike ? 1 : 0));
        buf.put((byte) 1); // CharSet DEFAULT_CHARSET
        buf.put((byte) 0); // OutPrecision
        buf.put((byte) 0); // ClipPrecision
        buf.put((byte) 0); // Quality
        buf.put((byte) 0); // PitchAndFamily
        char[] nameChars = face.toCharArray();
        for (int i = 0; i < 32; i++) {
            char c = (i < nameChars.length) ? nameChars[i] : 0;
            buf.putChar(c);
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : buf.array()) hex.append(String.format(java.util.Locale.ENGLISH, "%02x", b & 0xff));
        return hex.toString();
    }

    /**
     * Detects the color variant name stored inside an .msstyles file.
     * Windows XP visual styles can ship several color variants (for example
     * "NormalColor", "Homestead", "Metallic" for Luna). The registry ColorName
     * value must match the name of one of the [ColorScheme.<name>] sections in
     * the msstyles text resources. We extract the first such section name and
     * fall back to "NormalColor" when none is found.
     */
    public static String detectVisualStyleColorName(File msstylesFile) {
        if (msstylesFile == null || !msstylesFile.isFile()) return "NormalColor";
        try (FileInputStream in = new FileInputStream(msstylesFile)) {
            byte[] data = new byte[(int) msstylesFile.length()];
            int read = 0;
            while (read < data.length) {
                int n = in.read(data, read, data.length - read);
                if (n < 0) break;
                read += n;
            }
            String text = new String(data, 0, read, StandardCharsets.UTF_16LE);
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\[ColorScheme\\.([^\\]]+)\\]").matcher(text);
            if (m.find()) {
                String name = m.group(1).trim();
                if (!name.isEmpty()) return name;
            }
            return "NormalColor";
        }
        catch (Exception e) {
            return "NormalColor";
        }
    }

    private static int indexOf(byte[] haystack, int length, byte[] needle) {
        if (needle.length == 0 || length < needle.length) return -1;
        outer:
        for (int i = 0; i <= length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) continue outer;
            }
            return i;
        }
        return -1;
    }

    /**
     * Returns the default location where a user-supplied xp.msstyles file is picked up from.
     */
    public static File getDefaultVisualStyleFile(Context context) {
        File rootDir = RootFS.find(context).getRootDir();
        return new File(rootDir, RootFS.WINEPREFIX + "/drive_c/windows/resources/themes/" + DEFAULT_VISUAL_STYLE_NAME);
    }

    private static void createWallpaperBMPFile(Context context, String wallpaperId, ScreenInfo screenInfo) {
        final int outputHeight = 480;
        int outputWidth = (int)Math.ceil(((float)outputHeight / screenInfo.height) * screenInfo.width);

        Bitmap outputBitmap = Bitmap.createBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Canvas canvas = new Canvas(outputBitmap);

        File userWallpaperFile = getUserWallpaperFile(context);
        if (wallpaperId.equals("user-wallpaper") && userWallpaperFile.isFile()) {
            Bitmap image = BitmapFactory.decodeFile(userWallpaperFile.getPath());
            Rect srcRect = new Rect(0, 0, image.getWidth(), image.getHeight());
            Rect dstRect = new Rect(0, 0, outputWidth, outputHeight);
            canvas.drawBitmap(image, srcRect, dstRect, paint);
        }
        else if (wallpaperId.startsWith("wallpaper-")) {
            String wallpaperDir = "wallpapers/"+wallpaperId;
            JSONObject config;
            try {
                config = new JSONObject(FileUtils.readString(context, wallpaperDir+"/config.json"));
            }
            catch (JSONException e) {
                return;
            }

            int primaryColor = Color.parseColor(config.optString("primaryColor", "#ffffff"));
            int secondaryColor = Color.parseColor(config.optString("secondaryColor", "#ffffff"));
            String orientation = config.optString("orientation", "none");
            float scale = (float)config.optDouble("scale", 1.0);
            Bitmap wallpaperBitmap = ImageUtils.getBitmapFromAsset(context, wallpaperDir+"/image.png");
            paint.setStyle(Paint.Style.FILL);

            if (orientation.equals("horizontal")) {
                paint.setColor(primaryColor);
                canvas.drawRect(0, 0, outputWidth * 0.5f, outputHeight, paint);
                paint.setColor(secondaryColor);
                canvas.drawRect(outputWidth * 0.5f, 0, outputWidth, outputHeight, paint);
            }
            else if (orientation.equals("vertical")) {
                paint.setColor(primaryColor);
                canvas.drawRect(0, 0, outputWidth, outputHeight * 0.5f, paint);
                paint.setColor(secondaryColor);
                canvas.drawRect(0, outputHeight * 0.5f, outputWidth, outputHeight, paint);
            }

            float targetSize = outputHeight * scale;
            float centerX = (outputWidth - targetSize) * 0.5f;
            float centerY = (outputHeight - targetSize) * 0.5f;
            Rect srcRect = new Rect(0, 0, wallpaperBitmap.getWidth(), wallpaperBitmap.getHeight());
            RectF dstRect = new RectF(centerX, centerY, centerX + targetSize, centerY + targetSize);
            canvas.drawBitmap(wallpaperBitmap, srcRect, dstRect, paint);
        }

        RootFS rootFS = RootFS.find(context);
        MSBitmap.create(outputBitmap, new File(rootFS.getRootDir(), RootFS.USER_CACHE_PATH +"/wallpaper.bmp"));
    }

    public static File getUserWallpaperFile(Context context) {
        return new File(RootFS.find(context).getRootDir(), RootFS.USER_CONFIG_PATH +"/user-wallpaper.png");
    }
}
