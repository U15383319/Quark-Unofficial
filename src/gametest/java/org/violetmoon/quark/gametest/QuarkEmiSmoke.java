package org.violetmoon.quark.gametest;

import org.jetbrains.annotations.Nullable;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * The EMI side of QuarkClientSmoke (only loaded when EMI is installed): the "emi-..." steps, which look at what Quark's
 * and Zeta's EMI plugins registered. EMI loads its plugins in the background after joining a world, so the checks
 * fail until it is done (they are retried).
 */
final class QuarkEmiSmoke {

	private QuarkEmiSmoke() { }

	/**
	 * Runs an "emi-..." action step.
	 */
	static void act(Minecraft mc, String[] a) {
		switch(a[0]) {
			// opens the inventory with the given text in EMI's search box
			case "emi-search" -> {
				mc.setScreen(new InventoryScreen(mc.player));
				EmiApi.setSearchText(a.length > 1 ? a[1] : "");
			}
			case "emi-uses" -> EmiApi.displayUses(EmiStack.of(item(a[1])));
			case "emi-recipes" -> EmiApi.displayRecipes(EmiStack.of(item(a[1])));
			case "emi-category" -> EmiApi.displayRecipeCategory(category(a[1]));
			default -> throw new IllegalArgumentException("unknown step " + a[0]);
		}
	}

	/**
	 * Checks an "expect-emi-..." step; null if it holds, otherwise what was seen.
	 */
	static @Nullable String check(String[] a) {
		var recipes = EmiApi.getRecipeManager();
		if(recipes == null || recipes.getRecipes().isEmpty())
			return "EMI has not loaded its recipes yet";
		return switch(a[0]) {
			case "expect-emi-category" -> category(a[1]) != null ? null : "no such category";
			// the item has an information page (Quark's hints)
			case "expect-emi-info" -> {
				Item item = item(a[1]);
				boolean found = recipes.getRecipes(VanillaEmiRecipeCategories.INFO).stream()
					.anyMatch(r -> r.getInputs().stream().anyMatch(i -> i.getEmiStacks().stream().anyMatch(s -> s.getItemStack().is(item))));
				yield found ? null : "no information page";
			}
			// exactly N information pages (with JEI installed too, its plugins must not add them a second time)
			case "expect-emi-info-count" -> {
				Item item = item(a[1]);
				long pages = recipes.getRecipes(VanillaEmiRecipeCategories.INFO).stream()
					.filter(r -> r.getInputs().stream().anyMatch(i -> i.getEmiStacks().stream().anyMatch(s -> s.getItemStack().is(item))))
					.count();
				yield pages == Long.parseLong(a[2]) ? null : pages + " page(s)";
			}
			// exactly N categories with this id
			case "expect-emi-category-count" -> {
				ResourceLocation id = ResourceLocation.parse(a[1]);
				long count = recipes.getCategories().stream().filter(c -> c.getId().equals(id)).count();
				yield count == Long.parseLong(a[2]) ? null : count + " categories";
			}
			case "expect-emi-visible", "expect-emi-hidden" -> {
				Item item = item(a[1]);
				boolean listed = EmiApi.getIndexStacks().stream().anyMatch(s -> s.getItemStack().is(item));
				yield listed == a[0].equals("expect-emi-visible") ? null : (listed ? "listed" : "not listed");
			}
			// a recipe with this id exists
			case "expect-emi-recipe" -> recipes.getRecipe(ResourceLocation.parse(a[1])) != null ? null : "no such recipe";
			// the item is a workstation of the category
			case "expect-emi-workstation" -> {
				EmiRecipeCategory category = category(a[1]);
				if(category == null)
					yield "no such category";
				Item item = item(a[2]);
				yield recipes.getWorkstations(category).stream().anyMatch(i -> i.getEmiStacks().stream().anyMatch(s -> s.getItemStack().is(item)))
					? null : "not a workstation";
			}
			default -> throw new IllegalArgumentException("unknown check " + a[0]);
		};
	}

	private static @Nullable EmiRecipeCategory category(String id) {
		ResourceLocation location = ResourceLocation.parse(id);
		return EmiApi.getRecipeManager().getCategories().stream().filter(c -> c.getId().equals(location)).findFirst().orElse(null);
	}

	private static Item item(String id) {
		return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
	}
}
