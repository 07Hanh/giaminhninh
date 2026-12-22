package com.anarchyesp.mixin;

import com.anarchyesp.config.EspConfig;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Unique
    private static MobEffectInstance anarchyesp$nightVisionDummy;

    @Unique
    private static MobEffectInstance anarchyesp$getDummyNightVision() {
        if (anarchyesp$nightVisionDummy == null) {
            anarchyesp$nightVisionDummy = new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, true, false, false);
        }
        return anarchyesp$nightVisionDummy;
    }

    @Inject(method = "hasEffect", at = @At("HEAD"), cancellable = true)
    private void anarchyesp$fullBrightHasEffect(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LocalPlayer && EspConfig.fullBrightEnabled && MobEffects.NIGHT_VISION.equals(effect)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getEffect", at = @At("RETURN"), cancellable = true)
    private void anarchyesp$fullBrightGetEffect(Holder<MobEffect> effect, CallbackInfoReturnable<MobEffectInstance> cir) {
        if ((Object) this instanceof LocalPlayer
                && EspConfig.fullBrightEnabled
                && MobEffects.NIGHT_VISION.equals(effect)
                && cir.getReturnValue() == null) {
            cir.setReturnValue(anarchyesp$getDummyNightVision());
        }
    }
}
