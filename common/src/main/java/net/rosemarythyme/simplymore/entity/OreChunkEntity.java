package net.rosemarythyme.simplymore.entity;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.registry.EntityRegistry;
import net.rosemarythyme.simplymore.util.*;
import net.rosemarythyme.simplymore.util.data.Sound;
import net.rosemarythyme.simplymore.util.data.TargetList;
import net.sweenus.simplyswords.registry.SoundRegistry;
import org.jetbrains.annotations.NotNull;

public class OreChunkEntity extends AbstractCollidableAbilityEntity {
    protected static final TrackedData<Integer> GEM = DataTracker.registerData(OreChunkEntity.class, TrackedDataHandlerRegistry.INTEGER);
    protected static final TrackedData<Integer> HITS = DataTracker.registerData(OreChunkEntity.class, TrackedDataHandlerRegistry.INTEGER);
    protected static final TrackedData<Boolean> CHOSEN = DataTracker.registerData(OreChunkEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public OreChunkEntity(EntityType<OreChunkEntity> entityType, World world) {
        super(entityType, world);
    }

    public OreChunkEntity(@NotNull LivingEntity owner, Vec3d position, EarthshatterItem.GemType type) {
        super(owner, position, EntityRegistry.ORE_CHUNK.get());
        this.dataTracker.set(GEM, type.ordinal());
    }

    public void choose() {
        if(!this.isActive()) return;
        if(this.getWorld().isClient) return;
        this.dataTracker.set(CHOSEN, true);

        ServerWorld world = this.getServerWorld();
        Vec3d pos = this.getPos();

        AudioVisualUtils.particleCuboid(world, this.getPos(), ParticleTypes.SMOKE, 0.5f, 0.2f, 20, 0.1f);
        AudioVisualUtils.playSound(world, pos, new Sound(SoundRegistry.ELEMENTAL_SWORD_EARTH_ATTACK_03.get()).setPitch(0.8f));
        AudioVisualUtils.applyScreenshake(world, pos, this.getOwner(), 14, 2.5f, 30);

        MathUtils.getPositionsOnFloor(world, BlockPos.ofFloored(pos), 1, 2, 2, 6)
                .forEach(block -> AudioVisualUtils.dustPillar(world, block));
        AudioVisualUtils.dustPillar(world, BlockPos.ofFloored(pos.offset(Direction.DOWN, 1)));

        this.addVelocity(0, 0.9f, 0);
        this.setAge(-this.getIntroTicks());
    }

    public void unchosen() {
        this.setAge(this.getLifespan());
    }

    public boolean canChoose(LivingEntity player) {
        return this.age <= this.getLifespan() && !this.isChosen() && player.getUuid().equals(getOwnerUUID().orElse(null));
    }

    public boolean isChosen() {
        return this.dataTracker.get(CHOSEN);
    }

    public EarthshatterItem.GemType getGemType() {
        return EarthshatterItem.GemType.get(this.dataTracker.get(GEM));
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(GEM, 0);
        builder.add(HITS, 0);
        builder.add(CHOSEN, false);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);

        nbt.putInt("gem", this.dataTracker.get(GEM));
        nbt.putInt("hits", this.dataTracker.get(HITS));
        nbt.putBoolean("chosen", isChosen());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);

