package org.violetmoon.quark.api;

import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.violetmoon.quark.base.Quark;

public class QuarkCapabilities {
	public static final ItemApiLookup<ICustomSorting, @Nullable Void> CUSTOM_SORTING_CAPABILITY =
		ItemApiLookup.get(Quark.asResource("custom_sorting"), ICustomSorting.class, Void.class);

	public static @Nullable ICustomSorting getCustomSorting(ItemStack stack) {
		if (stack.isEmpty())
			return null;
		ICustomSorting found = CUSTOM_SORTING_CAPABILITY.find(stack, null);
		if (found != null)
			return found;
		if (stack.getItem() instanceof ICustomSorting sorting)
			return sorting;
		return null;
	}
}
