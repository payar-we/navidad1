package com.navidad;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import org.joml.Vector3f;

/**
 * Espada de 14 de ataque. Cada golpe suelta unos brillitos de regalo (rojo y verde), hace una espiral de caramelo y,
 * con poca probabilidad, congela al objetivo 2 segundos.
 */
public class CaramelSwordItem extends SwordItem {
    private static final float PROBABILIDAD_CONGELAR = 0.15f; // 15 %
    private static final int TICKS_CONGELADO = 40;            // 2 segundos

    private static final DustParticleOptions ROJO = new DustParticleOptions(new Vector3f(0.9f, 0.1f, 0.15f), 1.0f);
    private static final DustParticleOptions VERDE = new DustParticleOptions(new Vector3f(0.1f, 0.8f, 0.2f), 1.0f);

    public CaramelSwordItem(Properties properties) {
        super(Tiers.DIAMOND, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean resultado = super.hurtEnemy(stack, target, attacker);
        if (attacker.level() instanceof ServerLevel level) {
            brillitos(level, target);
            SwordSpiral.start(level, target);
            if (attacker.getRandom().nextFloat() < PROBABILIDAD_CONGELAR) {
                congelar(level, target);
            }
        }
        return resultado;
    }

    private static void brillitos(ServerLevel level, LivingEntity objetivo) {
        double x = objetivo.getX();
        double y = objetivo.getY(0.6);
        double z = objetivo.getZ();
        level.sendParticles(ROJO, x, y, z, 3, 0.3, 0.3, 0.3, 0.02);
        level.sendParticles(VERDE, x, y, z, 3, 0.3, 0.3, 0.3, 0.02);
        level.sendParticles(ParticleTypes.FIREWORK, x, y, z, 2, 0.25, 0.25, 0.25, 0.02);
        level.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.4f, 1.6f);
    }

    private static void congelar(ServerLevel level, LivingEntity objetivo) {
        objetivo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, TICKS_CONGELADO, 6, false, false));
        objetivo.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, TICKS_CONGELADO, 9, false, false));
        objetivo.setTicksFrozen(Math.max(objetivo.getTicksFrozen(), 80));
        level.sendParticles(ParticleTypes.SNOWFLAKE, objetivo.getX(), objetivo.getY(0.5), objetivo.getZ(),
                20, 0.4, 0.5, 0.4, 0.03);
        level.playSound(null, objetivo.getX(), objetivo.getY(), objetivo.getZ(),
                SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.0f, 1.0f);
    }
}
