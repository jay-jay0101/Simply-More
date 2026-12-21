package net.rosemarythyme.simplymore.entity.data.earthshatter;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.util.TargetUtils;
import net.rosemarythyme.simplymore.util.data.TargetList;

public class RedstoneGemEffects extends GemEffects {
    @Override
    public void whenHit(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        EarthshatterItem.redstoneExplosion(chunk, owner);
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffects.STRENGTH, EarthshatterItem.SETTINGS.redstone.duration, EarthshatterItem.SETTINGS.redstone.strengthOnHit);
    }

    @Override
    public float onHit(OreChunkEntity chunk, LivingEntity owner, LivingEntity target) {
        EarthshatterItem.redstoneExplosion(chunk, owner);
        return super.onHit(chunk, owner, target);
    }

    @Override
    public void onBreak(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffects.STRENGTH, EarthshatterItem.SETTINGS.redstone.duration, EarthshatterItem.SETTINGS.redstone.strengthOnBreak);
    }
}
