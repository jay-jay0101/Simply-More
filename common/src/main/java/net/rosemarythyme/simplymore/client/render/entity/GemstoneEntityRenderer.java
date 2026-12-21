package net.rosemarythyme.simplymore.client.render.entity;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.rosemarythyme.simplymore.entity.GemstoneEntity;
import net.rosemarythyme.simplymore.util.MathUtils;

public class GemstoneEntityRenderer extends EntityRenderer<GemstoneEntity> {

    public GemstoneEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(GemstoneEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.translate(0, MathUtils.wave(entity.getAge() + tickDelta, 20, -0.1f, 0.1f), 0);

        matrices.multiply(dispatcher.getRotation());
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
        matrices.scale(0.5f, 0.5f, 0.5f);

        Identifier id = Registries.ITEM.getId(entity.getGemType().item);
        VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(Identifier.of(id.getNamespace(), "textures/item/" + id.getPath() + ".png")));
        MatrixStack.Entry matrix = matrices.peek();

        consumer.vertex(matrix.getPositionMatrix(), -0.5f, -0.5f, 0.0f).color(0xFFFFFFFF).texture(0.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrix, 0.0f, 1.0f, 0.0f);
        consumer.vertex(matrix.getPositionMatrix(), -0.5f,  0.5f, 0.0f).color(0xFFFFFFFF).texture(0.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrix, 0.0f, 1.0f, 0.0f);
        consumer.vertex(matrix.getPositionMatrix(),  0.5f,  0.5f, 0.0f).color(0xFFFFFFFF).texture(1.0f, 0.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrix, 0.0f, 1.0f, 0.0f);
        consumer.vertex(matrix.getPositionMatrix(),  0.5f, -0.5f, 0.0f).color(0xFFFFFFFF).texture(1.0f, 1.0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(matrix, 0.0f, 1.0f, 0.0f);

        matrices.pop();
    }

    @Override
    public Identifier getTexture(GemstoneEntity entity) {
        return Identifier.ofVanilla("air");
    }
}
