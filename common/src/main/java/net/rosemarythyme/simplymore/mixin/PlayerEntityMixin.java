package net.rosemarythyme.simplymore.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.rosemarythyme.simplymore.item.uniques.EarthshatterItem;
import net.rosemarythyme.simplymore.registry.StatusEffectRegistry;
import net.rosemarythyme.simplymore.util.EntityUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
	@ModifyVariable(at = @At("HEAD"), method = "applyDamage", argsOnly = true, ordinal = 0)
	private float simplymore$modifyDamageTaken(float original, DamageSource source) {
		LivingEntity livingEntity = (LivingEntity) (Object) this;

		return EntityUtils.modifyDamageTaken(livingEntity, source, original);
	}

	@ModifyArg(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;damage(Lnet/minecraft/entity/damage/DamageSource;F)Z"), index = 1)
	private float simplymore$modifyCritMultiplier(float original, @Local(ordinal = 2) boolean flag3) {
		if(!flag3) return original;

		PlayerEntity player = (PlayerEntity) (Object) this;
		if(player.hasStatusEffect(StatusEffectRegistry.getReference(StatusEffectRegistry.CRITICAL_BOOST))) {
			return original * (1 + EarthshatterItem.SETTINGS.emerald.auraCritDamage);
		}

		return original;
	}
}