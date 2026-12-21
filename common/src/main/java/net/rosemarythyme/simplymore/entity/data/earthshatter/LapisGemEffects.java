package net.rosemarythyme.simplymore.entity.data.earthshatter;

import net.minecraft.entity.LivingEntity;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.registry.StatusEffectRegistry;
import net.rosemarythyme.simplymore.util.TargetUtils;
import net.rosemarythyme.simplymore.util.data.TargetList;

public class LapisGemEffects extends GemEffects {
    @Override
    public void tick(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ENEMIES)
                .applyEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.ENCHANTMENT_DEFICIT), 20, EarthshatterItem.SETTINGS.lapis.auraDeficit);

        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.ENCHANTMENT_BOOST), 20, EarthshatterItem.SETTINGS.lapis.auraBoost);
    }

    @Override
    public void whenHit(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        int boost = EarthshatterItem.SETTINGS.lapis.additionalBoostAndDeficit;

        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ENEMIES)
                .applyEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.ENCHANTMENT_DEFICIT), EarthshatterItem.SETTINGS.lapis.hitDuration, EarthshatterItem.SETTINGS.lapis.auraDeficit + boost);

        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.ENCHANTMENT_BOOST), EarthshatterItem.SETTINGS.lapis.hitDuration, EarthshatterItem.SETTINGS.lapis.auraBoost + boost);
    }

    @Override
    public void onBreak(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ENEMIES)
                .applyEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.ENCHANTMENT_DEFICIT), EarthshatterItem.SETTINGS.lapis.hitDuration, 255);
    }
}
