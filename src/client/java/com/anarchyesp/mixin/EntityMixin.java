package com.anarchyesp.mixin;

import com.anarchyesp.freecam.FreeCamController;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void anarchyesp$redirectTurnToFreeCam(double yawDelta, double pitchDelta, CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer && FreeCamController.isEnabled()) {
            FreeCamController.changeLookDirection(yawDelta, pitchDelta);
            ci.cancel();
        }
    }
}
