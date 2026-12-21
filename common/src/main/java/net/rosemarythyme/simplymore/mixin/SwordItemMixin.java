package net.rosemarythyme.simplymore.mixin;

import net.minecraft.component.type.ToolComponent;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.tag.BlockTags;
import net.rosemarythyme.simplymore.util.data.SimplyMoreToolMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;

@Mixin(SwordItem.class)
public abstract class SwordItemMixin {
    @Invoker("createToolComponent")
    private static ToolComponent simplymore$createToolComponent() {
        throw new AssertionError();
    }

    @Redirect(at = @At(value = "INVOKE", target = "Lnet/minecraft/item/SwordItem;createToolComponent()Lnet/minecraft/component/type/ToolComponent;"), method = "<init>")
    private static ToolComponent simplymore$addPickaxe(ToolMaterial material) {
        ToolComponent sword = simplymore$createToolComponent();
        if(material == SimplyMoreToolMaterial.SIMPLY_MORE_PICKAXE_UNIQUE) {
            ToolComponent pickaxe = material.createComponent(BlockTags.PICKAXE_MINEABLE);
            List<ToolComponent.Rule> rules = new ArrayList<>(sword.rules());
            rules.addAll(pickaxe.rules());

            return new ToolComponent(rules, 1f, 1);
        }

        return sword;
    }
}
