package org.violetmoon.zeta.integration;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class JeiGatherHints extends AbstractGatherHints {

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
