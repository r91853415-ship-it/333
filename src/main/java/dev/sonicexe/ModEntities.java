package dev.sonicexe;

import dev.sonicexe.entity.CrystalSpikeEntity;
import dev.sonicexe.entity.SonicExeEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<SonicExeEntity> SONIC_EXE = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(SonicExeMod.MOD_ID, "sonic_exe"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, SonicExeEntity::new)
                    .dimensions(EntityDimensions.fixed(0.65f, 2.4f))
                    .trackRangeBlocks(128)
                    .fireImmune()
                    .build());

    public static final EntityType<CrystalSpikeEntity> CRYSTAL_SPIKE = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(SonicExeMod.MOD_ID, "crystal_spike"),
            FabricEntityTypeBuilder.<CrystalSpikeEntity>create(SpawnGroup.MISC, CrystalSpikeEntity::new)
                    .dimensions(EntityDimensions.fixed(0.8f, 1.6f))
                    .trackRangeBlocks(64)
                    .trackedUpdateRate(10)
                    .fireImmune()
                    .build());

    public static void register() {
        FabricDefaultAttributeRegistry.register(SONIC_EXE, SonicExeEntity.createAttributes());
    }
}
