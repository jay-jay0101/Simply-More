package net.rosemarythyme.simplymore.entity.data.earthshatter;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.util.TargetUtils;
import net.rosemarythyme.simplymore.util.data.TargetList;

public class GoldGemEffects extends GemEffects {
    @Override
    public void tick(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyDurationDependantEffect(StatusEffects.REGENERATION, 30, EarthshatterItem.SETTINGS.gold.auraRegen);
    }

    @Override
    public void whenHit(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffects.ABSORPTION, EarthshatterItem.SETTINGS.gold.hitDuration, 0);
    }

    @Override
    public void onBreak(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .heal(EarthshatterItem.SETTINGS.gold.heal);

        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ENEMIES)
                .applyEffect(StatusEffects.WEAKNESS, EarthshatterItem.SETTINGS.gold.breakDuration, EarthshatterItem.SETTINGS.gold.breakWeakness);
    }
}
