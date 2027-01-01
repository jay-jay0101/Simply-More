package net.rosemarythyme.simplymore.util;

import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.rosemarythyme.simplymore.client.util.ClientProxy;
import net.rosemarythyme.simplymore.entity.AbstractAbilityPlacementEntity;
import net.rosemarythyme.simplymore.entity.AbstractSpiritualEntity;
import net.rosemarythyme.simplymore.entity.SpiritualGuardianEntity;
import net.rosemarythyme.simplymore.item.SimplyMoreUniqueSwordItem;
import net.rosemarythyme.simplymore.registry.StatusEffectRegistry;
import net.rosemarythyme.simplymore.util.data.Sound;
import net.rosemarythyme.simplymore.world.ActiveAbilityManager;
import net.sweenus.simplyswords.util.HelperMethods;
import net.sweenus.simplyswords.world.WeaponAbilityCooldownManager;

import java.util.stream.StreamSupport;

@SuppressWarnings({"unused", "BooleanMethodIsAlwaysInverted"})
public class EntityUtils {
    public static boolean isPetOrMount(LivingEntity entity, LivingEntity other) {
        return entity == other.getVehicle() ||
                other == entity.getVehicle() ||
                (entity instanceof TameableEntity ownableEntity && ownableEntity.getOwner() == other) ||
                (other instanceof TameableEntity ownableEntity2 && ownableEntity2.getOwner() == entity);
    }

    public static float getHealthPercentage(LivingEntity entity) {
        float maxHp = entity.getMaxHealth();
        if(maxHp == 0) return 0f;

        return entity.getHealth() / entity.getMaxHealth();
    }

    public static void putAllItemsOnCooldown(LivingEntity target, int time) {
        if (target instanceof PlayerEntity playerTarget) {
            for (ItemStack item : InventoryUtils.getEntireInventory(playerTarget)) {
                if (!playerTarget.getItemCooldownManager().isCoolingDown(item.getItem())) {
                    playerTarget.getItemCooldownManager().set(item.getItem(), time);
                }
            }
        } else {
            if(target.getWorld() instanceof ServerWorld world) {
                WeaponAbilityCooldownManager.setCooldown(world, target, target.getStackInHand(Hand.MAIN_HAND), time);
                WeaponAbilityCooldownManager.setCooldown(world, target, target.getStackInHand(Hand.OFF_HAND), time);
            }
        }
    }

    public static void cooldown(LivingEntity target, Item item, int time, boolean force) {
        if (target instanceof PlayerEntity playerTarget) {
            if (!playerTarget.getItemCooldownManager().isCoolingDown(item) || force) {
                playerTarget.getItemCooldownManager().set(item, time);
            }
        } else {
            WeaponAbilityCooldownManager.setCooldown((ServerWorld) target.getWorld(), target, item.getDefaultStack(), time);
        }
    }

    public static boolean isRidingLivingEntity(LivingEntity entity) {
        return entity.getVehicle() instanceof LivingEntity;
    }

    public static BlockHitResult raycastDown(Entity entity, Vec3d pos, World world, double maxRange) {
        return world.raycast(new RaycastContext(pos, pos.offset(Direction.DOWN, maxRange), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, entity));
    }

    public static BlockHitResult raycastUp(Entity entity, Vec3d pos, World world, double maxRange) {
        return world.raycast(new RaycastContext(pos, pos.offset(Direction.UP, maxRange), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, entity));
    }

    public static void reapplyAndIncrementEffect(LivingEntity entity, RegistryEntry<StatusEffect> effect, int duration, int additionalAmplifier, int maxAmplifier) {
        int amplifier = additionalAmplifier - 1;

        StatusEffectInstance instance = entity.getStatusEffect(effect);
        if(instance != null) {
            amplifier = instance.getAmplifier() + additionalAmplifier;
        }

        entity.addStatusEffect(new StatusEffectInstance(effect, duration, Math.min(amplifier, maxAmplifier)));
    }

    public static void incrementEffect(LivingEntity entity, RegistryEntry<StatusEffect> effect, int additionalAmplifier, int maxAmplifier) {
        StatusEffectInstance instance = entity.getStatusEffect(effect);
        if(instance == null) return;

        int amplifier = instance.getAmplifier() + additionalAmplifier;
        entity.addStatusEffect(new StatusEffectInstance(effect, instance.getDuration(), Math.min(amplifier, maxAmplifier)));
    }

    public static void backstab(LivingEntity attacker, LivingEntity target) {
        Vec3d pos = EntityUtils.rangeAroundPoint(target.getPos(), attacker, target.getYaw() + 180, 1.25f);

        if(attacker instanceof ServerPlayerEntity player) {
            player.networkHandler.requestTeleport(pos.getX(), pos.getY(), pos.getZ(), target.getYaw(), 0);
        } else {
            attacker.setPosition(pos);
            attacker.setAngles(target.getYaw(), 0);
        }

        attacker.setVelocity(Vec3d.ZERO);
        attacker.velocityModified = true;
    }

