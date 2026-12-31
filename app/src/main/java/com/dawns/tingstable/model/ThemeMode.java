package com.dawns.tingstable.model;

/** Persistent visual skins supported by the local app (2 minimalist baselines + 4 rich themes). */
public enum ThemeMode {
    LIGHT("light", "极简宣纸", "基础简约 · 浅色", false, true, "classic"),
    NIGHT("night", "极简墨玉", "基础简约 · 黑夜", true, true, "classic"),
    PLUM("plum", "春日青梅", "多彩 · 东方水彩", false, false, "watercolor"),
    PEACH("peach", "晚霞蜜桃", "多彩 · 奶油便当", false, false, "bento"),
    SEA("sea", "晴空海盐", "多彩 · 轻盈杂志", false, false, "magazine"),
    STAR("star", "暮色星厨", "多彩 · 暗夜暖灯", true, false, "starlight");

    private final String id;
    private final String displayName;
    private final String subtitle;
    private final boolean dark;
    private final boolean minimalist;
    private final String layoutStyle;

    ThemeMode(String id, String displayName, String subtitle,
              boolean dark, boolean minimalist, String layoutStyle) {
        this.id = id;
        this.displayName = displayName;
        this.subtitle = subtitle;
        this.dark = dark;
        this.minimalist = minimalist;
        this.layoutStyle = layoutStyle;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String subtitle() {
        return subtitle;
    }

    public boolean isDark() {
        return dark;
    }

    public boolean isMinimalist() {
        return minimalist;
    }

    public boolean supportsAmbientFx() {
        return !minimalist;
    }

    public String layoutStyle() {
        return layoutStyle;
    }

    public ThemeMode toggle() {
        return dark ? LIGHT : NIGHT;
    }

    public ThemeMode next() {
        ThemeMode[] all = values();
        return all[(ordinal() + 1) % all.length];
    }

    public static ThemeMode fromId(String value) {
        if ("dark".equalsIgnoreCase(value)) return NIGHT;
        for (ThemeMode mode : values()) {
            if (mode.id.equalsIgnoreCase(value)) return mode;
        }
        return LIGHT;
    }
}
