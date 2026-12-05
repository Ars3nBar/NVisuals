package dev.nvisuals.client.module.impl;

import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.setting.impl.SettingsImpl.*;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TrailsModule extends VisualModule {
    public final NumberSetting length = new NumberSetting("Длина (сек)", 0.8, 0.2, 2.5, 0.1);

    private final List<TrailPoint> points = new ArrayList<>();

    public TrailsModule() {
        super("AuroraTrails", Category.PLAYER, true);
        addSettings(length);
    }

    public void onTick(ClientPlayerEntity player) {
        if (!isEnabled()) {
            points.clear();
            return;
        }
        if (player.getVelocity().horizontalLengthSquared() > 0.001) {
            points.add(new TrailPoint(player.getPos().add(0, 0.15, 0), System.currentTimeMillis()));
        }
    }

    public void render(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d camPos) {
        if (!isEnabled() || points.size() < 2) return;

        long now = System.currentTimeMillis();
        long maxAge = (long) (length.getFloat() * 1000L);
        int accent = ThemeModule.INSTANCE.getAccentColor(2);
        int r = (accent >> 16) & 0xFF, g = (accent >> 8) & 0xFF, b = accent & 0xFF;

        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getDebugLineStrip(3.0));
        Matrix4f mat = matrices.peek().getPositionMatrix();

        Iterator<TrailPoint> it = points.iterator();
        while (it.hasNext()) {
            TrailPoint p = it.next();
            float age = (now - p.time) / (float) maxAge;
            if (age >= 1.0f) {
                it.remove();
                continue;
            }
            int alpha = (int) ((1.0f - age) * 220);
            buffer.vertex(mat, (float) (p.pos.x - camPos.x), (float) (p.pos.y - camPos.y), (float) (p.pos.z - camPos.z))
                  .color(r, g, b, alpha);
        }
    }

    private record TrailPoint(Vec3d pos, long time) {}
}
