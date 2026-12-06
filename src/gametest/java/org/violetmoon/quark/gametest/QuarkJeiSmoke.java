package org.violetmoon.quark.gametest;

import org.jetbrains.annotations.Nullable;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The JEI side of QuarkClientSmoke (only loaded when JEI is installed): a JEI plugin that keeps the JEI runtime, and
 * the "jei-..." steps, which look at what Quark's and Zeta's JEI plugins registered.
 */
public class QuarkJeiSmoke implements IModPlugin {

	private static @Nullable IJeiRuntime runtime;

	@Override
	public ResourceLocation getPluginUid() {
		return ResourceLocation.fromNamespaceAndPath("quark-gametest", "smoke");
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
		runtime = jeiRuntime;
	}

	@Override
	public void onRuntimeUnavailable() {
		runtime = null;
	}

	/**
	 * Runs a "jei-..." action step.
	 */
	static void act(Minecraft mc, String[] a) {
		IJeiRuntime jei = runtime();
		switch(a[0]) {
			// opens the inventory with the given text in JEI's search box
			case "jei-search" -> {
				mc.setScreen(new InventoryScreen(mc.player));
				jei.getIngredientFilter().setFilterText(a.length > 1 ? a[1] : "");
			}
			// opens JEI's "uses" (INPUT) or "recipes" (OUTPUT) of an item
			case "jei-uses", "jei-recipes" -> {
				var role = a[0].equals("jei-uses") ? RecipeIngredientRole.INPUT : RecipeIngredientRole.OUTPUT;
				jei.getRecipesGui().show(jei.getJeiHelpers().getFocusFactory().createFocus(role, VanillaTypes.ITEM_STACK, new ItemStack(item(a[1]))));
			}
			// opens all recipes of a recipe category
			case "jei-category" -> jei.getRecipesGui().showTypes(java.util.List.of(jei.getRecipeManager().getRecipeType(ResourceLocation.parse(a[1])).orElseThrow()));
			default -> throw new IllegalArgumentException("unknown step " + a[0]);
		}
	}

	/**
	 * Checks a "expect-jei-..." step; null if it holds, otherwise what was seen.
	 */
	static @Nullable String check(String[] a) {
		if(runtime == null)
			return "JEI runtime not available";
		IJeiRuntime jei = runtime;
		return switch(a[0]) {
			// a recipe category with this id exists
			case "expect-jei-category" -> jei.getRecipeManager().createRecipeCategoryLookup().get()
				.anyMatch(c -> c.getRecipeType().getUid().equals(ResourceLocation.parse(a[1]))) ? null : "no such category";
			// the item has an information page (Quark's hints) with translated preamble (no raw hint.preamble key)
			case "expect-jei-info" -> {
				Item item = item(a[1]);
				var matches = jei.getRecipeManager().createRecipeLookup(RecipeTypes.INFORMATION).get()
					.filter(r -> r.getIngredients().stream().anyMatch(i -> i.getItemStack().map(s -> s.is(item)).orElse(false)))
					.toList();
				if(matches.isEmpty())
					yield "no information page";
				for(var r : matches) {
					if(r.getDescription().stream().anyMatch(t -> t.getString().contains("hint.preamble")))
						yield "raw untranslated hint.preamble key in info page";
				}
				yield null;
			}
			// the item is in (visible) or not in (hidden) JEI's ingredient list
			case "expect-jei-visible", "expect-jei-hidden" -> {
				Item item = item(a[1]);
				boolean listed = jei.getIngredientManager().getAllIngredients(VanillaTypes.ITEM_STACK).stream().anyMatch(s -> s.is(item));
				yield listed == a[0].equals("expect-jei-visible") ? null : (listed ? "listed" : "not listed");
			}
			// at least N recipes of a category (anvil recipes etc.)
			case "expect-jei-recipes" -> {
				var type = jei.getRecipeManager().getRecipeType(ResourceLocation.parse(a[1]));
				if(type.isEmpty())
					yield "no such recipe type";
				long count = jei.getRecipeManager().createRecipeLookup(type.get()).get().count();
				yield count >= Long.parseLong(a[2]) ? null : count + " recipe(s)";
			}
			default -> throw new IllegalArgumentException("unknown check " + a[0]);
		};
	}

	private static IJeiRuntime runtime() {
		if(runtime == null)
			throw new IllegalStateException("JEI runtime not available");
		return runtime;
	}

	private static Item item(String id) {
		return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
	}
}
