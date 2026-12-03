package com.navidad;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

/** Animación al golpear: una espiral rojo y blanco (como un bastón de caramelo) sube por el objetivo. */
public final class SwordSpiral {
    private static final int DURACION = 10; // ticks (0,5 s)
    private static final int MAXIMO = 48;
    private static final DustParticleOptions ROJO = new DustParticleOptions(new Vector3f(0.9f, 0.1f, 0.15f), 0.9f);
    private static final DustParticleOptions BLANCO = new DustParticleOptions(new Vector3f(1.0f, 1.0f, 1.0f), 0.9f);

    private static final class Efecto {
        final ServerLevel nivel;
        final LivingEntity objetivo;
        int tick = 0;

        Efecto(ServerLevel nivel, LivingEntity objetivo) {
            this.nivel = nivel;
            this.objetivo = objetivo;
        }
    }

    private static final List<Efecto> ACTIVOS = new ArrayList<>();

    public static void start(ServerLevel nivel, LivingEntity objetivo) {
        if (ACTIVOS.size() < MAXIMO) {
            ACTIVOS.add(new Efecto(nivel, objetivo));
        }
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> tick());
    }

    private static void tick() {
        Iterator<Efecto> it = ACTIVOS.iterator();
        while (it.hasNext()) {
            Efecto e = it.next();
            if (e.objetivo.isRemoved() || e.tick >= DURACION) {
                it.remove();
                continue;
            }
            double altura = e.objetivo.getBbHeight() * e.tick / DURACION;
            double radio = 0.5 + e.objetivo.getBbWidth() * 0.4;
            for (int k = 0; k < 2; k++) {
                double angulo = e.tick * 0.9 + k * Math.PI;
                e.nivel.sendParticles(k == 0 ? ROJO : BLANCO,
                        e.objetivo.getX() + Math.cos(angulo) * radio,
                        e.objetivo.getY() + altura,
                        e.objetivo.getZ() + Math.sin(angulo) * radio,
                        1, 0.0, 0.0, 0.0, 0.0);
            }
            e.tick++;
        }
    }

    private SwordSpiral() {
    }
}
