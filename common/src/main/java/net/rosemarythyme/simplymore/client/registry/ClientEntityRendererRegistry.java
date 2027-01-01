package net.rosemarythyme.simplymore.client.registry;

import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.FallingBlockEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.rosemarythyme.simplymore.client.models.*;
import net.rosemarythyme.simplymore.client.render.entity.*;
import net.rosemarythyme.simplymore.registry.EntityRegistry;

import java.util.function.Supplier;

public class ClientEntityRendererRegistry {
    @Environment(EnvType.CLIENT)
    public static void register() {
        registerWithLayer(EntityRegistry.VOLCANIC_VENT, VolcanicVentModel.LAYER, VolcanicVentModel::getTexturedModelData, VolcanicVentEntityRenderer::new);
        registerWithLayer(EntityRegistry.ICEWALL, IcewallModel.LAYER, IcewallModel::getTexturedModelData, IcewallEntityRenderer::new);
        registerWithLayer(EntityRegistry.CROW, CrowEntityModel.LAYER, CrowEntityModel::getTexturedModelData, CrowEntityRenderer::new);
        registerWithLayer(EntityRegistry.CROW_PROJECTILE, CrowProjectileEntityModel.LAYER, CrowProjectileEntityModel::getTexturedModelData, CrowProjectileEntityRenderer::new);
        register(EntityRegistry.GHOST_FALLING_BLOCK, FallingBlockEntityRenderer::new);
        register(EntityRegistry.LAVA, LavaEntityRenderer::new);
        register(EntityRegistry.WATER, WaterEntityRenderer::new);
        registerWithLayer(EntityRegistry.CANNONBALL, CannonballModel.LAYER, CannonballModel::getTexturedModelData, CannonballRenderer::new);
        registerWithLayer(EntityRegistry.ANTIMATTER_PARTICLE, AntimatterParticleModel.LAYER, AntimatterParticleModel::getTexturedModelData, AntimatterParticleRenderer::new);
        registerWithLayer(EntityRegistry.LIGHT_ORB, LightOrbModel.LAYER, LightOrbModel::getTexturedModelData, LightOrbEntityRenderer::new);
        registerWithLayer(EntityRegistry.LIGHTBEAM, LightbeamModel.LAYER, LightbeamModel::getTexturedModelData, LightbeamEntityRenderer::new);
        register(EntityRegistry.SOUL_FRAGMENT, SoulFragmentEntityRenderer::new);
        register(EntityRegistry.LIGHTNING_POINT, LightningPointEntityRenderer::new);
        register(EntityRegistry.EARTHQUAKE, EarthquakeEntityRenderer::new);
        register(EntityRegistry.DUG_BLOCK, DugBlockEntityRenderer::new);
        register(EntityRegistry.DRIPSTONE_SPIKE, DripstoneSpikeEntityRenderer::new);
        register(EntityRegistry.FALLING_DRIPSTONE_SPIKE, DripstoneSpikeEntityRenderer::new);
        register(EntityRegistry.ICE_SPIKE, IceSpikeEntityRenderer::new);
        register(EntityRegistry.STATUE, StatueRenderer::new);
        registerWithLayer(EntityRegistry.SPIRITUAL_TORMENTOR, SpiritualTormentorModel.LAYER, SpiritualTormentorModel::getTexturedModelData, SpiritualTormentorRenderer::new);
        registerWithLayer(EntityRegistry.SPIRITUAL_GUARDIAN, SpiritualGuardianModel.LAYER, SpiritualGuardianModel::getTexturedModelData, SpiritualGuardianRenderer::new);
        register(EntityRegistry.MIMICRY_VISUAL, MimicryVisualRenderer::new);
        registerWithLayer(EntityRegistry.SUN, SunEntityModel.LAYER, SunEntityModel::getTexturedModelData, SunEntityRenderer::new);
        register(EntityRegistry.MOON, MoonEntityRenderer::new);
        register(EntityRegistry.FLOWER_FIELD, FlowerFieldRenderer::new);
        register(EntityRegistry.GEMSTONE, GemstoneEntityRenderer::new);
        registerWithLayer(EntityRegistry.ORE_CHUNK, OreChunkModel.LAYER, OreChunkModel::getTexturedModelData, OreChunkRenderer::new);
    }

    private static <T extends Entity> void registerWithLayer(Supplier<? extends EntityType<? extends T>> entity, EntityModelLayer layer, Supplier<TexturedModelData> modelData, EntityRendererFactory<T> factory) {
        EntityModelLayerRegistry.register(layer, modelData);
        EntityRendererRegistry.register(entity, factory);
    }

    private static <T extends Entity> void register(Supplier<? extends EntityType<? extends T>> entity, EntityRendererFactory<T> factory) {
        EntityRendererRegistry.register(entity, factory);

    }
}
