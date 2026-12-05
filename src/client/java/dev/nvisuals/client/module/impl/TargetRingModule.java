package dev.nvisuals.client.module.impl;

import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.setting.impl.SettingsImpl.*;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class TargetRingModule extends VisualModule {
    public final ModeSetting style = new ModeSetting("Режим", "WaveRing", "WaveRing", "Ghosts", "DualRing");
    public final NumberSetting radius = new NumberSetting("Радиус", 0.85, 0.4, 2.0, 0.05);
    public final NumberSetting speed = new NumberSetting("Скорость", 2.5, 0.5, 6.0, 0.25);

    private LivingEntity target;
    private long lastHitTime = 0L;

    public TargetRingModule() {
        super("TargetRing", Category.COMBAT, true);
        addSettings(style, radius, speed);
    }

    public void setTarget(LivingEntity entity) {
        this.target = entity;
        this.lastHitTime = System.currentTimeMillis();
    }

    public void render(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d camPos, float tickDelta) {
        if (!isEnabled() || target == null || !target.isAlive() || (System.currentTimeMillis() - lastHitTime > 4000L)) return;

        double x = MathHelper.lerp(tickDelta, target.prevX, target.getX()) - camPos.x;
        double y = MathHelper.lerp(tickDelta, target.prevY, target.getY()) - camPos.y;
        double z = MathHelper.lerp(tickDelta, target.prevZ, target.getZ()) - camPos.z;

        double time = (System.currentTimeMillis() / 1000.0) * speed.getFloat();
        float r = radius.getFloat();
        float height = target.getHeight();
        int accent = ThemeModule.INSTANCE.getAccentColor(0);
        int red = (accent >> 16) & 0xFF, green = (accent >> 8) & 0xFF, blue = accent & 0xFF;

        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getDebugLineStrip(3.0));
        matrices.push();
        matrices.translate(x, y, z);
        Matrix4f mat = matrices.peek().getPositionMatrix();

        if (style.is("WaveRing") || style.is("DualRing")) {
            float yOffset = (float) ((Math.sin(time) + 1.0) * 0.5 * height);
            for (int i = 0; i <= 48; i++) {
                double angle = (2.0 * Math.PI * i) / 48.0;
                buffer.vertex(mat, (float) (Math.cos(angle) * r), yOffset, (float) (Math.sin(angle) * r))
                      .color(red, green, blue, 230);
            }
        } else if (style.is("Ghosts")) {
            for (int g = 0; g < 3; g++) {
                double baseAngle = time + (g * Math.PI * 2.0 / 3.0);
                for (int tail = 0; tail < 14; tail++) {
                    double a = baseAngle - tail * 0.12;
                    float gy = (float) ((Math.sin(a * 1.5) + 1.0) * 0.45 * height) + 0.15f;
                    int alpha = Math.max(10, 240 - tail * 16);
                    buffer.vertex(mat, (float) (Math.cos(a) * r), gy, (float) (Math.sin(a) * r))
                          .color(red, green, blue, alpha);
                }
            }
        }
        matrices.pop();
    }
}
