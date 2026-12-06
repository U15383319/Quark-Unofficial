package org.violetmoon.zetaimplfabric.ext;

import org.violetmoon.zeta.util.ItemAbilities;
import org.violetmoon.zeta.util.ItemAbility;

import net.minecraft.world.item.ItemStack;

/**
 * The NeoForge IItemStackExtension methods Quark calls, injected onto ItemStack with Loom interface injection.
 */
public interface IZetaItemStackExtensions {

	default boolean canPerformAction(ItemAbility ability) {
		return ItemAbilities.canPerformAction((ItemStack) this, ability);
	}
}
