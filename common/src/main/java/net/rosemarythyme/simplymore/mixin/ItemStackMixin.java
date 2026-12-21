package net.rosemarythyme.simplymore.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.item.ItemStack;
import net.rosemarythyme.simplymore.registry.item.ItemComponentRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    @ModifyReturnValue(method = "isEnchantable", at = @At("RETURN"))
    public boolean simplymore$preventEnchant(boolean original) {
        ItemStack stack = (ItemStack) (Object) this;

        return original && !stack.contains(ItemComponentRegistry.INCREASE_ENCHANTMENTS.value());
    }
}
