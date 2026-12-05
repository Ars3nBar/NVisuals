package dev.nvisuals.client.module.impl;

import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.render.AnimationUtil;
import dev.nvisuals.client.render.Render2DUtil;
import dev.nvisuals.client.setting.impl.SettingsImpl.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

import java.awt.Color;

public class TargetHudModule extends VisualModule {
    public final NumberSetting hudX = new NumberSetting("Target X", 0.56, 0.0, 0.9, 0.01);
    public final NumberSetting hudY = new NumberSetting("Target Y", 0.55, 0.0, 0.9, 0.01);

    private LivingEntity currentTarget;
    private long lastHitTime = 0L;
    private float animatedHp = 20.0f;
    private float openAnim = 0.0f;

    public TargetHudModule() {
        super("TargetHUD", Category.INTERFACE, true);
        addSettings(hudX, hudY);
    }

    public void setTarget(LivingEntity target) {
        this.currentTarget = target;
        this.lastHitTime = System.currentTimeMillis();
    }

    public void render(DrawContext context, boolean forcePreview) {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        boolean active = forcePreview || (currentTarget != null && currentTarget.isAlive() && (System.currentTimeMillis() - lastHitTime < 4000L));
        openAnim = AnimationUtil.lerp(openAnim, active ? 1.0f : 0.0f, 12.0f);
        if (openAnim < 0.02f) return;

        LivingEntity target = forcePreview ? mc.player : currentTarget;
        if (target == null) return;

        int sw = context.getScaledWindowWidth();
        int sh = context.getScaledWindowHeight();
        int w = 135;
        int h = 38;
        int x = (int) (sw * hudX.getFloat());
        int y = (int) (sh * hudY.getFloat());

        int accent1 = ThemeModule.INSTANCE.getAccentColor(0);
        int accent2 = ThemeModule.INSTANCE.getAccentColor(2);
        int bgAlpha = (int) (ThemeModule.INSTANCE.hudOpacity.getFloat() * 255 * openAnim);
        int bg = new Color(10, 15, 24, bgAlpha).getRGB();

        context.getMatrices().push();
        float scale = 0.85f + 0.15f * AnimationUtil.easeOutBack(openAnim);
        context.getMatrices().translate(x + w / 2.0f, y + h / 2.0f, 0);
        context.getMatrices().scale(scale, scale, 1.0f);
        context.getMatrices().translate(-(x + w / 2.0f), -(y + h / 2.0f), 0);

        Render2DUtil.drawStyledRect(context, x, y, w, h, bg, accent1);

        float hp = target.getHealth() + target.getAbsorptionAmount();
        float maxHp = Math.max(1.0f, target.getMaxHealth());
        animatedHp = AnimationUtil.lerp(animatedHp, Math.min(hp, maxHp), 10.0f);

        String name = target.getName().getString();
        if (name.length() > 14) name = name.substring(0, 14) + "..";

        context.drawTextWithShadow(mc.textRenderer, name, x + 8, y + 7, 0xFFFFFFFF);
        String hpText = String.format("%.1f HP", hp);
        context.drawTextWithShadow(mc.textRenderer, hpText, x + w - mc.textRenderer.getWidth(hpText) - 8, y + 7, accent1);

        int barX = x + 8;
        int barY = y + 22;
        int barW = w - 16;
        int barH = 8;

        context.fill(barX, barY, barX + barW, barY + barH, new Color(25, 32, 45, 220).getRGB());
        int filledW = (int) (barW * Math.min(1.0f, animatedHp / maxHp));
        if (filledW > 0) {
            Render2DUtil.drawHorizontalGradient(context, barX, barY, filledW, barH, accent1, accent2);
        }

        context.getMatrices().pop();
    }
}
