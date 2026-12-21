package net.rosemarythyme.simplymore.entity.data.earthshatter;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.rosemarythyme.simplymore.entity.DiamondTrailEntity;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.util.SummonUtils;
import net.rosemarythyme.simplymore.util.TargetUtils;
import net.rosemarythyme.simplymore.util.data.TargetList;

public class DiamondGemEffects extends GemEffects {
    @Override
    public void tick(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffects.HASTE, 20, EarthshatterItem.SETTINGS.diamond.auraHaste)
                .applyEffect(StatusEffects.SPEED, 20, EarthshatterItem.SETTINGS.diamond.auraSpeed);

        if(chunk.getAge() % 2 == 0 && chunk.getVelocity().horizontalLength() >= 0.2f) {
            SummonUtils.spawnAbility(new DiamondTrailEntity(owner, chunk.getPos()), owner);
        }
    }

    @Override
    public void onBreak(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffects.HASTE, 20, EarthshatterItem.SETTINGS.diamond.breakHaste)
                .applyEffect(StatusEffects.SPEED, 20, EarthshatterItem.SETTINGS.diamond.breakSpeed);
    }
}
