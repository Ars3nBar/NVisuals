package dev.nvisuals.client.mixin;

import dev.nvisuals.client.module.ModuleManager;
import dev.nvisuals.client.module.impl.HudModule;
import dev.nvisuals.client.module.impl.TargetHudModule;
import dev.nvisuals.client.render.AnimationUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        AnimationUtil.updateDelta();

        HudModule hud = ModuleManager.get(HudModule.class);
        if (hud != null) hud.render(context);

        TargetHudModule thud = ModuleManager.get(TargetHudModule.class);
        if (thud != null) thud.render(context, false);
    }
}
