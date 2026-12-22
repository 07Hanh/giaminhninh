package com.anarchyesp.gui;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.config.KeybindManager;
import com.anarchyesp.config.Lang;
import com.anarchyesp.config.MenuTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class EspHudRenderer {

    private EspHudRenderer() {}

    public static void render(GuiGraphics graphics) {
        if (!EspConfig.hudEnabled) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.level == null) {
            return;
        }

        Font font = mc.font;
        MenuTheme theme = MenuTheme.current();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int screenH = mc.getWindow().getGuiScaledHeight();

        boolean rightAlign = (EspConfig.hudPosition == 1 || EspConfig.hudPosition == 3);
        boolean bottomAlign = (EspConfig.hudPosition == 2 || EspConfig.hudPosition == 3);

        List<String> lines = new ArrayList<>();
        String title = "AnarchyESP [" + KeybindManager.getKeyDisplay("menu") + "]";
        lines.add(title);

        if (EspConfig.hudShowCoords) {
            int x = (int) Math.floor(mc.player.getX());
            int y = (int) Math.floor(mc.player.getY());
            int z = (int) Math.floor(mc.player.getZ());
            String dir = mc.player.getDirection().getName().substring(0, 1).toUpperCase();
            lines.add("XYZ: " + x + ", " + y + ", " + z + " [" + dir + "] | " + mc.getFps() + " FPS");

            if (mc.level.dimension() == Level.OVERWORLD) {
                lines.add("Nether: " + (x / 8) + ", " + (z / 8));
            } else if (mc.level.dimension() == Level.NETHER) {
                lines.add("Overworld: " + (x * 8) + ", " + (z * 8));
            }
        }

        List<String> activeModules = new ArrayList<>();
        if (EspConfig.hudShowArrayList) {
            if (EspConfig.storageEspEnabled) activeModules.add(Lang.t("mod.storage"));
            if (EspConfig.playerEspEnabled) activeModules.add(Lang.t("mod.player"));
            if (EspConfig.entityEspEnabled) activeModules.add(Lang.t("mod.entity"));
            if (EspConfig.oreEspEnabled) activeModules.add(Lang.t("mod.ore"));
            if (EspConfig.tracersEnabled) activeModules.add(Lang.t("mod.tracers"));
            if (EspConfig.fullBrightEnabled) activeModules.add(Lang.t("mod.fullbright"));
            if (EspConfig.freeCamEnabled) activeModules.add(Lang.t("mod.freecam"));
            if (EspConfig.autoSprintEnabled) activeModules.add(Lang.t("mod.autosprint"));
            if (EspConfig.autoWalkEnabled) activeModules.add(Lang.t("mod.autowalk"));
            if (EspConfig.zoomEnabled) activeModules.add(Lang.t("mod.zoom"));
            if (EspConfig.autoTotemEnabled) activeModules.add(Lang.t("mod.autototem"));
            if (EspConfig.autoEatEnabled) activeModules.add(Lang.t("mod.autoeat"));
            if (EspConfig.playerAlertEnabled) activeModules.add(Lang.t("mod.alert"));
            activeModules.sort(Comparator.comparingInt((String s) -> font.width(s)).reversed());
        }

        int lineH = 12;
        int totalLines = lines.size() + activeModules.size();
        int startY = bottomAlign ? (screenH - 8 - totalLines * lineH) : 6;
        int curY = startY;

        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i);
            int w = font.width(text);
            int x = rightAlign ? (screenW - 8 - w) : 8;
            int bgX1 = x - 3;
            int bgX2 = x + w + 3;
            graphics.fill(bgX1, curY - 1, bgX2, curY + 10, 0x880D1117);
            if (i == 0) {
                graphics.fill(rightAlign ? bgX2 - 2 : bgX1, curY - 1, rightAlign ? bgX2 : bgX1 + 2, curY + 10, theme.accent);
                graphics.drawString(font, text, x, curY, theme.accent, true);
            } else {
                graphics.drawString(font, text, x, curY, 0xFFDDE4EE, true);
            }
            curY += lineH;
        }

        for (String mod : activeModules) {
            int w = font.width(mod);
            int x = rightAlign ? (screenW - 8 - w) : 8;
            int bgX1 = x - 3;
            int bgX2 = x + w + 3;
            graphics.fill(bgX1, curY - 1, bgX2, curY + 10, 0x770D1117);
            graphics.fill(rightAlign ? bgX2 - 2 : bgX1, curY - 1, rightAlign ? bgX2 : bgX1 + 2, curY + 10, theme.accent);
            graphics.drawString(font, mod, x, curY, 0xFFFFFFFF, true);
            curY += lineH;
        }
    }
}
