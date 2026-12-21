package net.rosemarythyme.simplymore.client.models;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.rosemarythyme.simplymore.SimplyMore;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;

public class OreChunkModel extends EntityModel<OreChunkEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(SimplyMore.identifier("chunk"), "main");

    private final ModelPart main;
    private final ModelPart ore;

    public OreChunkModel(ModelPart root) {
        this.main = root.getChild("main");
        this.ore = this.main.getChild("ore");
    }
    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData bone = modelPartData.addChild("main", ModelPartBuilder.create(), ModelTransform.pivot(-3.0F, 25.0F, 5.0F));

        ModelPartData main = bone.addChild("ore", ModelPartBuilder.create().uv(44, 22).cuboid(-3.0F, -12.0F, -1.0F, 12.0F, 11.0F, 6.0F, new Dilation(0.0F))
                .uv(0, 0).cuboid(-2.0F, -32.0F, -11.0F, 10.0F, 31.0F, 12.0F, new Dilation(0.0F))
                .uv(42, 43).cuboid(-5.0F, -19.0F, -14.0F, 9.0F, 18.0F, 10.0F, new Dilation(0.0F))
                .uv(44, 0).cuboid(-1.0F, -12.0F, -15.0F, 11.0F, 11.0F, 11.0F, new Dilation(0.0F))
                .uv(0, 43).cuboid(1.0F, -23.0F, -8.0F, 10.0F, 22.0F, 11.0F, new Dilation(0.0F))
                .uv(42, 71).cuboid(-6.0F, -16.0F, -8.0F, 10.0F, 15.0F, 10.0F, new Dilation(0.0F))
                .uv(0, 76).cuboid(6.0F, -10.0F, -13.0F, 6.0F, 9.0F, 13.0F, new Dilation(0.0F))
                .uv(80, 39).cuboid(-7.0F, -7.0F, -16.0F, 6.0F, 6.0F, 8.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData tip = bone.addChild("tip", ModelPartBuilder.create().uv(80, 22).cuboid(0.0F, -43.0F, -8.0F, 7.0F, 11.0F, 6.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(OreChunkEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        ore.resetTransform();
        if(!entity.isChosen()) {
            ore.xScale = 0;
            ore.yScale = 0;
            ore.zScale = 0;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        main.render(matrices, vertices, light, overlay, color);
    }
}
