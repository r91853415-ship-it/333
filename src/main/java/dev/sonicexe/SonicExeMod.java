package dev.sonicexe;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;

public class SonicExeMod implements ModInitializer {
    public static final String MOD_ID = "sonicexe";

    @Override
    public void onInitialize() {
        ModParticles.register();
        ModItems.register();
        ModSounds.register();
        Voice.register();
        ModEntities.register();
        Artifacts.init();
        TailsFlight.init();
        RadarSystem.init();
        SonicDirector.init();

        // Кольцо Жизни (своё): держи в руке -- спасает от смерти, как тотем бессмертия
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayerEntity p)) return true;
            ItemStack t = ItemStack.EMPTY;
            for (Hand h : Hand.values()) {
                ItemStack st = p.getStackInHand(h);
                if (st.isOf(ModItems.TOTEM)) { t = st; break; }
            }
            if (t.isEmpty()) return true;
            t.decrement(1);
            p.setHealth(1.0f);
            p.clearStatusEffects();
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
            p.getWorld().sendEntityStatus(p, (byte) 35);
            return false;
        });
    }
}
