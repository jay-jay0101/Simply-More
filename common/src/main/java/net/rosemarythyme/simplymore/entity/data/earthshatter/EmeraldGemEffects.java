package net.rosemarythyme.simplymore.entity.data.earthshatter;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.registry.StatusEffectRegistry;
import net.rosemarythyme.simplymore.util.TargetUtils;
import net.rosemarythyme.simplymore.util.data.TargetList;

public class EmeraldGemEffects extends GemEffects {
    @Override
    public void tick(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ALLIES_AND_USER)
                .applyEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.CRITICAL_BOOST), 20, 0)
                .applyEffect(StatusEffects.JUMP_BOOST, 20, EarthshatterItem.SETTINGS.emerald.auraJumpBoost);
    }

    @Override
    public void onBreak(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {
        inRadius.filterByTargetType(owner, TargetUtils.TargetType.ENEMIES)
                .knockback(chunk.getPos(), EarthshatterItem.SETTINGS.emerald.breakKnockback);
    }

    @Override
    public float onHit(OreChunkEntity chunk, LivingEntity owner, LivingEntity target) {
        target.addVelocity(0, EarthshatterItem.SETTINGS.emerald.hitKnockup, 0);
        return super.onHit(chunk, owner, target);
    }
}
