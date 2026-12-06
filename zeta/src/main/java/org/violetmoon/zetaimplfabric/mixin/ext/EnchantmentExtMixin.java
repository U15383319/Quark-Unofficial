package org.violetmoon.zetaimplfabric.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;
import org.violetmoon.zetaimplfabric.ext.IZetaEnchantmentExtensions;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

@Mixin(value = Enchantment.class, priority = 500)
public abstract class EnchantmentExtMixin implements IZetaEnchantmentExtensions {

	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return ((Enchantment) (Object) this).canEnchant(stack);
	}
}
