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
import java.util.Random;

public class WorldParticlesModule extends VisualModule {
    public final NumberSetting count = new NumberSetting("Плотность", 40, 10, 120, 5);
    private final List<Particle3D> particles = new ArrayList<>();
    private final Random random = new Random();

    public WorldParticlesModule() {
        super("WorldParticles", Category.WORLD, true);
        addSettings(count);
    }

    public void onTick(ClientPlayerEntity player) {
        if (!isEnabled()) {
            particles.clear();
            return;
        }
        while (particles.size() < count.getInt()) {
            double rx = player.getX() + (random.nextDouble() - 0.5) * 18.0;
            double ry = player.getY() + random.nextDouble() * 6.0;
            double rz = player.getZ() + (random.nextDouble() - 0.5) * 18.0;
            particles.add(new Particle3D(new Vec3d(rx, ry, rz), System.currentTimeMillis(), 2000 + random.nextInt(2500)));
        }
    }

    public void render(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d camPos) {
        if (!isEnabled() || particles.isEmpty()) return;

        long now = System.currentTimeMillis();
        int accent = ThemeModule.INSTANCE.getAccentColor(3);
        int r = (accent >> 16) & 0xFF, g = (accent >> 8) & 0xFF, b = accent & 0xFF;

        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getDebugLineStrip(2.0));
        Matrix4f mat = matrices.peek().getPositionMatrix();

        Iterator<Particle3D> it = particles.iterator();
        while (it.hasNext()) {
            Particle3D p = it.next();
            float life = (now - p.spawnTime) / (float) p.duration;
            if (life >= 1.0f) {
                it.remove();
                continue;
            }
            float floatY = (float) Math.sin(life * Math.PI * 2.0) * 0.25f;
            int alpha = (int) (Math.sin(life * Math.PI) * 200);
            float px = (float) (p.pos.x - camPos.x);
            float py = (float) (p.pos.y + floatY - camPos.y);
            float pz = (float) (p.pos.z - camPos.z);

            buffer.vertex(mat, px, py, pz).color(r, g, b, alpha);
            buffer.vertex(mat, px, py + 0.06f, pz).color(r, g, b, alpha);
        }
    }

    private record Particle3D(Vec3d pos, long spawnTime, int duration) {}
}
