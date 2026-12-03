package com.navidad;

import com.navidad.mixin.MobAccessor;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Zombie, esqueleto y creeper navideños: el doble de vida; el zombie lleva el hacha navideña,
 * el esqueleto el arco navideño (un poco más rápido, pero dispara más lento) y el creeper,
 * al explotar, deja mareo y la pantalla temblando 4 segundos.
 */
public final class MobsNavidad {
    private static final ResourceLocation VIDA_ID = ResourceLocation.fromNamespaceAndPath(NavidadMod.MOD_ID, "vida_doble");
    private static final ResourceLocation VELOCIDAD_ID = ResourceLocation.fromNamespaceAndPath(NavidadMod.MOD_ID, "esqueleto_veloz");
    private static final String TAG_INICIO = "navidad_init";
    private static final float LENTITUD_DISPARO = 1.5f; // 1,5 veces más tiempo entre flechas

    public static void init() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            EntityType<?> tipo = entity.getType();
            if (!(entity instanceof Mob mob)) {
                return;
            }
            if (tipo != EntityType.ZOMBIE && tipo != EntityType.SKELETON && tipo != EntityType.CREEPER) {
                return;
            }
            doblarVida(mob);
            if (!mob.getTags().contains(TAG_INICIO)) {
                mob.addTag(TAG_INICIO);
                if (tipo == EntityType.ZOMBIE) {
                    ItemStack hacha = new ItemStack(ModItems.HACHA);
                    hacha.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY); // solo de adorno
                    mob.setItemSlot(EquipmentSlot.MAINHAND, hacha);
                    mob.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
                } else if (tipo == EntityType.SKELETON) {
                    ItemStack arco = new ItemStack(Items.BOW);
                    arco.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(1));
                    mob.setItemSlot(EquipmentSlot.MAINHAND, arco);
                    mob.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
                }
            }
            if (mob instanceof Skeleton esqueleto) {
                ajustarEsqueleto(esqueleto);
            }
        });

        // El creeper explota: mareo + temblor 4 segundos a los jugadores cercanos
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
            if (entity.getType() == EntityType.CREEPER
                    && entity.getRemovalReason() == Entity.RemovalReason.DISCARDED
                    && entity instanceof LivingEntity vivo && vivo.getHealth() > 0) {
                for (ServerPlayer jugador : world.getPlayers(j -> j.distanceToSqr(entity) < 81.0)) {
                    jugador.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0));
                    ServerPlayNetworking.send(jugador, new ShakePayload(80, 2.2f));
                }
            }
        });
    }

    private static void doblarVida(Mob mob) {
        AttributeInstance vida = mob.getAttribute(Attributes.MAX_HEALTH);
        if (vida != null && !vida.hasModifier(VIDA_ID)) {
            vida.addPermanentModifier(new AttributeModifier(VIDA_ID, 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            mob.setHealth(mob.getMaxHealth());
        }
    }

    private static void ajustarEsqueleto(Skeleton esqueleto) {
        AttributeInstance velocidad = esqueleto.getAttribute(Attributes.MOVEMENT_SPEED);
        if (velocidad != null && !velocidad.hasModifier(VELOCIDAD_ID)) {
            velocidad.addPermanentModifier(new AttributeModifier(VELOCIDAD_ID, 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        int base = esqueleto.level().getDifficulty() == Difficulty.HARD ? 20 : 40;
        try {
            for (WrappedGoal objetivo : ((MobAccessor) esqueleto).navidad$getGoalSelector().getAvailableGoals()) {
                if (objetivo.getGoal() instanceof RangedBowAttackGoal<?> arco) {
                    arco.setMinAttackInterval((int) (base * LENTITUD_DISPARO));
                }
            }
        } catch (ClassCastException ignorado) {
            // si el accesor no se aplicó, el esqueleto simplemente dispara a su ritmo normal
        }
    }

    private MobsNavidad() {
    }
}
