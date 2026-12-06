package org.violetmoon.zetaimplfabric.mixin.hook;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NeoForge patches SimpleCookingSerializer to use ItemStack.STRICT_CODEC instead of ItemStack.STRICT_SINGLE_ITEM_CODEC
 * so smelting/cooking recipes can output more than 1 item (e.g. Quark's bone -> 3 bone meal smelting recipe).
 */
@Mixin(SimpleCookingSerializer.class)
public abstract class SimpleCookingSerializerMixin<T extends AbstractCookingRecipe> {

	@Shadow
	@Final
	@Mutable
	private MapCodec<T> codec;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void zeta$allowMultiCountResult(AbstractCookingRecipe.Factory<T> factory, int defaultCookingTime, CallbackInfo ci) {
		this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.optionalFieldOf("group", "").forGetter(AbstractCookingRecipe::getGroup),
			CookingBookCategory.CODEC.fieldOf("category").orElse(CookingBookCategory.MISC).forGetter(AbstractCookingRecipe::category),
			Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.getIngredients().getFirst()),
			ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.getResultItem(null)),
			Codec.FLOAT.fieldOf("experience").orElse(0.0F).forGetter(AbstractCookingRecipe::getExperience),
			Codec.INT.fieldOf("cookingtime").orElse(defaultCookingTime).forGetter(AbstractCookingRecipe::getCookingTime)
		).apply(instance, factory::create));
	}
}
