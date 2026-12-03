package com.navidad;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

/**
 * Poderes de las herramientas navideñas (suaves, para no pasarse):
 * pico = Prisa I, pala = Velocidad I, azada = Suerte I (mientras la llevas en la mano);
 * espada = 25 % de curarte medio corazón al golpear; hacha = 20 % de debilitar al enemigo 5 s.
 */
public final class Habilidades {
    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) {
                return;
            }
            for (ServerPlayer jugador : server.getPlayerList().getPlayers()) {
                ItemStack mano = jugador.getMainHandItem();
                if (mano.is(ModItems.PICO)) {
                    jugador.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 60, 0, true, false, true));
                } else if (mano.is(ModItems.PALA)) {
                    jugador.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false, true));
                } else if (mano.is(ModItems.AZADA)) {
                    jugador.addEffect(new MobEffectInstance(MobEffects.LUCK, 60, 0, true, false, true));
                }
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (amount > 0 && source.getEntity() instanceof ServerPlayer jugador) {
                ItemStack mano = jugador.getMainHandItem();
                if (mano.is(ModItems.ESPADA) && jugador.getRandom().nextFloat() < 0.25f) {
                    jugador.heal(1.0f);
                } else if (mano.is(ModItems.HACHA) && jugador.getRandom().nextFloat() < 0.20f) {
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                }
            }
            return true;
        });
    }

    private Habilidades() {
    }
}
