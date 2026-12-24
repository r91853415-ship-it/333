package dev.sonicexe;

import dev.sonicexe.entity.SonicExeEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Радар Тейлза (многоразовый): ПКМ открывает экран радара, сервер несколько секунд присылает положение Xenophanes. */
public final class RadarSystem {
    private RadarSystem() {}

    public static final int DURATION = 20 * 12;     // сколько работает экран
    public static final int COOLDOWN = 20 * 35;     // перезарядка предмета
    public static final Identifier OPEN = new Identifier(SonicExeMod.MOD_ID, "radar_open");
    public static final Identifier DATA = new Identifier(SonicExeMod.MOD_ID, "radar_data");
    private static final Map<UUID, Integer> ACTIVE = new HashMap<>();     // игрок -> возраст, когда радар отключится

    public static void init() { ServerTickEvents.END_SERVER_TICK.register(RadarSystem::tick); }

    public static void open(ServerPlayerEntity p) {
        ACTIVE.put(p.getUuid(), p.age + DURATION);
        PacketByteBuf b = PacketByteBufs.create();
        b.writeVarInt(DURATION);
        ServerPlayNetworking.send(p, OPEN, b);
        p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BIT.value(), SoundCategory.PLAYERS, 1f, 0.6f);
        sendData(p);
    }

    private static void sendData(ServerPlayerEntity p) {
        SonicExeEntity e = SonicExeEntity.nearestTo(p.getServerWorld(), p.getPos());
        boolean present = e != null && e.isAlive() && e.distanceTo(p) <= 200;
        PacketByteBuf b = PacketByteBufs.create();
        b.writeBoolean(present);
        if (present) {
            b.writeFloat((float) (e.getX() - p.getX()));
            b.writeFloat((float) (e.getY() - p.getY()));
            b.writeFloat((float) (e.getZ() - p.getZ()));
        }
        ServerPlayNetworking.send(p, DATA, b);
    }

    private static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) return;
        Iterator<Map.Entry<UUID, Integer>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> en = it.next();
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(en.getKey());
            if (p == null || !p.isAlive() || p.age >= en.getValue()) { it.remove(); continue; }
            if (p.age % 4 == 0) sendData(p);
        }
    }
}
