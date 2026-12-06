package org.violetmoon.zetaimplfabric.mixin.hook;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.violetmoon.zeta.item.ext.IZetaItemExtensions;
import org.violetmoon.zetaimplfabric.ext.ZetaHooks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * NeoForge: ArmorSlot accepts what IItemExtension#canEquip allows.
 */
@Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")
public abstract class InventoryMenuArmorSlotHookMixin {

	@Shadow @Final private LivingEntity owner;
	@Shadow @Final private EquipmentSlot slot;

	@ModifyReturnValue(method = "mayPlace", at = @At("RETURN"))
	private boolean zeta$canEquip(boolean original, ItemStack stack) {
		IZetaItemExtensions ext = ZetaHooks.item(stack, "canEquipZeta");
		if (ext == null)
			return original;
		return ext.canEquipZeta(stack, slot, owner);
	}
}
