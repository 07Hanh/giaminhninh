package com.anarchyesp.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class EspConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("anarchyesp.json");

    // --- ESP & Render ---
    public static boolean storageEspEnabled = true;
    public static boolean showChests = true;
    public static boolean showShulkers = true;
    public static boolean showEnderChests = true;
    public static boolean showBarrels = true;
    public static int storageChunkRadius = 8;

    public static boolean playerEspEnabled = true;

    public static boolean entityEspEnabled = false;
    public static boolean showEndCrystals = true;
    public static boolean showDroppedItems = true;
    public static boolean showHostileMobs = false;

    public static boolean oreEspEnabled = false;
    public static boolean oreDiamond = true;
    public static boolean oreDebris = true;
    public static boolean oreEmerald = true;
    public static boolean oreGold = true;
    public static int oreChunkRadius = 3;

    public static boolean tracersEnabled = false;
    public static boolean tracerPlayers = true;
    public static boolean tracerShulkers = true;
    public static boolean tracerCrystals = false;

    public static boolean fullBrightEnabled = false;

    // --- Movement & Camera ---
    public static boolean freeCamEnabled = false;
    public static double freeCamSpeed = 1.0;
    public static boolean autoSprintEnabled = false;
    public static boolean autoWalkEnabled = false;
    public static boolean zoomEnabled = false;
    public static int zoomFov = 25;

    // --- Combat & 2b2t Utility ---
    public static boolean autoTotemEnabled = false;
    public static boolean autoEatEnabled = false;
    public static int autoEatHunger = 14;
    public static boolean playerAlertEnabled = true;
    public static boolean noOverlayEnabled = true;

    // --- Menu & HUD Customization ---
    public static String languageMode = "AUTO"; // AUTO, VI, EN
    public static int menuTheme = 0;            // 0..5
    public static int menuOpacity = 84;         // 40..95 (%)
    public static boolean hudEnabled = true;
    public static boolean hudShowArrayList = true;
    public static boolean hudShowCoords = true;
    public static int hudPosition = 0;          // 0=TL, 1=TR, 2=BL, 3=BR

    // --- Custom Keybinds (module id -> GLFW key code, -1 = unbound) ---
    public static Map<String, Integer> keybinds = new HashMap<>();

    // --- ESP RGBA Colors ---
    public static final float[] COLOR_CHEST         = {1.00f, 0.80f, 0.15f, 0.34f};
    public static final float[] COLOR_TRAPPED_CHEST = {1.00f, 0.32f, 0.10f, 0.38f};
    public static final float[] COLOR_ENDER_CHEST   = {0.68f, 0.22f, 1.00f, 0.38f};
    public static final float[] COLOR_SHULKER       = {1.00f, 0.25f, 0.78f, 0.44f};
    public static final float[] COLOR_BARREL        = {0.78f, 0.52f, 0.25f, 0.30f};

    public static final float[] COLOR_PLAYER        = {1.00f, 0.14f, 0.14f, 0.38f};
    public static final float[] COLOR_SELF_FREECAM  = {0.18f, 1.00f, 0.90f, 0.36f};

    public static final float[] COLOR_CRYSTAL       = {0.95f, 0.15f, 1.00f, 0.46f};
    public static final float[] COLOR_ITEM          = {0.30f, 1.00f, 0.45f, 0.36f};
    public static final float[] COLOR_MOB           = {1.00f, 0.55f, 0.12f, 0.32f};

    public static final float[] COLOR_DIAMOND       = {0.15f, 0.92f, 1.00f, 0.36f};
    public static final float[] COLOR_DEBRIS        = {0.92f, 0.12f, 0.28f, 0.48f};
    public static final float[] COLOR_EMERALD       = {0.15f, 0.96f, 0.38f, 0.36f};
    public static final float[] COLOR_GOLD          = {1.00f, 0.86f, 0.12f, 0.32f};

    private EspConfig() {}

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            return;
        }
        try {
            String raw = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
            ConfigData data = GSON.fromJson(raw, ConfigData.class);
            if (data != null) {
                data.applyToStatic();
            }
        } catch (Exception ignored) {
            // Keep defaults if config is unreadable
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            ConfigData data = ConfigData.fromStatic();
            Files.writeString(CONFIG_PATH, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public static void resetMenuDefaults() {
        languageMode = "AUTO";
        menuTheme = 0;
        menuOpacity = 84;
        hudEnabled = true;
        hudShowArrayList = true;
        hudShowCoords = true;
        hudPosition = 0;
        save();
    }

    private static final class ConfigData {
        boolean storageEspEnabled = true;
        boolean showChests = true;
        boolean showShulkers = true;
        boolean showEnderChests = true;
        boolean showBarrels = true;
        int storageChunkRadius = 8;

        boolean playerEspEnabled = true;

        boolean entityEspEnabled = false;
        boolean showEndCrystals = true;
        boolean showDroppedItems = true;
        boolean showHostileMobs = false;

        boolean oreEspEnabled = false;
        boolean oreDiamond = true;
        boolean oreDebris = true;
        boolean oreEmerald = true;
        boolean oreGold = true;
        int oreChunkRadius = 3;

        boolean tracersEnabled = false;
        boolean tracerPlayers = true;
        boolean tracerShulkers = true;
        boolean tracerCrystals = false;

        boolean fullBrightEnabled = false;

        double freeCamSpeed = 1.0;
        boolean autoSprintEnabled = false;
        boolean autoWalkEnabled = false;
        int zoomFov = 25;

        boolean autoTotemEnabled = false;
        boolean autoEatEnabled = false;
        int autoEatHunger = 14;
        boolean playerAlertEnabled = true;
        boolean noOverlayEnabled = true;

        String languageMode = "AUTO";
        int menuTheme = 0;
        int menuOpacity = 84;
        boolean hudEnabled = true;
        boolean hudShowArrayList = true;
        boolean hudShowCoords = true;
        int hudPosition = 0;

        Map<String, Integer> keybinds = new HashMap<>();

        static ConfigData fromStatic() {
            ConfigData d = new ConfigData();
            d.storageEspEnabled = EspConfig.storageEspEnabled;
            d.showChests = EspConfig.showChests;
            d.showShulkers = EspConfig.showShulkers;
            d.showEnderChests = EspConfig.showEnderChests;
            d.showBarrels = EspConfig.showBarrels;
            d.storageChunkRadius = EspConfig.storageChunkRadius;
            d.playerEspEnabled = EspConfig.playerEspEnabled;
            d.entityEspEnabled = EspConfig.entityEspEnabled;
            d.showEndCrystals = EspConfig.showEndCrystals;
            d.showDroppedItems = EspConfig.showDroppedItems;
            d.showHostileMobs = EspConfig.showHostileMobs;
            d.oreEspEnabled = EspConfig.oreEspEnabled;
            d.oreDiamond = EspConfig.oreDiamond;
            d.oreDebris = EspConfig.oreDebris;
            d.oreEmerald = EspConfig.oreEmerald;
            d.oreGold = EspConfig.oreGold;
            d.oreChunkRadius = EspConfig.oreChunkRadius;
            d.tracersEnabled = EspConfig.tracersEnabled;
            d.tracerPlayers = EspConfig.tracerPlayers;
            d.tracerShulkers = EspConfig.tracerShulkers;
            d.tracerCrystals = EspConfig.tracerCrystals;
            d.fullBrightEnabled = EspConfig.fullBrightEnabled;
            d.freeCamSpeed = EspConfig.freeCamSpeed;
            d.autoSprintEnabled = EspConfig.autoSprintEnabled;
            d.autoWalkEnabled = EspConfig.autoWalkEnabled;
            d.zoomFov = EspConfig.zoomFov;
            d.autoTotemEnabled = EspConfig.autoTotemEnabled;
            d.autoEatEnabled = EspConfig.autoEatEnabled;
            d.autoEatHunger = EspConfig.autoEatHunger;
            d.playerAlertEnabled = EspConfig.playerAlertEnabled;
            d.noOverlayEnabled = EspConfig.noOverlayEnabled;
            d.languageMode = EspConfig.languageMode;
            d.menuTheme = EspConfig.menuTheme;
            d.menuOpacity = EspConfig.menuOpacity;
            d.hudEnabled = EspConfig.hudEnabled;
            d.hudShowArrayList = EspConfig.hudShowArrayList;
            d.hudShowCoords = EspConfig.hudShowCoords;
            d.hudPosition = EspConfig.hudPosition;
            d.keybinds = new HashMap<>(EspConfig.keybinds);
            return d;
        }

        void applyToStatic() {
            EspConfig.storageEspEnabled = this.storageEspEnabled;
            EspConfig.showChests = this.showChests;
            EspConfig.showShulkers = this.showShulkers;
            EspConfig.showEnderChests = this.showEnderChests;
            EspConfig.showBarrels = this.showBarrels;
            EspConfig.storageChunkRadius = Math.max(2, Math.min(12, this.storageChunkRadius));
            EspConfig.playerEspEnabled = this.playerEspEnabled;
            EspConfig.entityEspEnabled = this.entityEspEnabled;
            EspConfig.showEndCrystals = this.showEndCrystals;
            EspConfig.showDroppedItems = this.showDroppedItems;
            EspConfig.showHostileMobs = this.showHostileMobs;
            EspConfig.oreEspEnabled = this.oreEspEnabled;
            EspConfig.oreDiamond = this.oreDiamond;
            EspConfig.oreDebris = this.oreDebris;
            EspConfig.oreEmerald = this.oreEmerald;
            EspConfig.oreGold = this.oreGold;
            EspConfig.oreChunkRadius = Math.max(1, Math.min(6, this.oreChunkRadius));
            EspConfig.tracersEnabled = this.tracersEnabled;
            EspConfig.tracerPlayers = this.tracerPlayers;
            EspConfig.tracerShulkers = this.tracerShulkers;
            EspConfig.tracerCrystals = this.tracerCrystals;
            EspConfig.fullBrightEnabled = this.fullBrightEnabled;
            EspConfig.freeCamSpeed = Math.max(0.1, Math.min(5.0, this.freeCamSpeed));
            EspConfig.autoSprintEnabled = this.autoSprintEnabled;
            EspConfig.autoWalkEnabled = this.autoWalkEnabled;
            EspConfig.zoomFov = Math.max(10, Math.min(50, this.zoomFov));
            EspConfig.autoTotemEnabled = this.autoTotemEnabled;
            EspConfig.autoEatEnabled = this.autoEatEnabled;
            EspConfig.autoEatHunger = Math.max(6, Math.min(19, this.autoEatHunger));
            EspConfig.playerAlertEnabled = this.playerAlertEnabled;
            EspConfig.noOverlayEnabled = this.noOverlayEnabled;
            EspConfig.languageMode = (this.languageMode == null) ? "AUTO" : this.languageMode;
            EspConfig.menuTheme = Math.max(0, Math.min(5, this.menuTheme));
            EspConfig.menuOpacity = Math.max(40, Math.min(95, this.menuOpacity));
            EspConfig.hudEnabled = this.hudEnabled;
            EspConfig.hudShowArrayList = this.hudShowArrayList;
            EspConfig.hudShowCoords = this.hudShowCoords;
            EspConfig.hudPosition = Math.max(0, Math.min(3, this.hudPosition));
            EspConfig.keybinds = (this.keybinds == null) ? new HashMap<>() : new HashMap<>(this.keybinds);
        }
    }
}