    public static void spawnAround(World world, LivingEntity entity, Vec3d pos, double horizontalRange, double verticalRange) {
        double deltaX = (world.getRandom().nextDouble() * horizontalRange * 2) - horizontalRange;
        double deltaY = (world.getRandom().nextDouble() * verticalRange * 2) - verticalRange;
        double deltaZ = (world.getRandom().nextDouble() * horizontalRange * 2) - horizontalRange;

        entity.setPos(pos.getX() + deltaX, pos.getY() + deltaY, pos.getZ() + deltaZ);
        world.spawnEntity(entity);
    }

    public static Vec3d cubicRangeAroundPoint(Vec3d pos, Entity entity, float yaw, float pitch, float boxRadius) {
        Vec3d direction = MathUtils.getDirectionalVector(yaw, pitch);
        double maxPos = MathUtils.getMaxAbsLength(direction);

        return rangeAroundPoint(pos, entity, yaw, pitch, (float)(boxRadius / maxPos));
    }

    public static Vec3d rangeAroundPoint(Vec3d pos, Entity entity, float yaw, float idealRange) {
        return rangeAroundPoint(pos, entity, yaw, 0, idealRange);
    }

    public static Vec3d rangeAroundPoint(Vec3d pos, Entity entity, float yaw, float pitch, float idealRange) {
        Vec3d targetPos = pos.add(MathUtils.getDirectionalVector(yaw, pitch).multiply(idealRange));
        BlockHitResult hit = entity.getWorld().raycast(new RaycastContext(pos, targetPos, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, ShapeContext.of(entity)));

        return hit.getPos();
    }

