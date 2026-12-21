package net.rosemarythyme.simplymore.client.render.entity;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.rosemarythyme.simplymore.SimplyMore;
import net.rosemarythyme.simplymore.client.models.OreChunkModel;
import net.rosemarythyme.simplymore.client.util.RenderUtils;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.util.MathUtils;

public class OreChunkRenderer extends LivingEntityRenderer<OreChunkEntity, OreChunkModel> {

    public OreChunkRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new OreChunkModel(ctx.getPart(OreChunkModel.LAYER)), 0f);
    }

    @Override
    public void render(OreChunkEntity entity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        matrixStack.push();


        double delta = MathUtils.getRiseFall(entity);
        if(!entity.isChosen()) {
            delta = (delta * 0.2f) - 0.8f;
        } else {
            renderAura(entity, matrixStack, vertexConsumerProvider);
        }

        matrixStack.translate(0, delta * entity.getHeight(), 0);
        matrixStack.scale(1.4f, 1.4f, 1.4f);

        super.render(entity, f, g, matrixStack, vertexConsumerProvider, i);
        matrixStack.pop();
    }

    private void renderAura(OreChunkEntity entity, MatrixStack stack, VertexConsumerProvider consumer) {
        EarthshatterItem.GemType type = entity.getGemType();
        Identifier auraTexture = SimplyMore.identifier("textures/entity/planes/ore_chunk/" + entity.getGemType().id + ".png");
        float riseFall = 1 - (float) Math.abs(MathUtils.getRiseFall(entity));

        stack.push();
        RenderUtils.applySlowRotation(stack, entity.getAge());
        RenderUtils.drawFloorPlane(consumer, stack, auraTexture, LightmapTextureManager.MAX_LIGHT_COORDINATE, 0xFFFFFFFF, type.range * 2 * riseFall);
        stack.pop();
    }

    @Override
    public Identifier getTexture(OreChunkEntity entity) {
        return SimplyMore.identifier("textures/entity/objects/ore_chunk/" + entity.getGemType().id + ".png");
    }

    @Override
    protected boolean hasLabel(OreChunkEntity livingEntity) {
        return false;
    }
}
