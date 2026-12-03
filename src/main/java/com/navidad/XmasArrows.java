package com.navidad;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import org.joml.Vector3f;

/**
 * Flechas navideñas: dejan una estela roja y verde.
 * - Las del esqueleto hacen temblar un poco la pantalla del jugador al pegarle.
 * - Las del arco navideño (jugador) hacen +1 de daño y marcan al enemigo con brillo 5 s.
 */
public final class XmasArrows {
    private static final String TAG = "navidad_xmas";
    private static final String TAG_ARCO = "navidad_arco";
    private static final List<AbstractArrow> EN_VUELO = new ArrayList<>();
    private static final DustParticleOptions ROJO = new DustParticleOptions(new Vector3f(0.9f, 0.1f, 0.15f), 0.8f);
    private static final DustParticleOptions VERDE = new DustParticleOptions(new Vector3f(0.1f, 0.8f, 0.2f), 0.8f);

    private static boolean esArcoNavidad(AbstractArrow flecha) {
        ItemStack arma = flecha.getWeaponItem();
        if (arma == null) {
            return false;
        }
        CustomModelData datos = arma.get(DataComponents.CUSTOM_MODEL_DATA);
        return datos != null && datos.value() == 1;
    }

    public static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof AbstractArrow flecha) {
                if (flecha.getOwner() instanceof Skeleton) {
                    flecha.addTag(TAG);
                } else if (flecha.getOwner() instanceof Player && esArcoNavidad(flecha)
                        && !flecha.getTags().contains(TAG_ARCO)) {
                    flecha.addTag(TAG_ARCO);
                    flecha.setBaseDamage(flecha.getBaseDamage() + 1.0);
                }
                if (flecha.getTags().contains(TAG) || flecha.getTags().contains(TAG_ARCO)) {
                    EN_VUELO.add(flecha);
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<AbstractArrow> it = EN_VUELO.iterator();
            while (it.hasNext()) {
                AbstractArrow flecha = it.next();
                if (flecha.isRemoved()) {
                    it.remove();
                    continue;
                }
                if (flecha.level() instanceof ServerLevel nivel && flecha.getDeltaMovement().lengthSqr() > 0.01) {
                    nivel.sendParticles((flecha.tickCount % 2 == 0) ? ROJO : VERDE,
                            flecha.getX(), flecha.getY(), flecha.getZ(), 1, 0.04, 0.04, 0.04, 0.0);
                }
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (source.getDirectEntity() instanceof AbstractArrow flecha) {
                if (entity instanceof ServerPlayer jugador && flecha.getTags().contains(TAG)) {
                    ServerPlayNetworking.send(jugador, new ShakePayload(10, 1.3f));
                }
                if (flecha.getTags().contains(TAG_ARCO)) {
                    entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
                }
            }
            return true;
        });
    }

    private XmasArrows() {
    }
}
