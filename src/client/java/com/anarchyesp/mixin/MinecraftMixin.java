package com.anarchyesp.mixin;

import com.anarchyesp.freecam.FreeCamController;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void anarchyesp$cancelAttack(CallbackInfoReturnable<Boolean> cir) {
        if (FreeCamController.isEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void anarchyesp$cancelUseItem(CallbackInfo ci) {
        if (FreeCamController.isEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void anarchyesp$cancelContinueAttack(boolean leftClick, CallbackInfo ci) {
        if (FreeCamController.isEnabled()) {
            ci.cancel();
        }
    }
}
