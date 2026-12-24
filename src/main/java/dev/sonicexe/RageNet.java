package dev.sonicexe;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** Пакет состояния ярости: сервер -> клиент (для HUD). */
public final class RageNet {
    private RageNet() {}

    public static final Identifier ID = new Identifier(SonicExeMod.MOD_ID, "rage_state");

    public static void send(ServerPlayerEntity p, boolean active, int remaining, int total, String qTitle, String qHint,
                            int qLeft, int qTotal, int streak, int fails, int resultSeq, int result) {
        PacketByteBuf b = PacketByteBufs.create();
        b.writeBoolean(active);
        b.writeVarInt(Math.max(0, remaining));
        b.writeVarInt(Math.max(1, total));
        b.writeString(qTitle == null ? "" : qTitle);
        b.writeString(qHint == null ? "" : qHint);
        b.writeVarInt(Math.max(0, qLeft));
        b.writeVarInt(Math.max(1, qTotal));
        b.writeVarInt(streak);
        b.writeVarInt(fails);
        b.writeVarInt(resultSeq);
        b.writeVarInt(result);
        ServerPlayNetworking.send(p, ID, b);
    }
}
