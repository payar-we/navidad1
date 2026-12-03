package com.navidad.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/** Temblor suave de la cámara (mueve un poquito la mirada y la devuelve). */
public final class ScreenShake {
    private static int ticks;
    private static float strength;
    private static float lastYaw;
    private static float lastPitch;

    public static void start(int t, float s) {
        ticks = Math.max(ticks, t);
        strength = Math.max(strength, s);
    }

    public static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null) {
            ticks = 0;
            strength = 0;
            lastYaw = 0;
            lastPitch = 0;
            return;
        }
        // quitar el movimiento del tick anterior
        p.setYRot(p.getYRot() - lastYaw);
        p.setXRot(p.getXRot() - lastPitch);
        lastYaw = 0;
        lastPitch = 0;
        if (ticks > 0 && !mc.isPaused()) {
            float fade = Math.min(1.0f, ticks / 5.0f);
            lastYaw = (p.getRandom().nextFloat() - 0.5f) * 2.0f * strength * fade;
            lastPitch = (p.getRandom().nextFloat() - 0.5f) * 2.0f * strength * fade;
            p.setYRot(p.getYRot() + lastYaw);
            p.setXRot(Mth.clamp(p.getXRot() + lastPitch, -90.0f, 90.0f));
            ticks--;
            if (ticks == 0) {
                strength = 0;
            }
        }
    }

    private ScreenShake() {
    }
}
