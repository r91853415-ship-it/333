package dev.sonicexe.client;

import dev.sonicexe.SonicExeMod;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Модель кристального сростка: главный шип и четыре наклонных поменьше. */
public class CrystalSpikeModel extends Model {
    public static final EntityModelLayer LAYER = new EntityModelLayer(new Identifier(SonicExeMod.MOD_ID, "crystal_spike"), "main");
    private final ModelPart root;

    public CrystalSpikeModel(ModelPart root) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = root;
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot().addChild("root", ModelPartBuilder.create(), ModelTransform.pivot(0f, 24f, 0f));
        r.addChild("main", ModelPartBuilder.create().uv(0, 0).cuboid(-2f, -16f, -2f, 4f, 16f, 4f), ModelTransform.NONE);
        r.addChild("tip", ModelPartBuilder.create().uv(16, 0).cuboid(-1f, -22f, -1f, 2f, 6f, 2f), ModelTransform.NONE);
        r.addChild("a", ModelPartBuilder.create().uv(24, 0).cuboid(-1.5f, -11f, -1.5f, 3f, 11f, 3f), ModelTransform.of(3f, 0f, 0f, 0f, 0f, -0.45f));
        r.addChild("b", ModelPartBuilder.create().uv(36, 0).cuboid(-1.5f, -9f, -1.5f, 3f, 9f, 3f), ModelTransform.of(-3f, 0f, 1f, 0f, 0f, 0.5f));
        r.addChild("c", ModelPartBuilder.create().uv(48, 0).cuboid(-1f, -7f, -1f, 2f, 7f, 2f), ModelTransform.of(0f, 0f, 3f, 0.5f, 0f, 0f));
        r.addChild("d", ModelPartBuilder.create().uv(48, 9).cuboid(-1f, -6f, -1f, 2f, 6f, 2f), ModelTransform.of(1f, 0f, -3f, -0.55f, 0f, 0.15f));
        return TexturedModelData.of(md, 64, 32);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        root.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
