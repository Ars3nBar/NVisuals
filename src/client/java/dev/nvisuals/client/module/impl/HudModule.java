package dev.nvisuals.client.module.impl;

import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.render.AnimationUtil;
import dev.nvisuals.client.render.Render2DUtil;
import dev.nvisuals.client.setting.impl.SettingsImpl.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.awt.Color;

public class HudModule extends VisualModule {
    public final BoolSetting dynamicIsland = new BoolSetting("Dynamic Island", true);
    public final BoolSetting showCoords = new BoolSetting("Координаты", true);
    public final BoolSetting armorHud = new BoolSetting("Броня на экране", true);
    public final BoolSetting totemCounter = new BoolSetting("Счётчик тотемов", true);

    public final NumberSetting armorX = new NumberSetting("Armor X", 0.52, 0.0, 0.95, 0.01);
    public final NumberSetting armorY = new NumberSetting("Armor Y", 0.91, 0.0, 0.95, 0.01);
    public final NumberSetting totemX = new NumberSetting("Totem X", 0.45, 0.0, 0.95, 0.01);
    public final NumberSetting totemY = new NumberSetting("Totem Y", 0.85, 0.0, 0.95, 0.01);

    private float islandWidthAnim = 150.0f;

    public HudModule() {
        super("StudioHUD", Category.INTERFACE, true);
        addSettings(dynamicIsland, showCoords, armorHud, totemCounter, armorX, armorY, totemX, totemY);
    }

    public void render(DrawContext context) {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        int sw = context.getScaledWindowWidth();
        int sh = context.getScaledWindowHeight();
        int accent = ThemeModule.INSTANCE.getAccentColor(0);
        int bgAlpha = (int) (ThemeModule.INSTANCE.hudOpacity.getFloat() * 255);
        int bg = new Color(10, 14, 22, bgAlpha).getRGB();

        if (dynamicIsland.getValue()) {
            int fps = mc.getCurrentFps();
            int ping = (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null)
                    ? mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency() : 0;

            String info = "NVisuals §7| §f" + fps + " FPS §7| §b" + ping + "ms";
            if (showCoords.getValue()) {
                info += String.format(" §7| §f%d %d %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());
            }

            float targetW = mc.textRenderer.getWidth(info) + 20;
            islandWidthAnim = AnimationUtil.lerp(islandWidthAnim, targetW, 10.0f);

            int w = (int) islandWidthAnim;
            int h = 20;
            int x = sw / 2 - w / 2;
            int y = 6;

            Render2DUtil.drawStyledRect(context, x, y, w, h, bg, accent);
            context.drawCenteredTextWithShadow(mc.textRenderer, info, sw / 2, y + 6, 0xFFFFFFFF);
        }

        if (armorHud.getValue()) {
            int ax = (int) (sw * armorX.getFloat());
            int ay = (int) (sh * armorY.getFloat());
            int offset = 0;
            for (ItemStack armor : mc.player.getArmorItems()) {
                if (!armor.isEmpty()) {
                    context.drawItem(armor, ax + offset, ay);
                    context.drawStackOverlay(mc.textRenderer, armor, ax + offset, ay);
                    offset += 18;
                }
            }
        }

        if (totemCounter.getValue()) {
            int totems = 0;
            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (stack.isOf(Items.TOTEM_OF_UNDYING)) totems += stack.getCount();
            }
            if (totems > 0) {
                int tx = (int) (sw * totemX.getFloat());
                int ty = (int) (sh * totemY.getFloat());
                Render2DUtil.drawStyledRect(context, tx, ty, 38, 20, bg, accent);
                context.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), tx + 2, ty + 2);
                context.drawTextWithShadow(mc.textRenderer, "x" + totems, tx + 20, ty + 6, 0xFFFFFFFF);
            }
        }
    }
}
