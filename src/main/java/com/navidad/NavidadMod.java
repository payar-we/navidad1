package com.navidad;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class NavidadMod implements ModInitializer {
    public static final String MOD_ID = "navidad";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(ShakePayload.TYPE, ShakePayload.CODEC);
        ModSounds.init();
        ModItems.init();
        SwordSpiral.init();
        XmasArrows.init();
        Habilidades.init();
        MobsNavidad.init();
    }
}
