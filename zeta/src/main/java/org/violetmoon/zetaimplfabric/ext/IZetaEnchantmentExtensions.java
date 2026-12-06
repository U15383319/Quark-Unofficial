package org.violetmoon.zetaimplfabric.ext;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * NeoForge Enchantment helpers, injected with Loom interface injection.
 */
public interface IZetaEnchantmentExtensions {
	default boolean canApplyAtEnchantingTable(ItemStack stack) {
		return ((Enchantment) this).canEnchant(stack);
	}

	default boolean isAllowedOnBooks() {
		return true;
	}
}