        this.dataTracker.set(GEM, nbt.contains("gem") ? nbt.getInt("gem") : 0);
        this.dataTracker.set(HITS, nbt.contains("hits") ? nbt.getInt("hits") : 0);
        this.dataTracker.set(CHOSEN, nbt.contains("chosen") && nbt.getBoolean("chosen"));
    }

    @Override
    protected void serverTick(LivingEntity owner) {
        if(this.isChosen() && this.isActive()) {
            this.getGemType().effects.tick(this, owner, getNearby(owner));
        }

        if(this.getAge() % 3 == 0 && this.getVelocity().horizontalLength() > 0.4f && this.isOnGround()) {
            ServerWorld world = this.getServerWorld();
            BlockState state = world.getBlockState(BlockPos.ofFloored(this.getPos().offset(Direction.DOWN, 1)));
            AudioVisualUtils.particleCuboid(world, this.getPos(), new BlockStateParticleEffect(ParticleTypes.BLOCK, state), 0.4f, 0, 20, 1f);
        }
    }

    @Override
    public int getOutroTicks() {
        return 10;
    }

    @Override
    public int getIntroTicks() {
        return isChosen() ? 10 : 5;
    }

    @Override
    public int getLifespan() {
        return isChosen() ? EarthshatterItem.SETTINGS.duration : 20 * 20;
    }

    @Override
    public boolean isCollidable() {
        return isChosen();
    }

    @Override
    protected boolean canMove() {
        return true;
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (!this.isLogicalSideForUpdatingMovement()) return;

        double gravity = this.getFinalGravity();
        boolean isFalling = this.getVelocity().y <= 0.0f;

        tryBounce();

        if (this.isTouchingWater()) {
            fluidTravel(movementInput, gravity, isFalling);
        } else {
            float friction = isOnGround() ? 0.91f * 0.989f : 0.91f;
            Vec3d updatedMovement = this.applyMovementInput(movementInput, friction);

            this.setVelocity(updatedMovement.x * friction, (updatedMovement.y - gravity) * 0.98F, updatedMovement.z * friction);
        }
    }

    private void tryBounce() {
        Vec3d velocity = this.getVelocity();

        EntityUtils.StepUpResult result = EntityUtils.tryStepUp(this, velocity, 1f);
        if(result != EntityUtils.StepUpResult.SUCCESS) {
            this.setVelocity(EntityUtils.bounceHorizontally(this, velocity, (float) velocity.horizontalLength() * 0.5f));
        }
    }

    private void fluidTravel(Vec3d movementInput, double gravity, boolean isFalling) {
        double y = this.getY();
        float fallSpeed = 0.02f;

        this.updateVelocity(fallSpeed, movementInput);
        this.move(MovementType.SELF, this.getVelocity());

        Vec3d velocity = this.getVelocity();

        this.setVelocity(velocity.multiply(1f, 0.8f, 1f));
        Vec3d fluidSpeed = this.applyFluidMovingSpeed(gravity, isFalling, this.getVelocity());
        this.setVelocity(fluidSpeed);

        if (this.horizontalCollision && this.doesNotCollide(fluidSpeed.x, fluidSpeed.y + 0.6f - this.getY() + y, fluidSpeed.z)) {
            this.setVelocity(fluidSpeed.x, 0.3f, fluidSpeed.z);
        }
    }

    @Override
    public boolean collidesWith(Entity other) {
        if(this.getWorld().isClient) return false;
        LivingEntity owner = this.getOwner();

        if(owner == null) return false;
        if(!this.isChosen()) return false;
        if(this.getVelocity().horizontalLength() <= 0.2f) return false;

        if(other instanceof LivingEntity target && TargetUtils.canTarget(owner, target, TargetUtils.TargetType.ENEMIES)) {
            onCollision(target, owner);
        }

        return false;
    }

    private void onCollision(LivingEntity target, LivingEntity owner) {
        Vec3d velocity = this.getVelocity();
        target.addVelocity(velocity.add(velocity.normalize().multiply(0.25f)));

        float speed = (float) velocity.horizontalLength();
        if(speed > 0.4f) return;

        EarthshatterItem.GemType type = this.getGemType();

        float rawDamage = type.effects.onHit(this, owner, target);
        float damage = MathUtils.clampedLerp(speed, 0f, 1f, 0, rawDamage);
        target.damage(AttackUtils.getHitSource(owner), damage);

        AudioVisualUtils.playSound(this.getServerWorld(), this.getPos(), new Sound(SoundRegistry.ELEMENTAL_BOW_EARTH_SHOOT_IMPACT_02.get()));
        AudioVisualUtils.particleAroundEntity(this, type.particle, 20, 0.4f, 1);
    }

    @Override
    public boolean canHit() {
        return this.isActive() && !this.isRemoved() && this.isChosen();
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if(this.getWorld().isClient) return false;

        LivingEntity owner = this.getOwner();
        if(owner == null) return false;

        if(!EntityUtils.isOnGround(this)) return false;
        if(amount < 2f) return false;

        if(source.getAttacker() instanceof PlayerEntity player && AttackUtils.isDamageSourceMelee(source)) {
            EarthshatterItem.GemType type = this.getGemType();

            int hits = this.dataTracker.get(HITS) + 1;
            this.dataTracker.set(HITS, hits);
            if(hits >= type.health) {
                this.breakChunk(owner, type);
            } else {
                hitChunk(owner, type, amount, player);
            }
        }

        return false;
    }

    public void breakChunk(LivingEntity owner, EarthshatterItem.GemType type) {
        type.effects.onBreak(this, owner, this.getNearby(owner));

        ServerWorld world = this.getServerWorld();

        AudioVisualUtils.applyScreenshake(world,  this.getPos(), owner, 12f, 3.2f, 20);
        AudioVisualUtils.playSound(world, this.getPos(), new Sound(SoundRegistry.ELEMENTAL_BOW_FIRE_SHOOT_IMPACT_01.get()));
        AudioVisualUtils.playSound(world, this.getPos(), new Sound(SoundRegistry.ELEMENTAL_BOW_EARTH_SHOOT_IMPACT_01.get()));

        AudioVisualUtils.particleCuboid(world, this.getPos().offset(Direction.UP, 1.2f), type.particle, 0.7f, 1.2f, 450, 2.5f);
        AudioVisualUtils.particleAroundEntity(this, new DustParticleEffect(MathUtils.colorToVector(type.color), 1), 100, 1.4f, 2.5f);

        this.discard();
    }

    public void hitChunk(LivingEntity owner, EarthshatterItem.GemType type, float amount, PlayerEntity attacker) {
        float speed = MathUtils.clampedLerp(amount, 0, 5f, 0.2f, 1.4f);
        this.addVelocity(MathUtils.getDirectionalVector(attacker.getYaw(), 0).multiply(speed));

        type.effects.whenHit(this, owner, this.getNearby(owner));

        ServerWorld world = this.getServerWorld();

        AudioVisualUtils.applyScreenshake(world,  this.getPos(), owner, 5f, 2.4f, 10);
        AudioVisualUtils.playSound(world, this.getPos(), new Sound(SoundRegistry.ELEMENTAL_BOW_EARTH_SHOOT_IMPACT_02.get()));
        AudioVisualUtils.particleAroundEntity(this, type.particle, 20, 0.4f, 1);
    }

    private TargetList getNearby(LivingEntity owner) {
        return TargetUtils.cylinderSelect(owner, this.getPos(), this.getGemType().range, 5, TargetUtils.TargetType.OTHERS_AND_USER_POSITIVELY);
    }
}
