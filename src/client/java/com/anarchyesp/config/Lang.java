package com.anarchyesp.config;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Map;

public final class Lang {

    private static final Map<String, String> VI = new HashMap<>();
    private static final Map<String, String> EN = new HashMap<>();

    static {
        // Tabs
        put("tab.esp", "ESP / Hiển thị", "ESP / Render");
        put("tab.move", "Di chuyển", "Movement");
        put("tab.combat", "Chiến đấu & 2b2t", "Combat & 2b2t");
        put("tab.hotkeys", "Phím tắt", "Hotkeys");
        put("tab.custom", "Tùy chỉnh", "Customize");

        // Common UI
        put("ui.on", "BẬT", "ON");
        put("ui.off", "TẮT", "OFF");
        put("ui.press_key", "> Nhấn phím... <", "> Press key... <");
        put("ui.none", "TRỐNG", "NONE");
        put("ui.prev", "< Trước", "< Prev");
        put("ui.next", "Sau >", "Next >");
        put("ui.footer", "ESC để đóng | Bấm [PHÍM] để đổi phím tắt | Backspace/Del để xóa phím",
                "ESC to close | Click [KEY] to rebind | Backspace/Del to unbind");
        put("ui.reset_keys", "Đặt lại phím mặc định", "Reset Default Hotkeys");
        put("ui.reset_ui", "Đặt lại giao diện mặc định", "Reset Menu Defaults");
        put("ui.lang_label", "Ngôn ngữ", "Language");
        put("ui.lang_auto", "Tự động", "Auto");
        put("ui.lang_vi", "Tiếng Việt", "Tiếng Việt");
        put("ui.lang_en", "English", "English");
        put("ui.theme", "Chủ đề màu", "Menu Theme");
        put("ui.opacity", "Độ mờ nền", "Menu Opacity");
        put("ui.hud_toggle", "Hiển thị HUD", "HUD Overlay");
        put("ui.hud_list", "Danh sách module bật", "Active Modules List");
        put("ui.hud_coords", "Tọa độ & Quy đổi Nether", "Coords & Nether Converter");
        put("ui.hud_pos", "Vị trí HUD", "HUD Position");
        put("ui.pos_0", "Trên - Trái", "Top-Left");
        put("ui.pos_1", "Trên - Phải", "Top-Right");
        put("ui.pos_2", "Dưới - Trái", "Bottom-Left");
        put("ui.pos_3", "Dưới - Phải", "Bottom-Right");

        // Module Names
        put("mod.menu", "Mở Mod Menu", "Open Mod Menu");
        put("mod.storage", "Storage ESP", "Storage ESP");
        put("mod.player", "Player ESP", "Player ESP");
        put("mod.entity", "Entity ESP", "Entity ESP");
        put("mod.ore", "Ore ESP", "Ore ESP");
        put("mod.tracers", "Tracers 3D", "3D Tracers");
        put("mod.fullbright", "FullBright", "FullBright");
        put("mod.freecam", "FreeCam", "FreeCam");
        put("mod.autosprint", "AutoSprint", "AutoSprint");
        put("mod.autowalk", "AutoWalk", "AutoWalk");
        put("mod.zoom", "Zoom Camera", "Camera Zoom");
        put("mod.autototem", "AutoTotem", "AutoTotem");
        put("mod.autoeat", "AutoEat", "AutoEat");
        put("mod.alert", "Cảnh báo người chơi", "Player Radar Alert");
        put("mod.nooverlay", "Bỏ sương nước/lava", "No Fluid Overlay");

        // Sub-options & sliders
        put("opt.chests", "Rương", "Chests");
        put("opt.shulkers", "Shulker", "Shulkers");
        put("opt.echests", "EnderChest", "EnderChest");
        put("opt.barrels", "Barrel", "Barrels");
        put("opt.storage_radius", "Bán kính Storage", "Storage Radius");
        put("opt.crystals", "End Crystal", "End Crystals");
        put("opt.items", "Vật phẩm rơi", "Dropped Items");
        put("opt.mobs", "Quái thù địch", "Hostile Mobs");
        put("opt.diamond", "Kim cương", "Diamond");
        put("opt.debris", "Ancient Debris", "Ancient Debris");
        put("opt.emerald", "Ngọc lục bảo", "Emerald");
        put("opt.gold", "Vàng", "Gold");
        put("opt.ore_radius", "Bán kính Ore", "Ore Radius");
        put("opt.tracer_players", "Tia Player", "Player Lines");
        put("opt.tracer_shulkers", "Tia Shulker", "Shulker Lines");
        put("opt.tracer_crystals", "Tia Crystal", "Crystal Lines");
        put("opt.freecam_speed", "Tốc độ FreeCam", "FreeCam Speed");
        put("opt.zoom_fov", "Góc nhìn Zoom (FOV)", "Zoom FOV");
        put("opt.eat_hunger", "Ăn khi đói <=", "Eat at Hunger <=");
        put("opt.chunks", "chunk", "chunks");

        // Notifications & HUD
        put("msg.alert_player", "Phát hiện người chơi", "Player spotted");
        put("msg.freecam_speed", "Tốc độ FreeCam", "FreeCam Speed");
        put("hud.menu_hint", "Menu", "Menu");
    }

    private Lang() {}

    private static void put(String key, String vi, String en) {
        VI.put(key, vi);
        EN.put(key, en);
    }

    public static boolean isVietnamese() {
        if ("VI".equalsIgnoreCase(EspConfig.languageMode)) {
            return true;
        }
        if ("EN".equalsIgnoreCase(EspConfig.languageMode)) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null && mc.options.languageCode != null) {
            return mc.options.languageCode.toLowerCase().startsWith("vi");
        }
        return true;
    }

    public static String t(String key) {
        Map<String, String> map = isVietnamese() ? VI : EN;
        return map.getOrDefault(key, EN.getOrDefault(key, key));
    }

    public static Component comp(String key) {
        return Component.literal(t(key));
    }

    public static String cycleLanguageMode() {
        if ("AUTO".equalsIgnoreCase(EspConfig.languageMode)) {
            EspConfig.languageMode = "VI";
        } else if ("VI".equalsIgnoreCase(EspConfig.languageMode)) {
            EspConfig.languageMode = "EN";
        } else {
            EspConfig.languageMode = "AUTO";
        }
        EspConfig.save();
        return EspConfig.languageMode;
    }

    public static String currentLanguageLabel() {
        if ("VI".equalsIgnoreCase(EspConfig.languageMode)) {
            return t("ui.lang_vi");
        }
        if ("EN".equalsIgnoreCase(EspConfig.languageMode)) {
            return t("ui.lang_en");
        }
        return t("ui.lang_auto") + " (" + (isVietnamese() ? "VI" : "EN") + ")";
    }
}
