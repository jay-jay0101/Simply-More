package net.rosemarythyme.simplymore.item.uniques;

import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.rosemarythyme.simplymore.entity.GemstoneEntity;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;
import net.rosemarythyme.simplymore.entity.data.earthshatter.*;
import net.rosemarythyme.simplymore.item.SimplyMoreUniqueSwordItem;
import net.rosemarythyme.simplymore.item.interfaces.HudOverlayItem;
import net.rosemarythyme.simplymore.registry.item.ItemRegistry;
import net.rosemarythyme.simplymore.util.*;
import net.rosemarythyme.simplymore.util.data.FootfallParticles;
import net.rosemarythyme.simplymore.util.data.Sound;
import net.sweenus.simplyswords.api.WeaponAbilityActivationSource;
import net.sweenus.simplyswords.api.WeaponAbilityContext;
import net.sweenus.simplyswords.config.settings.ItemStackTooltipAppender;
import net.sweenus.simplyswords.config.settings.TooltipSettings;
import net.sweenus.simplyswords.item.interfaces.TwoHandedWeapon;
import net.sweenus.simplyswords.item.interfaces.UniqueWeaponActiveAbility;
import net.sweenus.simplyswords.registry.SoundRegistry;
import net.sweenus.simplyswords.util.Styles;

import java.util.*;
import java.util.stream.Collectors;

public class EarthshatterItem extends SimplyMoreUniqueSwordItem implements TwoHandedWeapon, HudOverlayItem, UniqueWeaponActiveAbility {
    public static final EarthshatterItem.EffectSettings SETTINGS = UNIQUE_CONFIG.earthshatter;

    public EarthshatterItem(ToolMaterial toolMaterial, int attackDamage, float attackSpeed) {
        super(toolMaterial, attackDamage, attackSpeed);
    }

    public enum GemType {
        NONE(Items.AIR, "none", 5, 5, new NoGemEffects(), Blocks.AIR, 0x0),
        IRON(Items.IRON_INGOT, "iron", 8, 5, new IronGemEffects(), Blocks.DEEPSLATE_IRON_ORE, 0xFFD4D7D9),
        LAPIS(Items.LAPIS_LAZULI, "lapis", 5, 5, new LapisGemEffects(), Blocks.DEEPSLATE_LAPIS_ORE, 0xFF26619C),
        DIAMOND(Items.DIAMOND, "diamond", 5, 5, new DiamondGemEffects(), Blocks.DEEPSLATE_DIAMOND_ORE, 0xFF2CBAA8),
        GOLD(Items.GOLD_INGOT, "gold", 5, 8, new GoldGemEffects(), Blocks.DEEPSLATE_GOLD_ORE, 0xFFFFD700),
        EMERALD(Items.EMERALD, "emerald", 5, 5, new EmeraldGemEffects(), Blocks.DEEPSLATE_EMERALD_ORE, 0xFF2CF632),
        REDSTONE(Items.REDSTONE, "redstone", 5, 5, new RedstoneGemEffects(), Blocks.DEEPSLATE_REDSTONE_ORE, 0xFFFF2020);

        public static final int ORES = 6;

        public final Item item;
        public final String id;
        public final float range;
        public final int health;
        public final GemEffects effects;
        public final BlockStateParticleEffect particle;
        public final int color;

        GemType(Item item, String id, float range, int health, GemEffects effects, Block block, int color) {
            this.item = item;
            this.id = id;
            this.range = range;
            this.health = health;
            this.effects = effects;
            this.particle = new BlockStateParticleEffect(ParticleTypes.BLOCK, block.getDefaultState());
            this.color = color;
        }

        public static GemType get(int ordinal) {
            if(ordinal < 0) return NONE;
            if(ordinal >= GemType.values().length) return NONE;

            return GemType.values()[ordinal];
        }
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        return useFromDefaultInput(world, user, hand);
    }

    @Override
    public boolean canActivate(WeaponAbilityContext context) {
        return context.actor().isAlive();
    }

    @Override
    public boolean activate(WeaponAbilityContext context) {
        List<OreChunkEntity> chunks = SummonUtils.getOwnedAbilities(context.actor(), OreChunkEntity.class)
                .stream().filter((chunk) -> chunk.getOwnerUUID().isPresent() && chunk.getOwnerUUID().get().equals(context.actor().getUuid())).collect(Collectors.toList());

        if(!chunks.isEmpty()) {
            return attemptChoose(context.actor(), chunks);
        }

        return attemptSpawn(context);
    }

    private boolean attemptChoose(LivingEntity user, List<OreChunkEntity> chunks) {
        Optional<Entity> target = TargetUtils.findTarget(user, 5, (entity -> entity instanceof OreChunkEntity chunk && chunk.canChoose(user)));
        if(target.isEmpty() || !(target.get() instanceof OreChunkEntity chunk)) return false;
        if(!chunk.canChoose(user)) return false;

        chunk.choose();
        chunks.remove(chunk);
        chunks.forEach(OreChunkEntity::unchosen);

        return true;
    }

