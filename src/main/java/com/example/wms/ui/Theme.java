package com.example.wms.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 全局配色与字体。
 */
public final class Theme {

    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_DARK = new Color(29, 78, 216);
    public static final Color PRIMARY_LIGHT = new Color(219, 234, 254);
    public static final Color NAVY = new Color(11, 31, 51);
    public static final Color NAVY_SOFT = new Color(18, 47, 74);
    public static final Color NAV_TEXT = new Color(185, 202, 221);

    public static final Color BG = new Color(243, 246, 251);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color TABLE_HEADER = new Color(248, 250, 252);
    public static final Color ROW_ALT = new Color(248, 250, 252);
    public static final Color SELECTED = new Color(224, 236, 255);

    public static final Color TEXT = new Color(30, 41, 59);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color MUTED_LIGHT = new Color(148, 163, 184);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_TEXT = new Color(185, 28, 28);
    public static final Color SUCCESS = new Color(22, 163, 74);

    public static final String FONT_FAMILY = detectFontFamily();

    private Theme() {
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    private static String detectFontFamily() {
        String[] preferred = {"Microsoft YaHei UI", "Microsoft YaHei", "PingFang SC", "Noto Sans CJK SC", "SimHei"};
        try {
            Set<String> installed = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String family : preferred) {
                if (installed.contains(family)) {
                    return family;
                }
            }
        } catch (Exception ignored) {
            // 字体探测失败时使用 JDK 逻辑字体
        }
        return Font.SANS_SERIF;
    }
}
