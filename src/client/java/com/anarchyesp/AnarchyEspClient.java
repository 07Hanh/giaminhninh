package com.anarchyesp;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.freecam.FreeCamController;
import com.anarchyesp.render.EspRenderer;
import com.anarchyesp.scanner.OreScanner;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class AnarchyEspClient implements ClientModInitializer {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("anarchyesp", "main")
    );

    private static KeyMapping keyStorageEsp;
    private static KeyMapping keyPlayerEsp;
    private static KeyMapping keyOreEsp;
    private static KeyMapping keyFreeCam;

    @Override
    public void onInitializeClient() {
        keyStorageEsp = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.anarchyesp.storage",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_H,
                CATEGORY
        ));

        keyPlayerEsp = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.anarchyesp.player",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_J,
                CATEGORY
        ));

        keyOreEsp = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.anarchyesp.ore",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_K,
                CATEGORY
        ));

        keyFreeCam = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.anarchyesp.freecam",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_U,
                CATEGORY
        ));

        // Xử lý nhấn phím tắt + cập nhật FreeCam & OreScanner theo từng tick
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (keyStorageEsp.consumeClick()) {
                EspConfig.storageEspEnabled = !EspConfig.storageEspEnabled;
                notifyPlayer(mc, "Chest/Shulker ESP", EspConfig.storageEspEnabled);
            }
            while (keyPlayerEsp.consumeClick()) {
                EspConfig.playerEspEnabled = !EspConfig.playerEspEnabled;
                notifyPlayer(mc, "Player ESP", EspConfig.playerEspEnabled);
            }
            while (keyOreEsp.consumeClick()) {
                EspConfig.oreEspEnabled = !EspConfig.oreEspEnabled;
                if (!EspConfig.oreEspEnabled) {
                    OreScanner.clear();
                }
                notifyPlayer(mc, "Ore ESP", EspConfig.oreEspEnabled);
            }
            while (keyFreeCam.consumeClick()) {
                FreeCamController.toggle(mc);
                notifyPlayer(mc, "FreeCam", FreeCamController.isEnabled());
            }

            FreeCamController.onClientTick(mc);
            OreScanner.onClientTick(mc);
        });

        // Tắt FreeCam và xóa cache khi rời server để tránh giữ trạng thái cũ
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            FreeCamController.disable(client);
            OreScanner.clear();
        });

        // Đăng ký vẽ ESP vào pipeline render thế giới 1.21.11
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(EspRenderer::render);
    }

    private static void notifyPlayer(Minecraft mc, String feature, boolean state) {
        if (mc.player != null) {
            String status = state ? "§aBẬT" : "§cTẮT";
            mc.player.displayClientMessage(Component.literal("§7[AnarchyESP] §f" + feature + ": " + status), true);
        }
    }
}
