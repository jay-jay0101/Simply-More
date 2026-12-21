package net.rosemarythyme.simplymore.world;

import net.minecraft.component.ComponentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.rosemarythyme.simplymore.registry.StatusEffectRegistry;
import net.rosemarythyme.simplymore.registry.item.ItemComponentRegistry;
import net.rosemarythyme.simplymore.util.InventoryUtils;

public class EnchantmentLevelManager {
    private static final ComponentType<Integer> ENCHANTMENT_COMPONENT = ItemComponentRegistry.INCREASE_ENCHANTMENTS.get();
    private static int time = 0;

    public static void tick(MinecraftServer server) {
        time = (time + 1) % 15;
        if(time != 0) return;

        server.getWorlds().forEach(EnchantmentLevelManager::iterateOverWorld);
    }

    private static void iterateOverWorld(ServerWorld world) {
        for(Entity entity : world.iterateEntities()) {
            if(!(entity instanceof LivingEntity livingEntity)) continue;
            int addition = 0;

            StatusEffectInstance upInstance = livingEntity.getStatusEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.ENCHANTMENT_BOOST));
            if(upInstance != null) addition += upInstance.getAmplifier() + 1;

            StatusEffectInstance downInstance = livingEntity.getStatusEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.ENCHANTMENT_DEFICIT));
            if(downInstance != null) addition -= downInstance.getAmplifier() + 1;

            final int value = addition;
            InventoryUtils.getEntireInventory(livingEntity).forEach(stack -> setStack(stack, value));
        }
    }

    private static void setStack(ItemStack stack, int value) {
        if(!stack.getItem().isEnchantable(stack)) return;
        Integer stackValue = stack.get(ENCHANTMENT_COMPONENT);

        if(value == 0) {
            if(stackValue != null) stack.remove(ENCHANTMENT_COMPONENT);
            return;
        }

        if(stackValue != null && stackValue == value) return;
        stack.set(ENCHANTMENT_COMPONENT, value);
    }
}
