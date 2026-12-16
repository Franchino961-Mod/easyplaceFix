package org.uiop.easyplacefix;

import net.minecraft.client.MinecraftClient;

public final class LookAt {
    public static final LookAt East = new LookAt(-90f);
    public static final LookAt West = new LookAt(90f);
    public static final LookAt North = new LookAt(180f);
    public static final LookAt South = new LookAt(0f);
    public static final LookAt Down = new LookAt(90f);
    public static final LookAt Up = new LookAt(-90f);
    public static final LookAt Horizontal = new LookAt(0f);
    public static final LookAt GetNow = new LookAt(0f);
    public static final LookAt Fractionize = new LookAt(0f);

    private final float yawPitch;

    private LookAt(float yawPitch) {
        this.yawPitch = yawPitch;
    }

    public float Value() {
        return yawPitch;
    }

    public LookAt customize(float yawPitch) {
        return new LookAt(yawPitch);
    }

    public LookAt NowYaw() {
        return new LookAt(MinecraftClient.getInstance().player.getYaw());
    }

    public LookAt NowPitch() {
        return new LookAt(MinecraftClient.getInstance().player.getPitch());
    }
}
