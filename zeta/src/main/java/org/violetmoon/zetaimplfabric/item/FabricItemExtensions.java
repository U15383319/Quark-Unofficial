package org.violetmoon.zetaimplfabric.item;

import org.jetbrains.annotations.Nullable;
import org.violetmoon.zeta.item.ext.IZetaItemExtensions;
import org.violetmoon.zeta.util.ItemAbilities;
import org.violetmoon.zetaimplfabric.event.play.FabricZWorldEvents;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Extensions for items that don't implement IZetaItemExtensions themselves. Fabric version of
 * zetaimplforge's IForgeItemItemExtensions.
 */
public class FabricItemExtensions implements IZetaItemExtensions {

	public static final FabricItemExtensions INSTANCE = new FabricItemExtensions();

	@Override
	public boolean isRepairableZeta(ItemStack stack) {
		return stack.isDamageableItem();
	}

	@Override
	public boolean canEquipZeta(ItemStack stack, EquipmentSlot slot, LivingEntity ent) {
		return ent.getEquipmentSlotForItem(stack) == slot;
	}

	@Override
	public int getEnchantmentValueZeta(ItemStack stack) {
		return stack.getItem().getEnchantmentValue();
	}

	@Override
	public boolean canShearZeta(ItemStack stack) {
		return ItemAbilities.canPerformAction(stack, ItemAbilities.SHEARS_CARVE);
	}

	@Override
	public int getBurnTimeZeta(ItemStack stack, @Nullable RecipeType<?> recipeType) {
		return FabricZWorldEvents.getBurnTime(stack, recipeType);
	}
}
