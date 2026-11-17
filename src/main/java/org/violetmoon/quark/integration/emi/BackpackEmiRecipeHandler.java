package org.violetmoon.quark.integration.emi;

import java.util.ArrayList;
import java.util.List;

import org.violetmoon.quark.addons.oddities.inventory.BackpackMenu;

import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import net.minecraft.world.inventory.Slot;

/**
 * Lets EMI fill the 2x2 crafting grid of the backpack inventory, like the player inventory's (the JEI plugin's
 * BackpackRecipeTransferHandler). BackpackMenu: slot 0 is the crafting result, 1-4 the grid, 9-44 the player's
 * inventory and hotbar.
 */
public class BackpackEmiRecipeHandler implements StandardRecipeHandler<BackpackMenu> {

	@Override
	public List<Slot> getInputSources(BackpackMenu menu) {
		List<Slot> slots = new ArrayList<>();
		for(int i = 1; i <= 4; i++)
			slots.add(menu.getSlot(i));
		for(int i = 9; i < 45; i++)
			slots.add(menu.getSlot(i));
		return slots;
	}

	@Override
	public List<Slot> getCraftingSlots(BackpackMenu menu) {
		List<Slot> slots = new ArrayList<>();
		for(int i = 1; i <= 4; i++)
			slots.add(menu.getSlot(i));
		return slots;
	}

	@Override
	public List<Slot> getCraftingSlots(EmiRecipe recipe, BackpackMenu menu) {
		if(recipe instanceof EmiCraftingRecipe crafting && crafting.shapeless)
			return getCraftingSlots(menu);

		// shaped recipes are laid out on a 3x3 grid: map its top left 2x2 onto the backpack's grid
		List<Slot> slots = new ArrayList<>();
		for(int i = 0; i < 9; i++) {
			int x = i % 3, y = i / 3;
			slots.add(x < 2 && y < 2 ? menu.getSlot(1 + x + y * 2) : null);
		}
		return slots;
	}

	@Override
	public Slot getOutputSlot(BackpackMenu menu) {
		return menu.getSlot(0);
	}

	@Override
	public boolean supportsRecipe(EmiRecipe recipe) {
		return recipe.getCategory() == VanillaEmiRecipeCategories.CRAFTING && recipe.supportsRecipeTree()
			&& recipe instanceof EmiCraftingRecipe crafting && crafting.canFit(2, 2);
	}
}
