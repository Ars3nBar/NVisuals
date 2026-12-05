package dev.nvisuals.client.ui;

import dev.nvisuals.client.module.impl.ThemeModule;
import dev.nvisuals.client.render.AnimationUtil;
import dev.nvisuals.client.render.Render2DUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

import java.awt.Color;

public class AnimatedButton extends PressableWidget {
    private final Runnable onPressAction;
    private float hoverProgress = 0.0f;

    public AnimatedButton(int x, int y, int width, int height, Text message, Runnable onPress) {
        super(x, y, width, height, message);
        this.onPressAction = onPress;
    }

    @Override
    public void onPress() {
        if (onPressAction != null) onPressAction.run();
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        float target = this.isHovered() ? 1.0f : 0.0f;
        hoverProgress = AnimationUtil.lerp(hoverProgress, target, 12.0f);

        int expand = (int) (hoverProgress * 6);
        int drawX = this.getX() - expand;
        int drawW = this.width + expand * 2;

        int accent = ThemeModule.INSTANCE.getAccentColor(0);
        int bgColor = Render2DUtil.interpolateColor(
                new Color(12, 18, 28, 185).getRGB(),
                new Color(18, 36, 54, 225).getRGB(),
                hoverProgress
        );
        int borderColor = Render2DUtil.interpolateColor(
                new Color(80, 120, 160, 100).getRGB(),
                accent,
                hoverProgress
        );

        Render2DUtil.drawStyledRect(context, drawX, this.getY(), drawW, this.height, bgColor, borderColor);

        if (hoverProgress > 0.05f) {
            int barWidth = (int) (drawW * hoverProgress);
            int barX = drawX + (drawW - barWidth) / 2;
            context.fill(barX, this.getY() + this.height - 2, barX + barWidth, this.getY() + this.height, accent);
        }

        var textRenderer = MinecraftClient.getInstance().textRenderer;
        int textColor = Render2DUtil.interpolateColor(0xFFCCCCCC, 0xFFFFFFFF, hoverProgress);
        context.drawCenteredTextWithShadow(
                textRenderer,
                this.getMessage(),
                this.getX() + this.width / 2,
                this.getY() + (this.height - 8) / 2,
                textColor
        );
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }
}
