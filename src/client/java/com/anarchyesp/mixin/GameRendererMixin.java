package com.anarchyesp.mixin;

import com.anarchyesp.config.EspConfig;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void anarchyesp$applyZoomFov(CallbackInfoReturnable<Float> cir) {
        if (EspConfig.zoomEnabled) {
            cir.setReturnValue(Math.min(cir.getReturnValue(), (float) EspConfig.zoomFov));
        }
    }
}
