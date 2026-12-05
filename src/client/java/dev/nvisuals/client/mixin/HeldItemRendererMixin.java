package dev.nvisuals.client.mixin;

import dev.nvisuals.client.module.ModuleManager;
import dev.nvisuals.client.module.impl.HandAnimationsModule;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderItem(
            AbstractClientPlayerEntity player, float tickDelta, float pitch,
            Hand hand, float swingProgress, ItemStack item,
            float equipProgress, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci
    ) {
        HandAnimationsModule mod = ModuleManager.get(HandAnimationsModule.class);
        if (mod == null || !mod.isEnabled() || item.isEmpty()) return;

        boolean isMain = (hand == Hand.MAIN_HAND);
        if (isMain) {
            matrices.translate(mod.mainX.getFloat(), mod.mainY.getFloat(), mod.mainZ.getFloat());
        } else {
            matrices.translate(mod.offX.getFloat(), mod.offY.getFloat(), 0.0f);
        }

        float scale = mod.itemScale.getFloat();
        matrices.scale(scale, scale, scale);

        if (isMain && swingProgress > 0.0f) {
            float sin = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
            String style = mod.swingStyle.getValue();

            switch (style) {
                case "Spin" -> matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(swingProgress * 360.0f));
                case "Smooth" -> {
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(sin * 45.0f));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-sin * 55.0f));
                }
                case "Block 1.7" -> {
                    matrices.translate(-0.12f, 0.05f, 0.0f);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(35.0f));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-75.0f + sin * 30.0f));
                }
                case "Bonk" -> {
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-sin * 95.0f));
                }
                case "Slash" -> {
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-sin * 60.0f));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-sin * 40.0f));
                }
            }
        }
    }
}
