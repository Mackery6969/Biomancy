package com.github.elenterius.biomancy.mixin;

import com.github.elenterius.biomancy.item.armor.LivingArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SmithingTrimRecipe.class)
public abstract class SmithingTrimRecipeMixin {

	@Inject(method = "matches(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/world/level/Level;)Z", at = @At(value = "HEAD"), cancellable = true)
	private void onMatches(SmithingRecipeInput input, Level level, CallbackInfoReturnable<Boolean> cir) {
		if (input.base().getItem() instanceof LivingArmorItem) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "isBaseIngredient", at = @At(value = "HEAD"), cancellable = true)
	private void onIsBaseIngredient(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (stack.getItem() instanceof LivingArmorItem) {
			cir.setReturnValue(false);
		}
	}

}
