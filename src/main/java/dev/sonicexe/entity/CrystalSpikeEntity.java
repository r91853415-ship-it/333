package dev.sonicexe.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.world.World;

/** Кристалл, который реально вырастает из земли (визуальная сущность; урон считает Xenophanes). */
public class CrystalSpikeEntity extends Entity {
    public static final int LIFE = 26;

    public CrystalSpikeEntity(EntityType<? extends CrystalSpikeEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    @Override protected void initDataTracker() { }
    @Override protected void readCustomDataFromNbt(NbtCompound nbt) { }
    @Override protected void writeCustomDataToNbt(NbtCompound nbt) { }
    @Override public boolean isAttackable() { return false; }

    @Override
    public void tick() {
        super.tick();
        if (!getWorld().isClient && age >= LIFE) discard();
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() { return new EntitySpawnS2CPacket(this); }
}
