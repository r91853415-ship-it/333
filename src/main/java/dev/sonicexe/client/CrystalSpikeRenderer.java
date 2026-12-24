package dev.sonicexe.client;

import dev.sonicexe.SonicExeMod;
import dev.sonicexe.entity.CrystalSpikeEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class CrystalSpikeRenderer extends EntityRenderer<CrystalSpikeEntity> {
    private static final Identifier TEX = new Identifier(SonicExeMod.MOD_ID, "textures/entity/crystal_spike.png");
    private final CrystalSpikeModel model;

    public CrystalSpikeRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.model = new CrystalSpikeModel(ctx.getPart(CrystalSpikeModel.LAYER));
    }

    @Override
    public void render(CrystalSpikeEntity e, float yaw, float td, MatrixStack m, VertexConsumerProvider vcp, int light) {
        float t = e.age + td;
        float rise = Math.min(1f, t / 3.5f);                                   // быстро выстреливает из земли
        if (t > CrystalSpikeEntity.LIFE - 5) rise = Math.max(0f, (CrystalSpikeEntity.LIFE - t) / 5f);   // потом уходит обратно
        m.push();
        m.scale(1f, rise * 1.05f, 1f);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((e.getId() * 47) % 360));
        m.scale(-1f, -1f, 1f);
        m.translate(0f, -1.501f, 0f);
        VertexConsumer vc = vcp.getBuffer(model.getLayer(TEX));
        model.render(m, vc, 0xF000F0, OverlayTexture.DEFAULT_UV, 1f, 1f, 1f, 1f);
        m.pop();
        super.render(e, yaw, td, m, vcp, light);
    }

    @Override
    public Identifier getTexture(CrystalSpikeEntity e) { return TEX; }
}
