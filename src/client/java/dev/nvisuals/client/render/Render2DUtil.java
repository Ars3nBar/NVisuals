package dev.nvisuals.client.render;

import net.minecraft.client.gui.DrawContext;

public class Render2DUtil {
    public static void drawStyledRect(DrawContext context, int x, int y, int width, int height, int bgColor, int borderColor) {
        context.fill(x + 1, y + 1, x + width - 1, y + height - 1, bgColor);
        context.fill(x + 1, y, x + width - 1, y + 1, borderColor);
        context.fill(x + 1, y + height - 1, x + width - 1, y + height, borderColor);
        context.fill(x, y + 1, x + 1, y + height - 1, borderColor);
        context.fill(x + width - 1, y + 1, x + width, y + height - 1, borderColor);
    }

    public static void drawHorizontalGradient(DrawContext context, int x, int y, int width, int height, int startColor, int endColor) {
        for (int i = 0; i < width; i++) {
            float ratio = (float) i / width;
            int color = interpolateColor(startColor, endColor, ratio);
            context.fill(x + i, y, x + i + 1, y + height, color);
        }
    }

    public static int interpolateColor(int color1, int color2, float fraction) {
        int a1 = (color1 >> 24) & 0xFF, r1 = (color1 >> 16) & 0xFF, g1 = (color1 >> 8) & 0xFF, b1 = color1 & 0xFF;
        int a2 = (color2 >> 24) & 0xFF, r2 = (color2 >> 16) & 0xFF, g2 = (color2 >> 8) & 0xFF, b2 = color2 & 0xFF;

        int a = (int) (a1 + (a2 - a1) * fraction);
        int r = (int) (r1 + (r2 - r1) * fraction);
        int g = (int) (g1 + (g2 - g1) * fraction);
        int b = (int) (b1 + (b2 - b1) * fraction);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
