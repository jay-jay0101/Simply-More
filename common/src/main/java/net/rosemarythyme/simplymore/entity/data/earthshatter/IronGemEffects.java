package net.rosemarythyme.simplymore.entity.data.earthshatter;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.util.TargetUtils;
import net.rosemarythyme.simplymore.util.data.TargetList;
import net.sweenus.simplyswords.registry.EffectRegistry;

public class IronGemEffects extends GemEffects {
    @Override
    public void tick(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ENEMIES)
                .applyEffect(StatusEffects.SLOWNESS, 20, EarthshatterItem.SETTINGS.iron.auraSlow);

        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffects.RESISTANCE, 20, EarthshatterItem.SETTINGS.iron.auraResistance);
    }

    @Override
    public float onHit(OreChunkEntity chunk, LivingEntity owner, LivingEntity target) {
        return EarthshatterItem.SETTINGS.iron.damage;
    }

    @Override
    public void onBreak(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ENEMIES)
                .incrementEffect(EffectRegistry.getReference(EffectRegistry.SUNDERED_ARMOR), EarthshatterItem.SETTINGS.iron.hitDuration, EarthshatterItem.SETTINGS.iron.sunderedArmor, 100);
    }
}
