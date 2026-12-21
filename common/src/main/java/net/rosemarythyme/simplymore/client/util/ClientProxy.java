package net.rosemarythyme.simplymore.client.util;

import net.minecraft.entity.LivingEntity;
import net.rosemarythyme.simplymore.client.world.ClientActiveAbilityManager;

public class ClientProxy {
    public static boolean ClientStatueSnapshot$isPlayer(Class<? extends LivingEntity> clazz) {
        return ClientStatueSnapshot.isPlayer(clazz);
    }

    public static LivingEntity ClientStatueSnapshot$snapshotPlayer(LivingEntity player) throws ReflectiveOperationException {
        return ClientStatueSnapshot.snapshotPlayer(player);
    }

    public static boolean ClientActiveAbilityManager$isStunned(LivingEntity entity) {
        return ClientActiveAbilityManager.CLIENT.isStatue(entity);
    }
}