    public static boolean isStunned(LivingEntity entity) {
        return ActiveAbilityManager.SERVER.isStatue(entity)
                || (entity.getWorld().isClient() && ClientProxy.ClientActiveAbilityManager$isStunned(entity))
                || entity.hasStatusEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.STUN))
                || entity.hasStatusEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.IMPLICIT_STUN));
    }

    private static void onHitTaken(LivingEntity livingEntity, DamageSource source, final float amount) {
        triggerUniqueWhenHit(livingEntity, source, amount);

        if(ActiveAbilityManager.SERVER.isInAbility(livingEntity, ActiveAbilityManager.Type.WRAITH)) {
            ActiveAbilityManager.SERVER.stop(livingEntity, ActiveAbilityManager.Type.WRAITH);
        }

        SummonUtils.getOwnedEntities(livingEntity, SpiritualGuardianEntity.class).forEach(guardian -> guardian.tryRetaliate(livingEntity, amount, source));
    }

    private static void triggerUniqueWhenHit(LivingEntity target, DamageSource source, float amount) {
        if (!(source.getAttacker() instanceof LivingEntity attacker)) return;
        if (!(target.getWorld() instanceof ServerWorld world)) return;

        for (ItemStack stack : target.getHandItems()) {
            if (stack.getItem() instanceof SimplyMoreUniqueSwordItem swordItem && ItemStackUtils.isStackAwakened(stack)) {
                swordItem.whenHit(stack, target, attacker, world, amount, source);
            }
        }
    }

    public static float modifyDamageTaken(LivingEntity livingEntity, DamageSource source, float original) {
        onHitTaken(livingEntity, source, original);
        boolean bypassesInvulnerability = source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);

        if(ActiveAbilityManager.SERVER.isInAbility(livingEntity, ActiveAbilityManager.Type.RAGE)) {
            if(!bypassesInvulnerability) return 0;
        }

        RegistryEntry<StatusEffect> blessing = StatusEffectRegistry.getReference(StatusEffectRegistry.BLESSING);
        if(livingEntity.hasStatusEffect(blessing) && !bypassesInvulnerability) {
            AudioVisualUtils.particleAroundEntity(livingEntity, ParticleTypes.WAX_ON, 100, 0.2f, 10);
            AudioVisualUtils.playSound(livingEntity.getWorld(), livingEntity.getPos(), new Sound(SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE.value()).setPitch(1.4f));

            livingEntity.removeStatusEffect(blessing);
            return 0;
        }

        RegistryEntry<StatusEffect> fragile = StatusEffectRegistry.getReference(StatusEffectRegistry.FRAGILE);
        StatusEffectInstance fragileInstance = livingEntity.getStatusEffect(fragile);
        if(fragileInstance != null) {
            int level = fragileInstance.getAmplifier() + 1;
            original *= 1 + (level * 0.25f);

            AudioVisualUtils.playSound(livingEntity.getWorld(), livingEntity.getPos(), new Sound(SoundEvents.BLOCK_GLASS_BREAK).setPitch(1.2f));
            AudioVisualUtils.particleAroundEntity(livingEntity, new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.GLASS.getDefaultState()), 40, 0.2f, 0.2f);
        }

        return original;
    }

    public static boolean isUntargetable(LivingEntity livingEntity) {
        return livingEntity instanceof AbstractAbilityPlacementEntity ||
                livingEntity instanceof AbstractSpiritualEntity;
    }

    public static boolean drainEffect(LivingEntity entity, StatusEffectInstance effect, int drain) {
        int currentDuration = effect.getDuration();

        entity.removeStatusEffect(effect.getEffectType());
        if(currentDuration > drain + 1) {
            entity.addStatusEffect(new StatusEffectInstance(effect.getEffectType(), effect.getDuration() - drain, effect.getAmplifier()));
            return false;
        }

        return true;
    }

    public static boolean shouldOverrideFireImmunity(LivingEntity target) {
        return ActiveAbilityManager.SERVER.isInAbility(target, ActiveAbilityManager.Type.WHITE_FIRE);
    }

    public static boolean isWithinCylinder(LivingEntity entity, Vec3d centerPos, double horizontalRange, double verticalRange) {
        if(centerPos.distanceTo(new Vec3d(entity.getX(), centerPos.getY(), entity.getZ())) > horizontalRange) return false;
        return !(Math.abs(centerPos.getY() - entity.getY()) > verticalRange);
    }

    public enum StepUpResult {
        NO_WALL,
        NOT_ON_FLOOR,
        TOO_TALL,
        SUCCESS
    }

    public static boolean isRunningIntoWall(LivingEntity entity, Vec3d velocity) {
        double length = velocity.length();
        if(length <= 0.01f) return false;

        Iterable<VoxelShape> collisions = entity.getWorld().getBlockCollisions(entity, entity.getBoundingBox().stretch(velocity));
        return Entity.adjustMovementForCollisions(entity, velocity, entity.getBoundingBox(), entity.getWorld(), StreamSupport.stream(collisions.spliterator(), false).toList()).length() <= length * 0.6f;
    }

    public static boolean isOnGround(LivingEntity entity) {
        Vec3d newPos = EntityUtils.raycastDown(entity, entity.getPos(), entity.getWorld(), 1).getPos();
        return entity.getPos().distanceTo(newPos) <= 0.1f;
    }

    public static StepUpResult tryStepUp(LivingEntity entity, Vec3d velocity, float height) {
        Vec3d horizontalDirection = new Vec3d(velocity.getX(), 0, velocity.getZ()).normalize();

        if(!isRunningIntoWall(entity, horizontalDirection)) return StepUpResult.NO_WALL;
        if(!isOnGround(entity)) return StepUpResult.NOT_ON_FLOOR;

        BlockHitResult hit = null;
        for(int i = 0; i < height * 2; i++) {
            Vec3d pos = entity.getPos().offset(Direction.UP, i * 0.5f);

            BlockHitResult block = blockInRange(entity, pos, horizontalDirection);
            if(block.getType() != HitResult.Type.BLOCK) break;

            hit = block;
        }

        if(hit == null) return StepUpResult.TOO_TALL;

        Vec3d offset = new Vec3d(horizontalDirection.getX(),hit.getPos().getY() - entity.getY() + 0.6, horizontalDirection.getZ());
        if(!entity.getWorld().isSpaceEmpty(entity, entity.getBoundingBox().offset(offset))) return StepUpResult.TOO_TALL;

        Vec3d pos = EntityUtils.raycastDown(entity, entity.getPos().add(offset), entity.getWorld(), 1).getPos();
        entity.requestTeleport(pos.getX(), pos.getY(), pos.getZ());
        return StepUpResult.SUCCESS;
    }

    private static BlockHitResult blockInRange(LivingEntity entity, Vec3d pos, Vec3d offset) {
        return entity.getWorld().raycast(new RaycastContext(pos, pos.add(offset), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, ShapeContext.absent()));
    }

    public static void lifesteal(LivingEntity attacker, LivingEntity target, float value) {
        if(target instanceof ArmorStandEntity) return;
        attacker.heal((float) HelperMethods.getEntityAttackDamage(attacker) * value);
    }

    public static StepUpResult dash(LivingEntity entity, float strength, float stepup) {
        Vec3d velocity = MathUtils.getDirectionalVector(entity.getYaw(), 0).multiply(strength);
        entity.setVelocity(velocity.getX(), entity.getVelocity().getY(), velocity.getZ());
        entity.velocityModified = true;

        return EntityUtils.tryStepUp(entity, velocity, stepup);
    }

    public static Vec3d bounceHorizontally(LivingEntity entity, Vec3d velocity, float strength) {
        Vec3d horizontal = new Vec3d(velocity.getX(), 0, velocity.getZ()).normalize();
        BlockHitResult result = blockInRange(entity, entity.getPos(), horizontal);

        if (result.getType() == HitResult.Type.MISS) result = blockInRange(entity, entity.getPos().offset(Direction.UP, 1), horizontal);
        if (result.getType() == HitResult.Type.MISS) return velocity;

        Vec3d normal = new Vec3d(result.getSide().getUnitVector());
        return velocity.subtract(normal.multiply(2 * velocity.dotProduct(normal))).multiply(strength, 1, strength);
    }

    public static boolean canCriticalHit(PlayerEntity player) {
        return player.fallDistance > 0.0F
                && !player.isOnGround()
                && !player.isClimbing()
                && !player.isTouchingWater()
                && !player.hasStatusEffect(StatusEffects.BLINDNESS)
                && !player.hasVehicle()
                && !player.isSprinting()
                && player.getAttackCooldownProgress(0.5f) > 0.9f;
    }
}
