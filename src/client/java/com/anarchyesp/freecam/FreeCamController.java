package com.anarchyesp.freecam;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.config.Lang;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

public final class FreeCamController {

    private static final double BASE_BLOCKS_PER_TICK = 0.6;
    private static final double SPRINT_MULTIPLIER = 2.0;
    private static final double MIN_SPEED = 0.1;
    private static final double MAX_SPEED = 5.0;

    private static double prevX;
    private static double prevY;
    private static double prevZ;
    private static double x;
    private static double y;
    private static double z;
    private static float yaw;
    private static float pitch;
    private static boolean savedSmartCull = true;

    private FreeCamController() {}

    public static boolean isEnabled() {
        return EspConfig.freeCamEnabled;
    }

    public static void toggle(Minecraft mc) {
        if (EspConfig.freeCamEnabled) {
            disable(mc);
        } else {
            enable(mc);
        }
    }

    public static void enable(Minecraft mc) {
        if (mc == null || mc.player == null || mc.level == null) {
            return;
        }
        Vec3 eyePos = mc.player.getEyePosition();
        x = prevX = eyePos.x;
        y = prevY = eyePos.y;
        z = prevZ = eyePos.z;
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        savedSmartCull = mc.smartCull;
        mc.smartCull = false;
        EspConfig.freeCamEnabled = true;
    }

    public static void disable(Minecraft mc) {
        if (EspConfig.freeCamEnabled && mc != null) {
            mc.smartCull = savedSmartCull;
        }
        EspConfig.freeCamEnabled = false;
    }

    public static void changeLookDirection(double yawDelta, double pitchDelta) {
        yaw += (float) (yawDelta * 0.15);
        pitch = Mth.clamp(pitch + (float) (pitchDelta * 0.15), -90.0f, 90.0f);
    }

    public static void adjustSpeed(Minecraft mc, double scrollDelta) {
        if (scrollDelta == 0.0) {
            return;
        }
        double step = scrollDelta > 0.0 ? 0.2 : -0.2;
        double updated = Math.round((EspConfig.freeCamSpeed + step) * 10.0) / 10.0;
        EspConfig.freeCamSpeed = Mth.clamp(updated, MIN_SPEED, MAX_SPEED);
        EspConfig.save();
        if (mc != null && mc.player != null) {
            String msg = String.format("§7[AnarchyESP] §f%s: §e%.1fx", Lang.t("msg.freecam_speed"), EspConfig.freeCamSpeed);
            mc.player.displayClientMessage(Component.literal(msg), true);
        }
    }

    public static void onClientTick(Minecraft mc) {
        if (!EspConfig.freeCamEnabled) {
            return;
        }
        if (mc.level == null || mc.player == null || mc.player.isDeadOrDying()) {
            disable(mc);
            return;
        }

        prevX = x;
        prevY = y;
        prevZ = z;

        if (mc.screen != null) {
            return;
        }

        double forward = (mc.options.keyUp.isDown() ? 1.0 : 0.0) - (mc.options.keyDown.isDown() ? 1.0 : 0.0);
        double strafe = (mc.options.keyLeft.isDown() ? 1.0 : 0.0) - (mc.options.keyRight.isDown() ? 1.0 : 0.0);
        double vertical = (mc.options.keyJump.isDown() ? 1.0 : 0.0) - (mc.options.keyShift.isDown() ? 1.0 : 0.0);

        double horizLen = Math.hypot(forward, strafe);
        if (horizLen > 1.0) {
            forward /= horizLen;
            strafe /= horizLen;
        }

        double speed = BASE_BLOCKS_PER_TICK * EspConfig.freeCamSpeed;
        if (mc.options.keySprint.isDown()) {
            speed *= SPRINT_MULTIPLIER;
        }

        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        x += (-sin * forward + cos * strafe) * speed;
        y += vertical * speed;
        z += (cos * forward + sin * strafe) * speed;
    }

    public static Vec3 getLerpedPosition(float partialTick) {
        return new Vec3(
                Mth.lerp(partialTick, prevX, x),
                Mth.lerp(partialTick, prevY, y),
                Mth.lerp(partialTick, prevZ, z)
        );
    }

    public static Vec3 getLookVector() {
        float f = pitch * ((float) Math.PI / 180.0f);
        float g = -yaw * ((float) Math.PI / 180.0f);
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3(i * j, -k, h * j);
    }

    public static float getYaw() {
        return yaw;
    }

    public static float getPitch() {
        return pitch;
    }

    public static ChunkPos getAnchorChunk(BlockPos fallbackPlayerPos) {
        if (EspConfig.freeCamEnabled) {
            return new ChunkPos(BlockPos.containing(x, y, z));
        }
        return new ChunkPos(fallbackPlayerPos);
    }
}
