package com.anarchyesp.config;

public final class EspConfig {
    public static boolean storageEspEnabled = true;
    public static boolean playerEspEnabled = true;
    public static boolean oreEspEnabled = false;
    public static boolean freeCamEnabled = false;

    // Hệ số tốc độ FreeCam (chỉnh bằng con lăn chuột khi đang bật FreeCam)
    public static double freeCamSpeed = 1.0;

    // Bán kính tính theo chunk cho Storage ESP và Ore ESP
    public static int storageChunkRadius = 8;
    public static int oreChunkRadius = 3; // 3 chunk (~48 block) để giữ FPS mượt

    // Màu sắc RGBA (0.0f -> 1.0f)
    public static final float[] COLOR_CHEST         = {1.00f, 0.80f, 0.15f, 0.35f};
    public static final float[] COLOR_TRAPPED_CHEST = {1.00f, 0.30f, 0.10f, 0.40f};
    public static final float[] COLOR_ENDER_CHEST   = {0.65f, 0.20f, 1.00f, 0.40f};
    public static final float[] COLOR_SHULKER       = {1.00f, 0.25f, 0.75f, 0.45f};
    public static final float[] COLOR_BARREL        = {0.75f, 0.50f, 0.25f, 0.30f};

    public static final float[] COLOR_PLAYER        = {1.00f, 0.12f, 0.12f, 0.38f};
    public static final float[] COLOR_SELF_FREECAM  = {0.20f, 1.00f, 0.90f, 0.35f};

    public static final float[] COLOR_DIAMOND       = {0.15f, 0.90f, 1.00f, 0.38f};
    public static final float[] COLOR_DEBRIS        = {0.85f, 0.10f, 0.25f, 0.50f};
    public static final float[] COLOR_EMERALD       = {0.15f, 0.95f, 0.35f, 0.38f};
    public static final float[] COLOR_GOLD          = {1.00f, 0.85f, 0.10f, 0.32f};

    private EspConfig() {}
}
