package com.anarchyesp.modules;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.config.Lang;
import com.anarchyesp.freecam.FreeCamController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class UtilityController {

    private static int totemCooldown = 0;
    private static boolean eatingNow = false;
    private static int savedHotbarSlot = -1;
    private static final Set<UUID> SEEN_PLAYERS = new HashSet<>();

    private UtilityController() {}

    public static void clearSessionState(Minecraft mc) {
        SEEN_PLAYERS.clear();
        stopEating(mc);
        totemCooldown = 0;
    }

    public static void onClientTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) {
            return;
        }

        handleAutoSprint(mc, player);
        handleAutoTotem(mc, player);
        handleAutoEat(mc, player);
        handlePlayerAlert(player, level);
    }

    private static void handleAutoSprint(Minecraft mc, LocalPlayer player) {
        if (!EspConfig.autoSprintEnabled || FreeCamController.isEnabled() || mc.screen != null) {
            return;
        }
        boolean movingForward = mc.options.keyUp.isDown() || EspConfig.autoWalkEnabled;
        if (movingForward
                && !player.isShiftKeyDown()
                && !player.horizontalCollision
                && !player.isUsingItem()
                && player.getFoodData().getFoodLevel() > 6) {
            player.setSprinting(true);
        }
    }

    private static void handleAutoTotem(Minecraft mc, LocalPlayer player) {
        if (!EspConfig.autoTotemEnabled || mc.gameMode == null) {
            return;
        }
        if (totemCooldown > 0) {
            totemCooldown--;
            return;
        }
        if (mc.screen != null || player.containerMenu != player.inventoryMenu) {
            return;
        }
        if (player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        InventoryMenu menu = player.inventoryMenu;
        int foundSlot = -1;
        // Ưu tiên tìm trong túi chính (9..35) rồi mới tới thanh hotbar (36..44)
        for (int slot = 9; slot <= 44; slot++) {
            if (menu.getSlot(slot).getItem().is(Items.TOTEM_OF_UNDYING)) {
                foundSlot = slot;
                break;
            }
        }
        if (foundSlot != -1) {
            // Button 40 với ClickType.SWAP hoán đổi trực tiếp với ô tay phụ (offhand)
            mc.gameMode.handleInventoryMouseClick(menu.containerId, foundSlot, 40, ClickType.SWAP, player);
            totemCooldown = 3;
        }
    }

    private static void handleAutoEat(Minecraft mc, LocalPlayer player) {
        if (!EspConfig.autoEatEnabled || FreeCamController.isEnabled() || mc.screen != null) {
            if (eatingNow) {
                stopEating(mc);
            }
            return;
        }

        int hunger = player.getFoodData().getFoodLevel();
        if (!eatingNow) {
            if (hunger <= EspConfig.autoEatHunger && !player.isCreative()) {
                int foodSlot = findBestHotbarFood(player);
                if (foodSlot != -1) {
                    savedHotbarSlot = player.getInventory().getSelectedSlot();
                    player.getInventory().setSelectedSlot(foodSlot);
                    mc.options.keyUse.setDown(true);
                    eatingNow = true;
                }
            }
        } else {
            ItemStack held = player.getMainHandItem();
            if (hunger >= 20 || !isSafeFood(held)) {
                stopEating(mc);
            } else {
                mc.options.keyUse.setDown(true);
            }
        }
    }

    private static void stopEating(Minecraft mc) {
        if (!eatingNow) {
            return;
        }
        eatingNow = false;
        if (mc != null && mc.options != null) {
            mc.options.keyUse.setDown(false);
        }
        if (mc != null && mc.player != null && savedHotbarSlot >= 0 && savedHotbarSlot < 9) {
            mc.player.getInventory().setSelectedSlot(savedHotbarSlot);
        }
        savedHotbarSlot = -1;
    }

    private static int findBestHotbarFood(LocalPlayer player) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (isSafeFood(stack)) {
                return slot;
            }
        }
        return -1;
    }

    private static boolean isSafeFood(ItemStack stack) {
        if (stack.isEmpty() || !stack.has(DataComponents.FOOD)) {
            return false;
        }
        Item item = stack.getItem();
        return item != Items.ROTTEN_FLESH
                && item != Items.SPIDER_EYE
                && item != Items.PUFFERFISH
                && item != Items.POISONOUS_POTATO
                && item != Items.CHORUS_FRUIT
                && item != Items.SUSPICIOUS_STEW;
    }

    private static void handlePlayerAlert(LocalPlayer self, ClientLevel level) {
        if (!EspConfig.playerAlertEnabled) {
            SEEN_PLAYERS.clear();
            return;
        }

        Set<UUID> currentIds = new HashSet<>();
        for (AbstractClientPlayer other : level.players()) {
            if (other == self || other.isRemoved()) {
                continue;
            }
            UUID id = other.getUUID();
            currentIds.add(id);
            if (!SEEN_PLAYERS.contains(id)) {
                int dist = (int) Math.round(self.distanceTo(other));
                int x = (int) Math.floor(other.getX());
                int y = (int) Math.floor(other.getY());
                int z = (int) Math.floor(other.getZ());
                String msg = String.format("§c[AnarchyESP] §f%s: §e%s §7(%dm @ %d, %d, %d)",
                        Lang.t("msg.alert_player"), other.getName().getString(), dist, x, y, z);
                self.displayClientMessage(Component.literal(msg), false);
                self.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7f, 1.3f);
            }
        }
        SEEN_PLAYERS.clear();
        SEEN_PLAYERS.addAll(currentIds);
    }
}
