package dev.nvisuals.client.mixin;

import dev.nvisuals.client.module.ModuleManager;
import dev.nvisuals.client.module.impl.JumpCirclesModule;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {
    @Inject(method = "jump", at = @At("HEAD"))
    private void onJump(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        JumpCirclesModule circles = ModuleManager.get(JumpCirclesModule.class);
        if (circles != null) {
            circles.addCircle(player.getPos());
        }
    }
}
