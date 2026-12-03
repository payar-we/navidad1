package com.navidad;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Escudo que nunca se rompe (no tiene durabilidad). Al usarlo (clic derecho) empuja a los
 * mobs cercanos y suena un villancico. El empuje tiene 20 s de enfriamiento; bloquear
 * ataques siempre funciona.
 */
public class RegaloShieldItem extends ShieldItem {
    private static final long COOLDOWN_TICKS = 20L * 20L; // 20 segundos
    private static final double RADIO = 4.5;
    private static final double FUERZA = 1.6;
    private static final Map<UUID, Long> ULTIMO_EMPUJE = new HashMap<>();

    public RegaloShieldItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            long ahora = level.getGameTime();
            Long ultimo = ULTIMO_EMPUJE.get(player.getUUID());
            if (ultimo == null || ahora < ultimo || ahora - ultimo >= COOLDOWN_TICKS) {
                ULTIMO_EMPUJE.put(player.getUUID(), ahora);
                empujar(level, player);
            } else {
                long faltan = (COOLDOWN_TICKS - (ahora - ultimo) + 19) / 20;
                player.displayClientMessage(Component.literal("\u2744 Escudo recargando: " + faltan + " s"), true);
            }
        }
        return super.use(level, player, hand);
    }

    private static void empujar(Level level, Player player) {
        AABB area = player.getBoundingBox().inflate(RADIO);
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, area,
                m -> m.isAlive() && m.distanceToSqr(player) <= RADIO * RADIO
                        && !(m instanceof TamableAnimal t && t.isTame()));
        for (Mob mob : mobs) {
            double dx = player.getX() - mob.getX();
            double dz = player.getZ() - mob.getZ();
            if (dx == 0.0 && dz == 0.0) {
                dx = 0.01;
            }
            mob.knockback(FUERZA, dx, dz);
            mob.push(0.0, 0.3, 0.0);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.ESCUDO_JINGLE, SoundSource.PLAYERS, 1.0f, 1.0f);
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0, player.getZ(),
                    24, 1.5, 0.6, 1.5, 0.02);
        }
    }
}
