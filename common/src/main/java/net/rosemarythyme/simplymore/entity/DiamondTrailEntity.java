package net.rosemarythyme.simplymore.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.registry.EntityRegistry;
import net.rosemarythyme.simplymore.util.AudioVisualUtils;
import net.rosemarythyme.simplymore.util.MathUtils;
import net.rosemarythyme.simplymore.util.TargetUtils;
import org.jetbrains.annotations.NotNull;

public class DiamondTrailEntity extends AbstractAbilityPlacementEntity {
    public DiamondTrailEntity(EntityType<DiamondTrailEntity> entityType, World world) {
        super(entityType, world);
    }

    public DiamondTrailEntity(@NotNull LivingEntity owner, Vec3d position) {
        super(owner, position, EntityRegistry.DIAMOND_TRAIL.get());
    }

    @Override
    public int getLifespan() {
        return EarthshatterItem.SETTINGS.diamond.trailLifespan;
    }

    private void visual(float range) {
        int count = (int) Math.floor(2 * range);
        AudioVisualUtils.particleCylinder(getServerWorld(), this.getPos(), new DustParticleEffect(MathUtils.colorToVector(0xFF6FDDCF), 1.75f), count, range, 0, -0.015f);
        AudioVisualUtils.particleCylinder(getServerWorld(), this.getPos(), ParticleTypes.ELECTRIC_SPARK, count, range, 0, -0.015f);
    }

    private void applyEffects(float range, LivingEntity owner) {
        TargetUtils.cuboidSelect(owner, this.getPos(), range, 3f, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffects.HASTE, 20, EarthshatterItem.SETTINGS.diamond.auraHaste)
                .applyEffect(StatusEffects.SPEED, 20, EarthshatterItem.SETTINGS.diamond.auraSpeed);
    }

    @Override
    protected void serverTick(LivingEntity owner) {
        float range = MathUtils.clampedLerp(age, 0, 20, 0, EarthshatterItem.SETTINGS.diamond.trailWidth);
        visual(range);
        applyEffects(range, owner);
    }

    @Override
    public int getOutroTicks() {
        return 0;
    }

    @Override
    public int getIntroTicks() {
        return 0;
    }
}