    private boolean attemptSpawn(WeaponAbilityContext context) {
        if (context.activationSource() != WeaponAbilityActivationSource.PLAYER || SETTINGS.chunks == 1) {
            spawnSingleChunk(context.actor());
            return true;
        }

        AudioVisualUtils.playSound(context.world(), context.origin(), new Sound(SoundRegistry.ELEMENTAL_BOW_EARTH_SHOOT_IMPACT_01.get()));
        AudioVisualUtils.applyScreenshake(context.world(), context.origin(), context.actor(), 10, 1.2f, 10);

        spawnMultipleChunks(context.actor(), SETTINGS.chunks);
        return false;
    }

    public void spawnSingleChunk(LivingEntity actor) {
        GemType type = getRandomTypes(1).stream().findAny().orElse(GemType.NONE);
        if(type == GemType.NONE) return;

        OreChunkEntity entity = spawnChunk(actor, type, actor.getYaw());
        entity.setAge(0);
        entity.choose();
    }

    public void spawnMultipleChunks(LivingEntity actor, int number) {
        List<GemType> types = getRandomTypes(number).stream().toList();

        float half = (types.size() / 2f) - 0.5f;
        for(int i = 0; i < types.size(); i++) {
            GemType type = types.get(i);
            float angle = actor.getYaw() + (60f * (i - half));

            spawnChunk(actor, type, angle);
        }
    }

    private OreChunkEntity spawnChunk(LivingEntity actor, GemType type, float angle) {
        Vec3d pos = EntityUtils.rangeAroundPoint(actor.getPos().offset(Direction.UP, 2), actor, angle, 2.5f);

        OreChunkEntity entity = new OreChunkEntity(actor, pos, type);
        SummonUtils.spawnAbility(entity, actor, true);

        return entity;
    }

    public Set<GemType> getRandomTypes(int number) {
        List<GemType> values = new ArrayList<>(Arrays.asList(GemType.values()));
        values.remove(GemType.NONE);

        Collections.shuffle(values);
        return new HashSet<>(values.subList(0, Math.min(number, values.size())));
    }

    @Override
    public int getActivationCooldownTicks(ItemStack stack, WeaponAbilityContext context) {
        return SETTINGS.cooldown;
    }

    @Override
    protected void onHit(ItemStack stack, LivingEntity target, LivingEntity attacker, ServerWorld world, int consecutiveHits, boolean isFirstInTick) {
        if(!isFirstInTick || !MathUtils.chance(attacker, SETTINGS.chance)) return;
        if(SummonUtils.getOwnedEntities(attacker, GemstoneEntity.class).size() >= SETTINGS.maximumGemstones) return;

        BlockPos pos = MathUtils.getPositionsOnFloor(world, attacker.getBlockPos(), 5, 3, 2, 1).stream().findAny().orElse(target.getBlockPos());
        SummonUtils.spawnAbility(new GemstoneEntity(attacker, pos.toCenterPos().offset(Direction.UP, 0.5f)), attacker);

        AudioVisualUtils.dustPillar(world, pos);
        AudioVisualUtils.applyScreenshake(world, pos.toCenterPos(), attacker, 10, 2, 5);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        if(world.getTime() % SETTINGS.consumeInterval != 0) return;
        if(!(entity instanceof LivingEntity livingEntity)) return;

        if(livingEntity instanceof PlayerEntity player && !player.getHungerManager().isNotFull()) return;

        List<GemstoneEntity> gems = SummonUtils.getOwnedAbilities(livingEntity, GemstoneEntity.class);
        if(gems.isEmpty()) return;

        gems.getFirst().startConsumption();
    }

    public static void redstoneExplosion(LivingEntity exploder, LivingEntity owner) {
        AudioVisualUtils.playSound(owner.getWorld(), exploder.getPos(), new Sound(SoundEvents.ENTITY_GENERIC_EXPLODE.value()));
        AudioVisualUtils.particleAroundEntity(exploder, ParticleTypes.EXPLOSION, 1, 0f, 0f);
        TargetUtils.cubeSelect(owner, exploder.getPos(), EarthshatterItem.SETTINGS.redstone.range, TargetUtils.TargetType.ENEMIES)
                .damage(EarthshatterItem.SETTINGS.redstone.damage, owner.getDamageSources().explosion(exploder, owner));
    }

    @Override
    public FootfallParticles getFootfalls() {
        return new FootfallParticles(ParticleTypes.ASH);
    }

    @Override
    public void appendTooltip(ItemStack itemStack, TooltipContext tooltipContext, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal(""));
        tooltip.add(Text.translatable("item.simplymore.earthshatter.tooltip1").setStyle(Styles.ABILITY));
        tooltip.add(Text.translatable("item.simplymore.earthshatter.tooltip2").setStyle(Styles.TEXT));
        tooltip.add(Text.literal(""));
        tooltip.add(Text.translatable("item.simplyswords.onrightclickheld").setStyle(Styles.RIGHT_CLICK));
        tooltip.add(Text.translatable("item.simplymore.earthshatter.tooltip3").setStyle(Styles.TEXT));
        tooltip.add(Text.literal(""));
        tooltip.add(Text.translatable("item.simplymore.earthshatter.tooltip4").setStyle(Styles.TEXT));
        tooltip.add(Text.literal(""));
        tooltip.add(Text.translatable("item.simplymore.earthshatter.tooltip5").setStyle(Styles.TEXT));

