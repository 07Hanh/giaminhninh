package com.anarchyesp.mixin;

import com.anarchyesp.freecam.FreeCamController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void anarchyesp$adjustFreeCamSpeed(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (FreeCamController.isEnabled() && this.minecraft.screen == null) {
            FreeCamController.adjustSpeed(this.minecraft, yOffset);
            ci.cancel();
        }
    }
}
