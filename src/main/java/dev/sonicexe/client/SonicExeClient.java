package dev.sonicexe.client;

import dev.sonicexe.ModEntities;
import dev.sonicexe.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class SonicExeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(SonicExeModel.LAYER, SonicExeModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.SONIC_EXE, SonicExeRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(CrystalSpikeModel.LAYER, CrystalSpikeModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.CRYSTAL_SPIKE, CrystalSpikeRenderer::new);

        ParticleFactoryRegistry pf = ParticleFactoryRegistry.getInstance();
        pf.register(ModParticles.XENO_SPARK, sp -> new XenoParticle.Factory(sp, XenoParticle.SPARK));
        pf.register(ModParticles.XENO_SHARD, sp -> new XenoParticle.Factory(sp, XenoParticle.SHARD));
        pf.register(ModParticles.XENO_SMOKE, sp -> new XenoParticle.Factory(sp, XenoParticle.SMOKE));
        pf.register(ModParticles.XENO_FIRE, sp -> new XenoParticle.Factory(sp, XenoParticle.FIRE));
        pf.register(ModParticles.XENO_GHOST, sp -> new XenoParticle.Factory(sp, XenoParticle.GHOST));
        pf.register(ModParticles.XENO_RING, sp -> new XenoParticle.Factory(sp, XenoParticle.RING));
        pf.register(ModParticles.XENO_WAVE, sp -> new XenoParticle.Factory(sp, XenoParticle.WAVE));

        RageHud.register();
        RadarScreen.register();
    }
}
