package org.violetmoon.zetaimplfabric.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.violetmoon.zeta.client.HumanoidArmorModelGetter;
import org.violetmoon.zeta.item.ext.IZetaItemExtensions;
import org.violetmoon.zetaimplfabric.client.FabricZetaClient;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

/**
 * NeoForge IClientItemExtensions#getHumanoidArmorModel.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<T extends LivingEntity, A extends HumanoidModel<T>> {

	@SuppressWarnings("unchecked")
	@ModifyVariable(method = "renderArmorPiece", argsOnly = true,
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V", shift = At.Shift.AFTER))
	private A zeta$armorModel(A model, PoseStack pose, MultiBufferSource buffer, T entity, EquipmentSlot slot) {
		ItemStack stack = entity.getItemBySlot(slot);
		HumanoidArmorModelGetter getter = FabricZetaClient.ARMOR_MODELS.get(stack.getItem());
		if (getter == null)
			return model;
		HumanoidModel<?> replacement = getter.getHumanoidArmorModel(entity, stack, slot, model);
		if (replacement != model)
			copyModelProperties(model, (HumanoidModel<T>) replacement);
		return (A) replacement;
	}

	@Redirect(method = "renderArmorPiece",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ArmorMaterial$Layer;texture(Z)Lnet/minecraft/resources/ResourceLocation;"))
	private ResourceLocation zeta$armorTexture(ArmorMaterial.Layer layer, boolean innerModel, PoseStack pose, MultiBufferSource buffer, T entity, EquipmentSlot slot) {
		ItemStack stack = entity.getItemBySlot(slot);
		if (stack.getItem() instanceof IZetaItemExtensions ext) {
			ResourceLocation custom = ext.getArmorTextureZeta(stack, entity, slot, layer, innerModel);
			if (custom != null)
				return custom;
		}
		return layer.texture(innerModel);
	}

	@Unique
	private static <T extends LivingEntity> void copyModelProperties(HumanoidModel<T> original, HumanoidModel<T> replacement) {
		original.copyPropertiesTo(replacement);
		replacement.head.visible = original.head.visible;
		replacement.hat.visible = original.hat.visible;
		replacement.body.visible = original.body.visible;
		replacement.rightArm.visible = original.rightArm.visible;
		replacement.leftArm.visible = original.leftArm.visible;
		replacement.rightLeg.visible = original.rightLeg.visible;
		replacement.leftLeg.visible = original.leftLeg.visible;
	}
}