        super.appendTooltip(itemStack, tooltipContext, tooltip, type);
    }

    public static class EffectSettings extends TooltipSettings {
        public EffectSettings() {
            super(new ItemStackTooltipAppender(ItemRegistry.EARTHSHATTER));
        }

        @ValidatedInt.Restrict(min = 0)
        public int cooldown = 1000;
        @ValidatedInt.Restrict(min = 0)
        public int duration = 700;
        @ValidatedInt.Restrict(min = 1, max = GemType.ORES)
        public int chunks = 3;
        @ValidatedFloat.Restrict(min = 0f, max = 1f)
        public float chance = 0.3f;
        @ValidatedInt.Restrict(min = 0)
        public int maximumGemstones = 5;
        @ValidatedInt.Restrict(min = 0)
        public int consumeInterval = 80;
        @ValidatedInt.Restrict(min = 0)
        public int gemstoneLifespan = 2400;
        @ValidatedInt.Restrict(min = 0)
        public int gemstoneHunger = 4;
        @ValidatedFloat.Restrict(min = 0f)
        public float damage = 10f;

        public DiamondEffectSettings diamond = new DiamondEffectSettings();
        public EmeraldEffectSettings emerald = new EmeraldEffectSettings();
        public IronEffectSettings iron = new IronEffectSettings();
        public GoldEffectSettings gold = new GoldEffectSettings();
        public LapisEffectSettings lapis = new LapisEffectSettings();
        public RedstoneEffectSettings redstone = new RedstoneEffectSettings();

        public static class DiamondEffectSettings extends TooltipSettings {
            @ValidatedInt.Restrict(min = 0)
            public int duration = 240;
            @ValidatedInt.Restrict(min = 0)
            public int auraSpeed = 2;
            @ValidatedInt.Restrict(min = 0)
            public int auraHaste = 0;
            @ValidatedInt.Restrict(min = 0)
            public int breakSpeed = 4;
            @ValidatedInt.Restrict(min = 0)
            public int breakHaste = 2;
            @ValidatedInt.Restrict(min = 0)
            public int trailLifespan = 40;
            @ValidatedFloat.Restrict(min = 0f)
            public float trailWidth = 1.25f;
        }

        public static class EmeraldEffectSettings extends TooltipSettings {
            @ValidatedInt.Restrict(min = 0)
            public int duration = 300;
            @ValidatedFloat.Restrict(min = 0f)
            public float auraCritDamage = 0.5f;
            @ValidatedInt.Restrict(min = 0)
            public int auraJumpBoost = 2;
            @ValidatedFloat.Restrict(min = 0f)
            public float hitKnockup = 0.8f;
            @ValidatedFloat.Restrict(min = 0f)
            public float breakKnockback = 1.8f;
        }

        public static class IronEffectSettings extends TooltipSettings {
            @ValidatedInt.Restrict(min = 0)
            public int duration = 300;
            @ValidatedInt.Restrict(min = 0)
            public int auraResistance = 2;
            @ValidatedInt.Restrict(min = 0)
            public int auraSlow = 0;
            @ValidatedInt.Restrict(min = 0)
            public int sunderedArmor = 35;
            @ValidatedInt.Restrict(min = 0)
            public int hitDuration = 120;
            @ValidatedFloat.Restrict(min = 0f)
            public float damage = 15f;
        }

        public static class GoldEffectSettings extends TooltipSettings {
            @ValidatedInt.Restrict(min = 0)
            public int duration = 240;
            @ValidatedInt.Restrict(min = 0)
            public int auraRegen = 1;
            @ValidatedInt.Restrict(min = 0)
            public int hitDuration = 80;
            @ValidatedFloat.Restrict(min = 0f)
            public float heal = 4f;
            @ValidatedInt.Restrict(min = 0)
            public int breakDuration = 100;
            @ValidatedInt.Restrict(min = 0)
            public int breakWeakness = 2;
        }

        public static class LapisEffectSettings extends TooltipSettings {
            @ValidatedInt.Restrict(min = 0)
            public int duration = 120;
            @ValidatedInt.Restrict(min = 0)
            public int auraBoost = 1;
            @ValidatedInt.Restrict(min = 0)
            public int auraDeficit = 0;
            @ValidatedInt.Restrict(min = 0)
            public int additionalBoostAndDeficit = 1;
            @ValidatedInt.Restrict(min = 0)
            public int hitDuration = 80;
        }

        public static class RedstoneEffectSettings extends TooltipSettings {
            @ValidatedInt.Restrict(min = 0)
            public int duration = 240;
            @ValidatedFloat.Restrict(min = 0f)
            public float range = 2.5f;
            @ValidatedFloat.Restrict(min = 0f)
            public float damage = 8f;
            @ValidatedInt.Restrict(min = 0)
            public int strengthOnHit = 1;
            @ValidatedInt.Restrict(min = 0)
            public int strengthOnBreak = 2;
        }
    }
}
