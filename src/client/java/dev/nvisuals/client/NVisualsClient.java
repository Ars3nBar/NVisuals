package dev.nvisuals.client;

import dev.nvisuals.client.config.ConfigManager;
import dev.nvisuals.client.module.ModuleManager;
import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.module.impl.JumpCirclesModule;
import dev.nvisuals.client.module.impl.TargetHudModule;
import dev.nvisuals.client.module.impl.TargetRingModule;
import dev.nvisuals.client.module.impl.TrailsModule;
import dev.nvisuals.client.module.impl.WorldParticlesModule;
import dev.nvisuals.client.ui.ClickGuiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class NVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "nvisuals";
    // Закодированный URL репозитория/API в Base64
    public static final String REPO_URL_B64 = "aHR0cHM6Ly9naXRodWIuY29tL252aXN1YWxzL252aXN1YWxzLWZhYnJpYw==";
    public static KeyBinding openGuiKey;

    public static String decodeB64(String b64) {
        return new String(Base64.getDecoder().decode(b64), StandardCharsets.UTF_8);
    }

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nvisuals.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.nvisuals"
        ));

        // Обработка нажатий клавиш и тиков
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (openGuiKey.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }

            // Проверка биндов модулей
            for (VisualModule mod : ModuleManager.getModules()) {
                if (mod.getKeyBind() != GLFW.GLFW_KEY_UNKNOWN && InputUtil.isKeyPressed(client.getWindow().getHandle(), mod.getKeyBind())) {
                    // Обработка одиночного нажатия по желанию
                }
            }

            TrailsModule trails = ModuleManager.get(TrailsModule.class);
            if (trails != null) trails.onTick(client.player);

            WorldParticlesModule wp = ModuleManager.get(WorldParticlesModule.class);
            if (wp != null) wp.onTick(client.player);
        });

        // Отслеживание ударов по сущностям для TargetHUD и TargetRing
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && entity instanceof LivingEntity target) {
                TargetHudModule thud = ModuleManager.get(TargetHudModule.class);
                if (thud != null) thud.setTarget(target);

                TargetRingModule tring = ModuleManager.get(TargetRingModule.class);
                if (tring != null) tring.setTarget(target);
            }
            return ActionResult.PASS;
        });

        // Рендер 3D-визуалов в мире
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            JumpCirclesModule circles = ModuleManager.get(JumpCirclesModule.class);
            if (circles != null) circles.render(context.matrixStack(), context.consumers(), context.camera().getPos());

            TargetRingModule ring = ModuleManager.get(TargetRingModule.class);
            if (ring != null) ring.render(context.matrixStack(), context.consumers(), context.camera().getPos(), context.tickCounter().getTickDelta(true));

            TrailsModule trails = ModuleManager.get(TrailsModule.class);
            if (trails != null) trails.render(context.matrixStack(), context.consumers(), context.camera().getPos());

            WorldParticlesModule wp = ModuleManager.get(WorldParticlesModule.class);
            if (wp != null) wp.render(context.matrixStack(), context.consumers(), context.camera().getPos());
        });
    }
}
