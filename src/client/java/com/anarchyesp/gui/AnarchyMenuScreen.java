package com.anarchyesp.gui;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.config.KeybindManager;
import com.anarchyesp.config.Lang;
import com.anarchyesp.config.MenuTheme;
import com.anarchyesp.freecam.FreeCamController;
import com.anarchyesp.scanner.OreScanner;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

public final class AnarchyMenuScreen extends Screen {

    private static int selectedTab = 0; // 0=ESP, 1=Move, 2=Combat, 3=Hotkeys, 4=Customize
    private static int hotkeyPage = 0;
    private String listeningKeyId = null;

    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;

    public AnarchyMenuScreen() {
        super(Component.literal("AnarchyESP Mod Menu"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        this.panelW = Math.min(440, this.width - 20);
        this.panelH = Math.min(276, this.height - 20);
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = (this.height - this.panelH) / 2;

        // Nút đổi ngôn ngữ nhanh + nút đóng ở thanh tiêu đề
        this.addRenderableWidget(Button.builder(
                Component.literal(EspConfig.languageMode),
                btn -> {
                    Lang.cycleLanguageMode();
                    this.rebuildWidgets();
                }
        ).bounds(panelX + panelW - 72, panelY + 5, 44, 16).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("X"),
                btn -> this.onClose()
        ).bounds(panelX + panelW - 24, panelY + 5, 18, 16).build());

        // 5 Tab danh mục
        String[] tabKeys = {"tab.esp", "tab.move", "tab.combat", "tab.hotkeys", "tab.custom"};
        int tabGap = 3;
        int usableW = panelW - 16;
        int tabW = (usableW - tabGap * (tabKeys.length - 1)) / tabKeys.length;
        int tabY = panelY + 26;
        for (int i = 0; i < tabKeys.length; i++) {
            final int idx = i;
            String label = (selectedTab == idx ? "§l" : "") + Lang.t(tabKeys[i]);
            this.addRenderableWidget(Button.builder(
                    Component.literal(label),
                    btn -> {
                        selectedTab = idx;
                        this.listeningKeyId = null;
                        this.rebuildWidgets();
                    }
            ).bounds(panelX + 8 + i * (tabW + tabGap), tabY, tabW, 18).build());
        }

        int contentX = panelX + 10;
        int contentY = panelY + 50;
        int contentW = panelW - 20;

        switch (selectedTab) {
            case 0 -> buildEspTab(contentX, contentY, contentW);
            case 1 -> buildMovementTab(contentX, contentY, contentW);
            case 2 -> buildCombatTab(contentX, contentY, contentW);
            case 3 -> buildHotkeysTab(contentX, contentY, contentW);
            case 4 -> buildCustomizeTab(contentX, contentY, contentW);
            default -> buildEspTab(contentX, contentY, contentW);
        }
    }

    private void buildEspTab(int x, int y, int w) {
        int row = 0;
        int gap = 22;

        // Row 0: Storage ESP + hotkey + radius slider
        int half = (w - 6) / 2;
        addModuleRow(x, y + row * gap, half, "storage", EspConfig.storageEspEnabled, () -> {
            EspConfig.storageEspEnabled = !EspConfig.storageEspEnabled;
            EspConfig.save();
        });
        addSlider(x + half + 6, y + row * gap, half, 18,
                (EspConfig.storageChunkRadius - 2.0) / 10.0,
                val -> {
                    int r = 2 + (int) Math.round(val * 10.0);
                    return Lang.t("opt.storage_radius") + ": " + r + " " + Lang.t("opt.chunks");
                },
                val -> {
                    EspConfig.storageChunkRadius = 2 + (int) Math.round(val * 10.0);
                    EspConfig.save();
                });
        row++;

        // Row 1: Storage sub-toggles (4 mini buttons)
        int qW = (w - 9) / 4;
        addMiniToggle(x, y + row * gap, qW, "opt.chests", EspConfig.showChests, () -> {
            EspConfig.showChests = !EspConfig.showChests;
            EspConfig.save();
        });
        addMiniToggle(x + (qW + 3), y + row * gap, qW, "opt.shulkers", EspConfig.showShulkers, () -> {
            EspConfig.showShulkers = !EspConfig.showShulkers;
            EspConfig.save();
        });
        addMiniToggle(x + (qW + 3) * 2, y + row * gap, qW, "opt.echests", EspConfig.showEnderChests, () -> {
            EspConfig.showEnderChests = !EspConfig.showEnderChests;
            EspConfig.save();
        });
        addMiniToggle(x + (qW + 3) * 3, y + row * gap, qW, "opt.barrels", EspConfig.showBarrels, () -> {
            EspConfig.showBarrels = !EspConfig.showBarrels;
            EspConfig.save();
        });
        row++;

        // Row 2: Ore ESP + Ore radius slider
        addModuleRow(x, y + row * gap, half, "ore", EspConfig.oreEspEnabled, () -> {
            EspConfig.oreEspEnabled = !EspConfig.oreEspEnabled;
            if (!EspConfig.oreEspEnabled) {
                OreScanner.clear();
            }
            EspConfig.save();
        });
        addSlider(x + half + 6, y + row * gap, half, 18,
                (EspConfig.oreChunkRadius - 1.0) / 5.0,
                val -> {
                    int r = 1 + (int) Math.round(val * 5.0);
                    return Lang.t("opt.ore_radius") + ": " + r + " " + Lang.t("opt.chunks");
                },
                val -> {
                    int r = 1 + (int) Math.round(val * 5.0);
                    if (r != EspConfig.oreChunkRadius) {
                        EspConfig.oreChunkRadius = r;
                        OreScanner.forceRescan();
                        EspConfig.save();
                    }
                });
        row++;

        // Row 3: Ore type sub-toggles
        addMiniToggle(x, y + row * gap, qW, "opt.diamond", EspConfig.oreDiamond, () -> {
            EspConfig.oreDiamond = !EspConfig.oreDiamond;
            OreScanner.forceRescan();
            EspConfig.save();
        });
        addMiniToggle(x + (qW + 3), y + row * gap, qW, "opt.debris", EspConfig.oreDebris, () -> {
            EspConfig.oreDebris = !EspConfig.oreDebris;
            OreScanner.forceRescan();
            EspConfig.save();
        });
        addMiniToggle(x + (qW + 3) * 2, y + row * gap, qW, "opt.emerald", EspConfig.oreEmerald, () -> {
            EspConfig.oreEmerald = !EspConfig.oreEmerald;
            OreScanner.forceRescan();
            EspConfig.save();
        });
        addMiniToggle(x + (qW + 3) * 3, y + row * gap, qW, "opt.gold", EspConfig.oreGold, () -> {
            EspConfig.oreGold = !EspConfig.oreGold;
            OreScanner.forceRescan();
            EspConfig.save();
        });
        row++;

        // Row 4: Player ESP + FullBright
        addModuleRow(x, y + row * gap, half, "player", EspConfig.playerEspEnabled, () -> {
            EspConfig.playerEspEnabled = !EspConfig.playerEspEnabled;
            EspConfig.save();
        });
        addModuleRow(x + half + 6, y + row * gap, half, "fullbright", EspConfig.fullBrightEnabled, () -> {
            EspConfig.fullBrightEnabled = !EspConfig.fullBrightEnabled;
            EspConfig.save();
        });
        row++;

        // Row 5: Entity ESP + Tracers
        addModuleRow(x, y + row * gap, half, "entity", EspConfig.entityEspEnabled, () -> {
            EspConfig.entityEspEnabled = !EspConfig.entityEspEnabled;
            EspConfig.save();
        });
        addModuleRow(x + half + 6, y + row * gap, half, "tracers", EspConfig.tracersEnabled, () -> {
            EspConfig.tracersEnabled = !EspConfig.tracersEnabled;
            EspConfig.save();
        });
        row++;

        // Row 6: Entity & Tracer sub-filters (3+3 compact)
        int sW = (w - 10) / 3;
        addMiniToggle(x, y + row * gap, sW, "opt.crystals", EspConfig.showEndCrystals, () -> {
            EspConfig.showEndCrystals = !EspConfig.showEndCrystals;
            EspConfig.save();
        });
        addMiniToggle(x + sW + 5, y + row * gap, sW, "opt.items", EspConfig.showDroppedItems, () -> {
            EspConfig.showDroppedItems = !EspConfig.showDroppedItems;
            EspConfig.save();
        });
        addMiniToggle(x + (sW + 5) * 2, y + row * gap, sW, "opt.mobs", EspConfig.showHostileMobs, () -> {
            EspConfig.showHostileMobs = !EspConfig.showHostileMobs;
            EspConfig.save();
        });
        row++;

        addMiniToggle(x, y + row * gap, sW, "opt.tracer_players", EspConfig.tracerPlayers, () -> {
            EspConfig.tracerPlayers = !EspConfig.tracerPlayers;
            EspConfig.save();
        });
        addMiniToggle(x + sW + 5, y + row * gap, sW, "opt.tracer_shulkers", EspConfig.tracerShulkers, () -> {
            EspConfig.tracerShulkers = !EspConfig.tracerShulkers;
            EspConfig.save();
        });
        addMiniToggle(x + (sW + 5) * 2, y + row * gap, sW, "opt.tracer_crystals", EspConfig.tracerCrystals, () -> {
            EspConfig.tracerCrystals = !EspConfig.tracerCrystals;
            EspConfig.save();
        });
    }

    private void buildMovementTab(int x, int y, int w) {
        int gap = 26;
        int half = (w - 6) / 2;

        // FreeCam + Speed slider
        addModuleRow(x, y, half, "freecam", FreeCamController.isEnabled(), () -> {
            FreeCamController.toggle(Minecraft.getInstance());
        });
        addSlider(x + half + 6, y, half, 18,
                (EspConfig.freeCamSpeed - 0.1) / 4.9,
                val -> {
                    double s = Math.round((0.1 + val * 4.9) * 10.0) / 10.0;
                    return String.format("%s: %.1fx", Lang.t("opt.freecam_speed"), s);
                },
                val -> {
                    EspConfig.freeCamSpeed = Math.round((0.1 + val * 4.9) * 10.0) / 10.0;
                    EspConfig.save();
                });

        // AutoSprint + AutoWalk
        addModuleRow(x, y + gap, half, "autosprint", EspConfig.autoSprintEnabled, () -> {
            EspConfig.autoSprintEnabled = !EspConfig.autoSprintEnabled;
            EspConfig.save();
        });
        addModuleRow(x + half + 6, y + gap, half, "autowalk", EspConfig.autoWalkEnabled, () -> {
            EspConfig.autoWalkEnabled = !EspConfig.autoWalkEnabled;
            EspConfig.save();
        });

        // Zoom + FOV slider
        addModuleRow(x, y + gap * 2, half, "zoom", EspConfig.zoomEnabled, () -> {
            EspConfig.zoomEnabled = !EspConfig.zoomEnabled;
        });
        addSlider(x + half + 6, y + gap * 2, half, 18,
                (EspConfig.zoomFov - 10.0) / 40.0,
                val -> {
                    int fov = 10 + (int) Math.round(val * 40.0);
                    return Lang.t("opt.zoom_fov") + ": " + fov;
                },
                val -> {
                    EspConfig.zoomFov = 10 + (int) Math.round(val * 40.0);
                    EspConfig.save();
                });
    }

    private void buildCombatTab(int x, int y, int w) {
        int gap = 26;
        int half = (w - 6) / 2;

        // AutoTotem
        addModuleRow(x, y, w, "autototem", EspConfig.autoTotemEnabled, () -> {
            EspConfig.autoTotemEnabled = !EspConfig.autoTotemEnabled;
            EspConfig.save();
        });

        // AutoEat + Hunger threshold slider
        addModuleRow(x, y + gap, half, "autoeat", EspConfig.autoEatEnabled, () -> {
            EspConfig.autoEatEnabled = !EspConfig.autoEatEnabled;
            EspConfig.save();
        });
        addSlider(x + half + 6, y + gap, half, 18,
                (EspConfig.autoEatHunger - 6.0) / 13.0,
                val -> {
                    int h = 6 + (int) Math.round(val * 13.0);
                    return Lang.t("opt.eat_hunger") + " " + h;
                },
                val -> {
                    EspConfig.autoEatHunger = 6 + (int) Math.round(val * 13.0);
                    EspConfig.save();
                });

        // Player Radar Alert & No Fluid Overlay
        addSimpleToggle(x, y + gap * 2, half, "mod.alert", EspConfig.playerAlertEnabled, () -> {
            EspConfig.playerAlertEnabled = !EspConfig.playerAlertEnabled;
            EspConfig.save();
        });
        addSimpleToggle(x + half + 6, y + gap * 2, half, "mod.nooverlay", EspConfig.noOverlayEnabled, () -> {
            EspConfig.noOverlayEnabled = !EspConfig.noOverlayEnabled;
            EspConfig.save();
        });
    }

    private void buildHotkeysTab(int x, int y, int w) {
        List<String> ids = new ArrayList<>(KeybindManager.all().keySet());
        int perPage = 10; // 2 columns x 5 rows
        int maxPage = Math.max(0, (ids.size() - 1) / perPage);
        if (hotkeyPage > maxPage) {
            hotkeyPage = maxPage;
        }

        int start = hotkeyPage * perPage;
        int end = Math.min(ids.size(), start + perPage);
        int colW = (w - 8) / 2;
        int rowGap = 24;

        for (int i = start; i < end; i++) {
            String id = ids.get(i);
            int local = i - start;
            int col = local % 2;
            int row = local / 2;
            int bx = x + col * (colW + 8);
            int by = y + row * rowGap;

            String label = Lang.t("mod." + id);
            String keyText = id.equals(this.listeningKeyId)
                    ? "§e" + Lang.t("ui.press_key")
                    : "§b[" + KeybindManager.getKeyDisplay(id) + "]";

            this.addRenderableWidget(Button.builder(
                    Component.literal(label + ": " + keyText),
                    btn -> {
                        this.listeningKeyId = id;
                        this.rebuildWidgets();
                    }
            ).bounds(bx, by, colW, 19).build());
        }

        int footerBtnY = panelY + panelH - 44;
        this.addRenderableWidget(Button.builder(
                Lang.comp("ui.prev"),
                btn -> {
                    hotkeyPage = Math.max(0, hotkeyPage - 1);
                    this.rebuildWidgets();
                }
        ).bounds(x, footerBtnY, 70, 18).build());

        this.addRenderableWidget(Button.builder(
                Lang.comp("ui.next"),
                btn -> {
                    hotkeyPage = Math.min(maxPage, hotkeyPage + 1);
                    this.rebuildWidgets();
                }
        ).bounds(x + 74, footerBtnY, 70, 18).build());

        this.addRenderableWidget(Button.builder(
                Lang.comp("ui.reset_keys"),
                btn -> {
                    this.listeningKeyId = null;
                    KeybindManager.resetAllDefaults();
                    this.rebuildWidgets();
                }
        ).bounds(x + w - 150, footerBtnY, 150, 18).build());
    }

    private void buildCustomizeTab(int x, int y, int w) {
        int gap = 25;
        int half = (w - 6) / 2;

        // Language & Theme
        this.addRenderableWidget(Button.builder(
                Component.literal(Lang.t("ui.lang_label") + ": §e" + Lang.currentLanguageLabel()),
                btn -> {
                    Lang.cycleLanguageMode();
                    this.rebuildWidgets();
                }
        ).bounds(x, y, half, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal(Lang.t("ui.theme") + ": §b" + MenuTheme.current().displayName()),
                btn -> {
                    MenuTheme.cycle();
                    this.rebuildWidgets();
                }
        ).bounds(x + half + 6, y, half, 20).build());

        // Menu Opacity slider
        addSlider(x, y + gap, w, 20,
                (EspConfig.menuOpacity - 40.0) / 55.0,
                val -> {
                    int pct = 40 + (int) Math.round(val * 55.0);
                    return Lang.t("ui.opacity") + ": " + pct + "%";
                },
                val -> {
                    EspConfig.menuOpacity = 40 + (int) Math.round(val * 55.0);
                    EspConfig.save();
                });

        // HUD toggles
        addSimpleToggle(x, y + gap * 2, half, "ui.hud_toggle", EspConfig.hudEnabled, () -> {
            EspConfig.hudEnabled = !EspConfig.hudEnabled;
            EspConfig.save();
        });
        this.addRenderableWidget(Button.builder(
                Component.literal(Lang.t("ui.hud_pos") + ": §e" + Lang.t("ui.pos_" + EspConfig.hudPosition)),
                btn -> {
                    EspConfig.hudPosition = (EspConfig.hudPosition + 1) % 4;
                    EspConfig.save();
                    this.rebuildWidgets();
                }
        ).bounds(x + half + 6, y + gap * 2, half, 20).build());

        addSimpleToggle(x, y + gap * 3, half, "ui.hud_list", EspConfig.hudShowArrayList, () -> {
            EspConfig.hudShowArrayList = !EspConfig.hudShowArrayList;
            EspConfig.save();
        });
        addSimpleToggle(x + half + 6, y + gap * 3, half, "ui.hud_coords", EspConfig.hudShowCoords, () -> {
            EspConfig.hudShowCoords = !EspConfig.hudShowCoords;
            EspConfig.save();
        });

        // Reset UI defaults
        this.addRenderableWidget(Button.builder(
                Lang.comp("ui.reset_ui"),
                btn -> {
                    EspConfig.resetMenuDefaults();
                    this.rebuildWidgets();
                }
        ).bounds(x, y + gap * 4 + 4, w, 20).build());
    }

    private void addModuleRow(int x, int y, int w, String id, boolean enabled, Runnable onToggle) {
        int keyW = 48;
        int toggleW = w - keyW - 3;
        String state = enabled ? "§a" + Lang.t("ui.on") : "§c" + Lang.t("ui.off");
        this.addRenderableWidget(Button.builder(
                Component.literal(Lang.t("mod." + id) + " [" + state + "§r]"),
                btn -> {
                    onToggle.run();
                    this.rebuildWidgets();
                }
        ).bounds(x, y, toggleW, 18).build());

        String keyLabel = id.equals(this.listeningKeyId)
                ? "§e..."
                : "§7[" + KeybindManager.getKeyDisplay(id) + "]";
        this.addRenderableWidget(Button.builder(
                Component.literal(keyLabel),
                btn -> {
                    this.listeningKeyId = id;
                    this.rebuildWidgets();
                }
        ).bounds(x + toggleW + 3, y, keyW, 18).build());
    }

    private void addSimpleToggle(int x, int y, int w, String langKey, boolean enabled, Runnable onToggle) {
        String state = enabled ? "§a" + Lang.t("ui.on") : "§c" + Lang.t("ui.off");
        this.addRenderableWidget(Button.builder(
                Component.literal(Lang.t(langKey) + ": " + state),
                btn -> {
                    onToggle.run();
                    this.rebuildWidgets();
                }
        ).bounds(x, y, w, 20).build());
    }

    private void addMiniToggle(int x, int y, int w, String langKey, boolean enabled, Runnable onToggle) {
        String prefix = enabled ? "§a✔ " : "§8✖ ";
        this.addRenderableWidget(Button.builder(
                Component.literal(prefix + Lang.t(langKey)),
                btn -> {
                    onToggle.run();
                    this.rebuildWidgets();
                }
        ).bounds(x, y, w, 17).build());
    }

    private void addSlider(
            int x, int y, int w, int h, double initialNorm,
            DoubleFunction<String> labelFn, DoubleConsumer onChange
    ) {
        this.addRenderableWidget(new ConfigSlider(x, y, w, h, initialNorm, labelFn, onChange));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (this.listeningKeyId != null) {
            if (keyCode == InputConstants.KEY_ESCAPE) {
                if (!"menu".equals(this.listeningKeyId)) {
                    KeybindManager.setKey(this.listeningKeyId, -1);
                }
            } else if (keyCode == InputConstants.KEY_BACKSPACE || keyCode == InputConstants.KEY_DELETE) {
                if (!"menu".equals(this.listeningKeyId)) {
                    KeybindManager.setKey(this.listeningKeyId, -1);
                }
            } else {
                KeybindManager.setKey(this.listeningKeyId, keyCode);
            }
            this.listeningKeyId = null;
            this.rebuildWidgets();
            return true;
        }
        if (KeybindManager.matchesKey("menu", keyCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x55000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        MenuTheme theme = MenuTheme.current();
        int bg = theme.panelBackground();
        int headerBg = theme.headerBackground();

        // Nền chính và thanh tiêu đề
        graphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, bg);
        graphics.fill(panelX, panelY, panelX + panelW, panelY + 24, headerBg);
        // Đường kẻ nhấn phía trên cùng
        graphics.fill(panelX, panelY, panelX + panelW, panelY + 2, theme.accent);

        // Viền khung panel
        graphics.fill(panelX, panelY, panelX + panelW, panelY + 1, theme.border);
        graphics.fill(panelX, panelY + panelH - 1, panelX + panelW, panelY + panelH, theme.border);
        graphics.fill(panelX, panelY, panelX + 1, panelY + panelH, theme.border);
        graphics.fill(panelX + panelW - 1, panelY, panelX + panelW, panelY + panelH, theme.border);

        // Đường phân cách tab
        graphics.fill(panelX + 6, panelY + 46, panelX + panelW - 6, panelY + 47, theme.accentDark);

        // Tiêu đề
        graphics.drawString(this.font, "AnarchyESP v2.0", panelX + 10, panelY + 8, theme.accent, true);

        // Thanh hướng dẫn chân trang
        graphics.fill(panelX + 6, panelY + panelH - 18, panelX + panelW - 6, panelY + panelH - 17, theme.accentDark);
        graphics.drawCenteredString(this.font, Lang.t("ui.footer"), panelX + panelW / 2, panelY + panelH - 13, 0xFFB0BAC9);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private static final class ConfigSlider extends AbstractSliderButton {
        private final DoubleFunction<String> labelFn;
        private final DoubleConsumer onChange;

        ConfigSlider(int x, int y, int w, int h, double initialNorm,
                     DoubleFunction<String> labelFn, DoubleConsumer onChange) {
            super(x, y, w, h, Component.literal(labelFn.apply(clamp01(initialNorm))), clamp01(initialNorm));
            this.labelFn = labelFn;
            this.onChange = onChange;
        }

        private static double clamp01(double v) {
            return Math.max(0.0, Math.min(1.0, v));
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.literal(this.labelFn.apply(this.value)));
        }

        @Override
        protected void applyValue() {
            this.onChange.accept(this.value);
        }
    }
}
