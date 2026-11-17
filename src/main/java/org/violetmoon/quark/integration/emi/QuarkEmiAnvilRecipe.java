package org.violetmoon.quark.integration.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * An anvil combination with a fixed result (EMI's API has no anvil recipe class): the ancient tome upgrades and the
 * repairs that Quark changes, like the anvil recipes of the JEI plugin. Laid out like EMI's own anvil recipes.
 */
public class QuarkEmiAnvilRecipe extends BasicEmiRecipe {

	private final EmiIngredient left;
	private final EmiIngredient right;
	private final EmiStack output;

	public QuarkEmiAnvilRecipe(ResourceLocation id, ItemStack left, ItemStack right, ItemStack output) {
		super(VanillaEmiRecipeCategories.ANVIL_REPAIRING, id, 125, 18);
		this.left = EmiStack.of(left);
		this.right = EmiStack.of(right);
		this.output = EmiStack.of(output);
		inputs.add(this.left);
		inputs.add(this.right);
		outputs.add(this.output);
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		widgets.addTexture(EmiTexture.PLUS, 27, 3);
		widgets.addTexture(EmiTexture.EMPTY_ARROW, 75, 1);
		widgets.addSlot(left, 0, 0);
		widgets.addSlot(right, 49, 0);
		widgets.addSlot(output, 107, 0).recipeContext(this);
	}
}
