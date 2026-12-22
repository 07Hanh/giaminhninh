package com.anarchyesp.config;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

public final class KeybindManager {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("anarchyesp", "main")
    );

    private static final Map<String, KeyMapping> MAPPINGS = new LinkedHashMap<>();
    private static final Map<String, Integer> DEFAULTS = new LinkedHashMap<>();

    private KeybindManager() {}

    public static void registerAll() {
        register("menu", "key.anarchyesp.menu", InputConstants.KEY_RSHIFT);
        register("storage", "key.anarchyesp.storage", InputConstants.KEY_H);
        register("player", "key.anarchyesp.player", InputConstants.KEY_J);
        register("entity", "key.anarchyesp.entity", InputConstants.UNKNOWN.getValue());
        register("ore", "key.anarchyesp.ore", InputConstants.KEY_K);
        register("tracers", "key.anarchyesp.tracers", InputConstants.KEY_T);
        register("fullbright", "key.anarchyesp.fullbright", InputConstants.KEY_B);
        register("freecam", "key.anarchyesp.freecam", InputConstants.KEY_U);
        register("autosprint", "key.anarchyesp.autosprint", InputConstants.KEY_V);
        register("autowalk", "key.anarchyesp.autowalk", InputConstants.KEY_G);
        register("zoom", "key.anarchyesp.zoom", InputConstants.KEY_C);
        register("autototem", "key.anarchyesp.autototem", InputConstants.KEY_N);
        register("autoeat", "key.anarchyesp.autoeat", InputConstants.UNKNOWN.getValue());

        applySavedKeybinds();
    }

    private static void register(String id, String translationKey, int defaultKey) {
        DEFAULTS.put(id, defaultKey);
        KeyMapping mapping = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                translationKey,
                InputConstants.Type.KEYSYM,
                defaultKey,
                CATEGORY
        ));
        MAPPINGS.put(id, mapping);
    }

    public static void applySavedKeybinds() {
        boolean changed = false;
        for (Map.Entry<String, Integer> entry : EspConfig.keybinds.entrySet()) {
            KeyMapping mapping = MAPPINGS.get(entry.getKey());
            if (mapping != null && entry.getValue() != null) {
                int code = entry.getValue();
                InputConstants.Key key = code < 0
                        ? InputConstants.UNKNOWN
                        : InputConstants.Type.KEYSYM.getOrCreate(code);
                mapping.setKey(key);
                changed = true;
            }
        }
        if (changed) {
            KeyMapping.resetMapping();
        }
    }

    public static KeyMapping get(String id) {
        return MAPPINGS.get(id);
    }

    public static Map<String, KeyMapping> all() {
        return MAPPINGS;
    }

    public static void setKey(String id, int keyCode) {
        KeyMapping mapping = MAPPINGS.get(id);
        if (mapping == null) {
            return;
        }
        InputConstants.Key key = keyCode < 0
                ? InputConstants.UNKNOWN
                : InputConstants.Type.KEYSYM.getOrCreate(keyCode);
        mapping.setKey(key);
        KeyMapping.resetMapping();
        EspConfig.keybinds.put(id, keyCode < 0 ? -1 : keyCode);
        EspConfig.save();
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null) {
            mc.options.save();
        }
    }

    public static void resetAllDefaults() {
        EspConfig.keybinds.clear();
        for (Map.Entry<String, Integer> def : DEFAULTS.entrySet()) {
            KeyMapping mapping = MAPPINGS.get(def.getKey());
            if (mapping != null) {
                int code = def.getValue();
                InputConstants.Key key = code < 0
                        ? InputConstants.UNKNOWN
                        : InputConstants.Type.KEYSYM.getOrCreate(code);
                mapping.setKey(key);
            }
        }
        KeyMapping.resetMapping();
        EspConfig.save();
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null) {
            mc.options.save();
        }
    }

    public static String getKeyDisplay(String id) {
        KeyMapping mapping = MAPPINGS.get(id);
        if (mapping == null || mapping.isUnbound()) {
            return Lang.t("ui.none");
        }
        String raw = mapping.getTranslatedKeyMessage().getString();
        if (raw.length() > 10) {
            return raw.substring(0, 10);
        }
        return raw.toUpperCase();
    }

    public static boolean matchesKey(String id, int keyCode) {
        if (keyCode < 0) {
            return false;
        }
        Integer saved = EspConfig.keybinds.get(id);
        if (saved != null) {
            return saved == keyCode;
        }
        Integer def = DEFAULTS.get(id);
        return def != null && def == keyCode;
    }
}
