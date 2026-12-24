package dev.sonicexe;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/** Собственные частицы Xenophanes (текстуры: assets/sonicexe/textures/particle). */
public final class ModParticles {
    private ModParticles() {}

    public static final DefaultParticleType XENO_SPARK = FabricParticleTypes.simple(true);   // искра-звезда
    public static final DefaultParticleType XENO_SHARD = FabricParticleTypes.simple(true);   // осколок кристалла
    public static final DefaultParticleType XENO_SMOKE = FabricParticleTypes.simple(true);   // тёмный дым
    public static final DefaultParticleType XENO_FIRE = FabricParticleTypes.simple(true);    // красный уголёк
    public static final DefaultParticleType XENO_GHOST = FabricParticleTypes.simple(true);   // красный послеобраз
    public static final DefaultParticleType XENO_RING = FabricParticleTypes.simple(true);    // плоское кольцо на земле
    public static final DefaultParticleType XENO_WAVE = FabricParticleTypes.simple(true);    // кольцо-волна лицом к камере

    private static void reg(String id, DefaultParticleType t) { Registry.register(Registries.PARTICLE_TYPE, new Identifier(SonicExeMod.MOD_ID, id), t); }

    public static void register() {
        reg("xeno_spark", XENO_SPARK); reg("xeno_shard", XENO_SHARD); reg("xeno_smoke", XENO_SMOKE); reg("xeno_fire", XENO_FIRE);
        reg("xeno_ghost", XENO_GHOST); reg("xeno_ring", XENO_RING); reg("xeno_wave", XENO_WAVE);
    }
}
