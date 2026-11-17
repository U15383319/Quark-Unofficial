package org.violetmoon.zeta.integration;

import java.util.List;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

// Zeta Woven: the hint collection moved to AbstractGatherHints, shared with EmiGatherHints
class JeiGatherHints extends AbstractGatherHints {

	private final IRecipeRegistration registration;

	public JeiGatherHints(IRecipeRegistration registration, String modId, RegistryAccess registryAccess, List<Item> blacklist) {
		super(modId, registryAccess, blacklist);
		this.registration = registration;
	}

	@Override
	protected void addInfo(ItemStack stack, Component text) {
		registration.addItemStackInfo(stack, text);
	}
}
