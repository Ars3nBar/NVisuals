package dev.nvisuals.client.module.impl;

import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.setting.impl.SettingsImpl.*;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JumpCirclesModule extends VisualModule {
    public final NumberSetting maxRadius = new NumberSetting("Макс. радиус", 1.5, 0.5, 3.0, 0.1);
    public final NumberSetting lifetime = new NumberSetting("Время жизни", 1.2, 0.4, 3.0, 0.1);

    private final List<Circle> circles = new ArrayList<>();

    public JumpCirclesModule() {
        super("JumpCircles", Category.PLAYER, true);
        addSettings(maxRadius, lifetime);
    }

    public void addCircle(Vec3d pos) {
        if (isEnabled()) circles.add(new Circle(pos, System.currentTimeMillis()));
    }

    public void render(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d camPos) {
        if (!isEnabled() || circles.isEmpty()) return;

        long now = System.currentTimeMillis();
        long lifeMs = (long) (lifetime.getFloat() * 1000L);
        int accent = ThemeModule.INSTANCE.getAccentColor(1);
        int r = (accent >> 16) & 0xFF, g = (accent >> 8) & 0xFF, b = accent & 0xFF;

        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getDebugLineStrip(2.5));
        Iterator<Circle> it = circles.iterator();

        while (it.hasNext()) {
            Circle c = it.next();
            float progress = (now - c.spawnTime) / (float) lifeMs;
            if (progress >= 1.0f) {
                it.remove();
                continue;
            }

            float rad = 0.2f + progress * maxRadius.getFloat();
            int alpha = (int) ((1.0f - progress) * 240);

            matrices.push();
            matrices.translate(c.pos.x - camPos.x, c.pos.y - camPos.y + 0.02, c.pos.z - camPos.z);
            Matrix4f mat = matrices.peek().getPositionMatrix();

            for (int i = 0; i <= 48; i++) {
                double angle = (2.0 * Math.PI * i) / 48.0;
                buffer.vertex(mat, (float) (Math.cos(angle) * rad), 0, (float) (Math.sin(angle) * rad))
                      .color(r, g, b, alpha);
            }
            matrices.pop();
        }
    }

    private record Circle(Vec3d pos, long spawnTime) {}
}
