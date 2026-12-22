package com.anarchyesp.mixin;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.freecam.FreeCamController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {

    @Inject(method = "tick", at = @At("TAIL"))
    private void anarchyesp$overrideMovementInput(CallbackInfo ci) {
        if (FreeCamController.isEnabled()) {
            this.keyPresses = Input.EMPTY;
            this.moveVector = Vec2.ZERO;
            return;
        }
        if (EspConfig.autoWalkEnabled && Minecraft.getInstance().screen == null) {
            Input cur = this.keyPresses;
            if (!cur.backward()) {
                this.keyPresses = new Input(true, false, cur.left(), cur.right(), cur.jump(), cur.shift(), cur.sprint());
                float strafe = (cur.left() ? 1.0f : 0.0f) - (cur.right() ? 1.0f : 0.0f);
                this.moveVector = new Vec2(strafe, 1.0f);
            }
        }
    }
}
