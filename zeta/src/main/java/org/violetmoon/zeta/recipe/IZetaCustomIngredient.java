package org.violetmoon.zeta.recipe;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.minecraft.world.item.ItemStack;
import org.violetmoon.zeta.Zeta;

import java.util.List;
import java.util.stream.Stream;

public interface IZetaCustomIngredient extends CustomIngredient {
	@Override
	boolean test(ItemStack stack);

	Stream<ItemStack> getItems();

	boolean isSimple();

	@Override
	default List<ItemStack> getMatchingStacks() {
		return getItems().toList();
	}

	@Override
	default boolean requiresTesting() {
		return !isSimple();
	}

	Zeta getZeta();
}
