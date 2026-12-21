package net.rosemarythyme.simplymore.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.registry.EntityRegistry;
import net.rosemarythyme.simplymore.registry.StatusEffectRegistry;
import net.rosemarythyme.simplymore.registry.item.ItemRegistry;
import net.rosemarythyme.simplymore.util.AudioVisualUtils;
import net.rosemarythyme.simplymore.util.EntityUtils;
import net.rosemarythyme.simplymore.util.InventoryUtils;
import net.rosemarythyme.simplymore.util.MathUtils;
import net.rosemarythyme.simplymore.util.data.Sound;
import net.rosemarythyme.simplymore.util.data.TargetList;
import net.sweenus.simplyswords.registry.SoundRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public class GemstoneEntity extends AbstractVisibleAbilityEntity {
    protected static final TrackedData<Integer> GEM_TYPE = DataTracker.registerData(GemstoneEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private MovementOverride movementOverride;

    private record MovementOverride(Vec3d startPos, int duration, int remainingDuration, Type type) {
        private enum Type {
            SPAWN(GemstoneEntity::movementOnSpawn),
            TO_OWNER(GemstoneEntity::movementToUser);

            private final BiConsumer<GemstoneEntity, LivingEntity> movementScript;

            Type(BiConsumer<GemstoneEntity, LivingEntity> movementScript) {
                this.movementScript = movementScript;
            }
        }

        private MovementOverride decrementDuration() {
            return new MovementOverride(startPos, duration, remainingDuration - 1, type);
        }

        private MovementOverride(Vec3d startPos, int duration, Type type) {
            this(startPos, duration, duration, type);
        }
    }

    public void startConsumption() {
        movementOverride = new MovementOverride(this.getPos(), 10, MovementOverride.Type.TO_OWNER);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(GEM_TYPE, 0);
    }

    public GemstoneEntity(EntityType<GemstoneEntity> entityType, World world) {
        super(entityType, world);
    }

    public EarthshatterItem.GemType getGemType() {
        int index = this.dataTracker.get(GEM_TYPE);
        return EarthshatterItem.GemType.get(index);
    }

    @Override
    public int getOutroTicks() {
        return 0;
    }

    @Override
    public int getIntroTicks() {
        return 0;
    }

    @Override
    public int getLifespan() {
        return EarthshatterItem.SETTINGS.gemstoneLifespan;
    }

    @Override
    protected void serverTick(LivingEntity owner) {
        super.serverTick(owner);

        if(!InventoryUtils.isHoldingAwakenedStack(owner, ItemRegistry.EARTHSHATTER.get())) {
            this.discard();
            return;
        }

        if(movementOverride != null) {
            movementOverride.type.movementScript.accept(this, owner);
            movementOverride = movementOverride.decrementDuration();

            if(movementOverride.remainingDuration == 0) {
                movementOverride = null;
            }
        } else {
            rotateAround(owner);
        }
    }

    private Vec3d getIdealPosition(LivingEntity owner) {
        return EntityUtils.rangeAroundPoint(owner.getPos().offset(Direction.UP, 0.8f), this, this.getYaw(), 0.8f);
    }

    private void rotateAround(LivingEntity owner) {
        this.setYaw(this.getYaw() + 3f);
        this.setPosition(this.getIdealPosition(owner));
    }

    private static void movementOnSpawn(GemstoneEntity gem, LivingEntity owner) {
        Vec3d targetPos = gem.getIdealPosition(owner);

        MovementOverride override = gem.movementOverride;
        gem.setPosition(override.startPos.lerp(targetPos, 1f - MathUtils.clampedLerp(override.remainingDuration, 0, override.duration, 0f, 1f)));
    }

    private static void movementToUser(GemstoneEntity gem, LivingEntity owner) {
        MovementOverride override = gem.movementOverride;

        if(override.remainingDuration == 1) {
            gem.consume(owner);
        }

        gem.setPosition(override.startPos.lerp(owner.getPos(), 1f - MathUtils.clampedLerp(override.remainingDuration, 0, override.duration, 0, 1f)));
    }

    public void consume(LivingEntity owner) {
        if(owner instanceof PlayerEntity player) {
            player.getHungerManager().add(EarthshatterItem.SETTINGS.gemstoneHunger, 0.75f);
        }

        AudioVisualUtils.playSound(owner.getWorld(), owner.getPos(), new Sound(SoundRegistry.ELEMENTAL_BOW_EARTH_SHOOT_IMPACT_01.get()));
        AudioVisualUtils.playSound(owner.getWorld(), owner.getPos(), new Sound(SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE));
        AudioVisualUtils.playSound(owner.getWorld(), owner.getPos(), new Sound(SoundEvents.ENTITY_GENERIC_EXPLODE.value()).setVolume(0.4f));
        DustParticleEffect particle = new DustParticleEffect(MathUtils.colorToVector(getGemType().color), 1);
        AudioVisualUtils.particleAroundEntity(owner, particle, 40, 1, 1.4f);
        AudioVisualUtils.applyScreenshake(owner, 1, 10);

        applyConsumeEffects(owner);
        discard();
    }

    public void applyConsumeEffects(LivingEntity owner) {
        TargetList target = new TargetList(owner);
        switch (getGemType()) {
            case IRON -> target.applyEffect(StatusEffects.RESISTANCE, EarthshatterItem.SETTINGS.iron.duration, 0);
            case LAPIS -> target.applyEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.ENCHANTMENT_BOOST), EarthshatterItem.SETTINGS.lapis.duration, 0);
            case DIAMOND -> target.applyEffect(StatusEffects.SPEED, EarthshatterItem.SETTINGS.diamond.duration, 1)
                    .applyEffect(StatusEffects.HASTE, EarthshatterItem.SETTINGS.diamond.duration, 0);
            case GOLD -> target.applyEffect(StatusEffects.REGENERATION, EarthshatterItem.SETTINGS.gold.duration, 0);
            case EMERALD -> target.applyEffect(StatusEffects.JUMP_BOOST, EarthshatterItem.SETTINGS.emerald.duration, 1);
            case REDSTONE -> {
                target.applyEffect(StatusEffects.STRENGTH, EarthshatterItem.SETTINGS.redstone.duration, 0);
                EarthshatterItem.redstoneExplosion(this, owner);
            }
        }
    }

    public GemstoneEntity(@NotNull LivingEntity owner, Vec3d position) {
        super(owner, position, EntityRegistry.GEMSTONE.get());
        this.movementOverride = new MovementOverride(position, 20, MovementOverride.Type.SPAWN);
        this.dataTracker.set(GEM_TYPE, this.getRandom().nextBetween(1, EarthshatterItem.GemType.values().length - 1));
    }
}
