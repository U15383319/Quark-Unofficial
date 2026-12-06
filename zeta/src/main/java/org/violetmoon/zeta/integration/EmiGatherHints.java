package org.violetmoon.zeta.integration;

import java.util.List;

import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Zeta Woven: the EMI counterpart of JeiGatherHints; each hint becomes an EMI information page.
 */
class EmiGatherHints extends AbstractGatherHints {

	private final EmiRegistry registry;
	private final String modId;
	private int count = 0;

	EmiGatherHints(EmiRegistry registry, String modId, RegistryAccess registryAccess, List<Item> blacklist) {
		super(modId, registryAccess, blacklist);
		this.registry = registry;
		this.modId = modId;
	}

	@Override
	protected void addInfo(ItemStack stack, Component text) {
		ResourceLocation item = BuiltInRegistries.ITEM.getKey(stack.getItem());
		// synthetic EMI recipe ids start with "/"
		ResourceLocation id = ResourceLocation.fromNamespaceAndPath(modId, "/info/" + item.getNamespace() + "/" + item.getPath() + "/" + count++);
		registry.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(stack)), List.of(text), id));
	}
}
