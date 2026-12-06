package org.violetmoon.zetaimplfabric.mixin.hook;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.zeta.event.play.ZSkipAttributeTooltip;
import org.violetmoon.zeta.item.ext.IZetaItemExtensions;
import org.violetmoon.zetaimplfabric.event.FabricZetaEvents;
import org.violetmoon.zetaimplfabric.ext.ZetaHooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * NeoForge ItemStack#hurtAndBreak (damageItemZeta) and GatherSkippedAttributeTooltipsEvent (ZSkipAttributeTooltip).
 */
@Mixin(ItemStack.class)
public class ItemStackHookMixin {

	@Unique
	private static final ThreadLocal<SkipAttributeTooltip> ZETA_SKIP_ATTR = new ThreadLocal<>();

	@ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int zeta$damageItem(int amount, int amountArg, LivingEntity entity, EquipmentSlot slot) {
		ItemStack self = (ItemStack) (Object) this;
		IZetaItemExtensions ext = ZetaHooks.item(self, "damageItemZeta");
		return ext != null ? ext.damageItemZeta(self, amount, entity, item -> entity.onEquippedItemBroken(item, slot)) : amount;
	}

	@Inject(method = "addAttributeTooltips", at = @At("HEAD"), cancellable = true)
	private void zeta$skipAttrTooltipsHead(Consumer<Component> tooltipAdder, @Nullable Player player, CallbackInfo ci) {
		if (!FabricZetaEvents.hasPlayListeners(ZSkipAttributeTooltip.class))
			return;
		SkipAttributeTooltip event = new SkipAttributeTooltip();
		FabricZetaEvents.firePlay(event, ZSkipAttributeTooltip.class);
		if (event.getSkipAll()) {
			ci.cancel();
			return;
		}
		ZETA_SKIP_ATTR.set(event);
	}

	@Inject(method = "addAttributeTooltips", at = @At("RETURN"))
	private void zeta$skipAttrTooltipsReturn(Consumer<Component> tooltipAdder, @Nullable Player player, CallbackInfo ci) {
		ZETA_SKIP_ATTR.remove();
	}

	@WrapOperation(method = "addAttributeTooltips", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V"))
	private void zeta$skipAttrGroup(ItemStack instance, EquipmentSlotGroup group, BiConsumer<Holder<Attribute>, AttributeModifier> action, Operation<Void> original) {
		SkipAttributeTooltip event = ZETA_SKIP_ATTR.get();
		if (event != null && event.isSkipping(group))
			return;
		original.call(instance, group, action);
	}

	@Inject(method = "addModifierTooltip", at = @At("HEAD"), cancellable = true)
	private void zeta$skipAttrId(Consumer<Component> tooltipAdder, @Nullable Player player, Holder<Attribute> attribute, AttributeModifier modifier, CallbackInfo ci) {
		SkipAttributeTooltip event = ZETA_SKIP_ATTR.get();
		if (event != null && event.isSkipping(modifier.id()))
			ci.cancel();
	}

	@Unique
	private static final class SkipAttributeTooltip implements ZSkipAttributeTooltip {
		private final Set<ResourceLocation> skippedIds = new HashSet<>();
		private final Set<EquipmentSlotGroup> skippedGroups = new HashSet<>();
		private boolean skipAll = false;

		@Override
		public void skipID(ResourceLocation id) {
			skippedIds.add(id);
		}

		@Override
		public void skipEquipmentGroup(EquipmentSlotGroup group) {
			skippedGroups.add(group);
		}

		@Override
		public void setSkipAll(boolean skip) {
			this.skipAll = skip;
		}

		@Override
		public boolean getSkipAll() {
			return skipAll;
		}

		@Override
		public boolean isSkipping(ResourceLocation id) {
			return skipAll || skippedIds.contains(id);
		}

		@Override
		public boolean isSkipping(EquipmentSlotGroup group) {
			return skipAll || skippedGroups.contains(group);
		}
	}
}
