package net.rosemarythyme.simplymore.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.component.ComponentHolder;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.rosemarythyme.simplymore.registry.item.ItemComponentRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ComponentHolder.class)
public interface ComponentHolderMixin {
    @Shadow ComponentMap getComponents();

    @ModifyReturnValue(method = "get", at= @At("RETURN"))
    private <T> T simplymore$modifyEnchantmentLevel(T original, ComponentType<? extends T> type) {
        return simplymore$modifyEnchantmentComponent(original, type);
    }

    @ModifyReturnValue(method = "getOrDefault", at= @At("RETURN"))
    private <T> T simplymore$modifyEnchantmentLevelOrDefault(T original, ComponentType<? extends T> type) {
        return simplymore$modifyEnchantmentComponent(original, type);
    }

    @Unique
    private <T> T simplymore$modifyEnchantmentComponent(T original, ComponentType<? extends T> type) {
        if(type == DataComponentTypes.ENCHANTMENTS) {
            Integer component = this.getComponents().get(ItemComponentRegistry.INCREASE_ENCHANTMENTS.value());
            if(component != null) {
                //noinspection unchecked
                return (T) simplymore$addToEnchantmentLevels((ItemEnchantmentsComponent) original, component);
            }
        }

        return original;
    }

    @Unique
    private static ItemEnchantmentsComponent simplymore$addToEnchantmentLevels(ItemEnchantmentsComponent component, int value) {
        component.getEnchantmentEntries();

        ItemEnchantmentsComponent.Builder builder = new ItemEnchantmentsComponent.Builder(component);
        component.enchantments.forEach((enchantment, level) -> builder.set(enchantment, level + value));

        return builder.build();
    }
}
