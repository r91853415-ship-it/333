package dev.sonicexe;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Хвосты Тейлза: настоящий управляемый полёт (как в творческом режиме), но с запасом сил.
 * ПКМ с предметом -- взлететь/приземлиться. Запас 20 с, восстанавливается на земле (~10 с до полного).
 */
public final class TailsFlight {
    private TailsFlight() {}

    public static final int MAX = 20 * 20;
    private static final Map<UUID, int[]> STATE = new HashMap<>();     // [0] энергия, [1] 1 = летит, [2] возраст на старте

    public static void init() { ServerTickEvents.END_SERVER_TICK.register(TailsFlight::tick); }

    private static int[] st(UUID id) { return STATE.computeIfAbsent(id, k -> new int[]{MAX, 0, 0}); }

    public static void toggle(ServerPlayerEntity p) {
        int[] s = st(p.getUuid());
        if (s[1] == 1) { stop(p, s, false); return; }
        if (s[0] < 40) { p.sendMessage(Text.literal("\u00a77Хвосты ещё отдыхают..."), true); return; }
        s[1] = 1;
        s[2] = p.age;
        p.getAbilities().allowFlying = true;
        p.getAbilities().flying = true;
        p.getAbilities().setFlySpeed(0.07f);
        p.sendAbilitiesUpdate();
        p.addVelocity(0, 0.45, 0);
        p.velocityModified = true;
        p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.PLAYERS, 1f, 1.6f);
    }

    private static void stop(ServerPlayerEntity p, int[] s, boolean exhausted) {
        s[1] = 0;
        if (!p.isCreative() && !p.isSpectator()) { p.getAbilities().allowFlying = false; p.getAbilities().flying = false; }
        p.getAbilities().setFlySpeed(0.05f);
        p.sendAbilitiesUpdate();
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 80, 0, false, false));
        if (exhausted) p.sendMessage(Text.literal("\u00a7cХвосты устали!"), true);
    }

    private static String bar(int energy) {
        int on = Math.max(0, Math.min(20, energy * 20 / MAX));
        return "\u00a7e" + "\u258E".repeat(on) + "\u00a78" + "\u258E".repeat(20 - on);
    }

    private static void tick(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            int[] s = st(p.getUuid());
            if (s[1] == 1) {
                if (!p.isAlive() || p.isSpectator()) { s[1] = 0; continue; }
                if (!p.getAbilities().flying && p.age - s[2] > 10) { stop(p, s, false); continue; }   // игрок сам выключил полёт
                if (--s[0] <= 0) { s[0] = 0; stop(p, s, true); continue; }
                if (p.age % 2 == 0 && p.getWorld() instanceof ServerWorld sw)
                    sw.spawnParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.3, p.getZ(), 2, 0.25, 0.05, 0.25, 0.01);
                if (p.age % 4 == 0) p.sendMessage(Text.literal("\u00a76\u2708 \u00a7f" + String.format("%.1f", s[0] / 20f) + " с  " + bar(s[0])), true);
            } else if (s[0] < MAX) {
                if (p.isOnGround()) s[0] = Math.min(MAX, s[0] + 2);
                if (p.age % 10 == 0 && Loot.tagOf(p.getMainHandStack()).equals("wings"))
                    p.sendMessage(Text.literal("\u00a77Хвосты: зарядка " + (s[0] * 100 / MAX) + "%  " + bar(s[0])), true);
            }
        }
    }
}
