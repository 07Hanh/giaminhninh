package com.anarchyesp.config;

public enum MenuTheme {
    CYAN("Xanh Cyan", "Cyber Cyan", 0xFF00D8FF, 0xFF0A4D5C, 0xFF00A8CC),
    CRIMSON("Đỏ Anarchy", "Crimson Red", 0xFFFF3855, 0xFF5A1120, 0xFFD92642),
    AMETHYST("Tím Thạch Anh", "Amethyst", 0xFFB85CFF, 0xFF3E1860, 0xFF943CE0),
    EMERALD("Lục Bảo", "Emerald", 0xFF22E57A, 0xFF0D4E2B, 0xFF17B860),
    GOLD("Vàng Hoàng Kim", "Anarchy Gold", 0xFFFFC42E, 0xFF5A420C, 0xFFDCA218),
    STEALTH("Trắng Tối Giản", "Stealth White", 0xFFE6ECF2, 0xFF333A42, 0xFF9AA7B5);

    public final String viName;
    public final String enName;
    public final int accent;
    public final int accentDark;
    public final int border;

    MenuTheme(String viName, String enName, int accent, int accentDark, int border) {
        this.viName = viName;
        this.enName = enName;
        this.accent = accent;
        this.accentDark = accentDark;
        this.border = border;
    }

    public static MenuTheme current() {
        MenuTheme[] values = values();
        int idx = Math.floorMod(EspConfig.menuTheme, values.length);
        return values[idx];
    }

    public static void cycle() {
        EspConfig.menuTheme = (EspConfig.menuTheme + 1) % values().length;
        EspConfig.save();
    }

    public String displayName() {
        return Lang.isVietnamese() ? viName : enName;
    }

    public int panelBackground() {
        int alpha = Math.max(90, Math.min(245, Math.round(EspConfig.menuOpacity * 2.55f)));
        return (alpha << 24) | 0x0E1117;
    }

    public int headerBackground() {
        int alpha = Math.min(255, Math.round(EspConfig.menuOpacity * 2.55f) + 15);
        return (alpha << 24) | 0x161B24;
    }
}
