package com.anarchyesp;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.config.KeybindManager;
import com.anarchyesp.config.Lang;
import com.anarchyesp.freecam.FreeCamController;
import com.anarchyesp.gui.AnarchyMenuScreen;
import com.anarchyesp.modules.UtilityController;
import com.anarchyesp.render.EspRenderer;
import com.anarchyesp.scanner.OreScanner;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class AnarchyEspClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EspConfig.load();
        KeybindManager.registerAll();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (KeybindManager.get("menu").consumeClick()) {
                if (mc.screen instanceof AnarchyMenuScreen) {
                    mc.setScreen(null);
                } else if (mc.screen == null) {
                    mc.setScreen(new AnarchyMenuScreen());
                }
            }

            while (KeybindManager.get("storage").consumeClick()) {
                EspConfig.storageEspEnabled = !EspConfig.storageEspEnabled;
                EspConfig.save();
                notifyPlayer(mc, "mod.storage", EspConfig.storageEspEnabled);
            }
            while (KeybindManager.get("player").consumeClick()) {
                EspConfig.playerEspEnabled = !EspConfig.playerEspEnabled;
                EspConfig.save();
                notifyPlayer(mc, "mod.player", EspConfig.playerEspEnabled);
            }
            while (KeybindManager.get("entity").consumeClick()) {
                EspConfig.entityEspEnabled = !EspConfig.entityEspEnabled;
                EspConfig.save();
                notifyPlayer(mc, "mod.entity", EspConfig.entityEspEnabled);
            }
            while (KeybindManager.get("ore").consumeClick()) {
                EspConfig.oreEspEnabled = !EspConfig.oreEspEnabled;
                if (!EspConfig.oreEspEnabled) {
                    OreScanner.clear();
                }
                EspConfig.save();
                notifyPlayer(mc, "mod.ore", EspConfig.oreEspEnabled);
            }
            while (KeybindManager.get("tracers").consumeClick()) {
                EspConfig.tracersEnabled = !EspConfig.tracersEnabled;
                EspConfig.save();
                notifyPlayer(mc, "mod.tracers", EspConfig.tracersEnabled);
            }
            while (KeybindManager.get("fullbright").consumeClick()) {
                EspConfig.fullBrightEnabled = !EspConfig.fullBrightEnabled;
                EspConfig.save();
                notifyPlayer(mc, "mod.fullbright", EspConfig.fullBrightEnabled);
            }
            while (KeybindManager.get("freecam").consumeClick()) {
                FreeCamController.toggle(mc);
                notifyPlayer(mc, "mod.freecam", FreeCamController.isEnabled());
            }
            while (KeybindManager.get("autosprint").consumeClick()) {
                EspConfig.autoSprintEnabled = !EspConfig.autoSprintEnabled;
                EspConfig.save();
                notifyPlayer(mc, "mod.autosprint", EspConfig.autoSprintEnabled);
            }
            while (KeybindManager.get("autowalk").consumeClick()) {
                EspConfig.autoWalkEnabled = !EspConfig.autoWalkEnabled;
                EspConfig.save();
                notifyPlayer(mc, "mod.autowalk", EspConfig.autoWalkEnabled);
            }
            while (KeybindManager.get("zoom").consumeClick()) {
                EspConfig.zoomEnabled = !EspConfig.zoomEnabled;
                notifyPlayer(mc, "mod.zoom", EspConfig.zoomEnabled);
            }
            while (KeybindManager.get("autototem").consumeClick()) {
                EspConfig.autoTotemEnabled = !EspConfig.autoTotemEnabled;
                EspConfig.save();
                notifyPlayer(mc, "mod.autototem", EspConfig.autoTotemEnabled);
            }
            while (KeybindManager.get("autoeat").consumeClick()) {
                EspConfig.autoEatEnabled = !EspConfig.autoEatEnabled;
                EspConfig.save();
                notifyPlayer(mc, "mod.autoeat", EspConfig.autoEatEnabled);
            }

            FreeCamController.onClientTick(mc);
            OreScanner.onClientTick(mc);
            UtilityController.onClientTick(mc);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            FreeCamController.disable(client);
            EspConfig.zoomEnabled = false;
            OreScanner.clear();
            UtilityController.clearSessionState(client);
        });

        WorldRenderEvents.BEFORE_TRANSLUCENT.register(EspRenderer::render);
    }

    private static void notifyPlayer(Minecraft mc, String langKey, boolean state) {
        if (mc.player != null) {
            String status = state ? "§a" + Lang.t("ui.on") : "§c" + Lang.t("ui.off");
            mc.player.displayClientMessage(Component.literal("§7[AnarchyESP] §f" + Lang.t(langKey) + ": " + status), true);
        }
    }
}
