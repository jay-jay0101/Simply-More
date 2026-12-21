package net.rosemarythyme.simplymore.entity.data.earthshatter;

import net.minecraft.entity.LivingEntity;
import net.rosemarythyme.simplymore.entity.OreChunkEntity;
import net.rosemarythyme.simplymore.util.data.TargetList;

public abstract class GemEffects {
    public float onHit(OreChunkEntity chunk, LivingEntity owner, LivingEntity target) {
        return 10f;
    }

    public void tick(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {}

    public void onBreak(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {}

    public void whenHit(OreChunkEntity chunk, LivingEntity owner, TargetList inRadius) {}
}
