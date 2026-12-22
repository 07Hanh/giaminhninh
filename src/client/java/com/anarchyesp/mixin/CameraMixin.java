package com.anarchyesp.mixin;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.freecam.FreeCamController;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Inject(method = "setup", at = @At("TAIL"))
    private void anarchyesp$applyFreeCam(CallbackInfo ci) {
        if (!FreeCamController.isEnabled()) {
            return;
        }
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 pos = FreeCamController.getLerpedPosition(partialTick);
        this.detached = true;
        this.setRotation(FreeCamController.getYaw(), FreeCamController.getPitch());
        this.setPosition(pos.x, pos.y, pos.z);
    }

    @Inject(method = "getFluidInCamera", at = @At("HEAD"), cancellable = true, require = 0)
    private void anarchyesp$disableFluidOverlay(CallbackInfoReturnable<FogType> cir) {
        if (FreeCamController.isEnabled() || EspConfig.noOverlayEnabled) {
            cir.setReturnValue(FogType.NONE);
        }
    }
}
