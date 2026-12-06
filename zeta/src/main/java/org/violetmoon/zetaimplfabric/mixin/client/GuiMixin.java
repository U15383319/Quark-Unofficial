package org.violetmoon.zetaimplfabric.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.zeta.client.VanillaGuiLayers;
import org.violetmoon.zetaimplfabric.client.event.FabricZClientEvents;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/**
 * NeoForge renders HUD layers with RenderGuiLayerEvent.Pre / Post.
 * These wrap the matching vanilla 1.21.1 Gui layer methods.
 */
@Mixin(Gui.class)
public abstract class GuiMixin {

	@Unique private DeltaTracker zeta$deltaTracker = DeltaTracker.ZERO;

	@Inject(method = "render", at = @At("HEAD"))
	private void zeta$captureDeltaTracker(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		zeta$deltaTracker = deltaTracker;
	}

	@Inject(method = "renderItemHotbar", at = @At("HEAD"))
	private void zeta$hotbarPre(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, deltaTracker, 39, VanillaGuiLayers.HOTBAR, true);
	}

	@Inject(method = "renderItemHotbar", at = @At("RETURN"))
	private void zeta$hotbarPost(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, deltaTracker, 39, VanillaGuiLayers.HOTBAR, false);
	}

	@Inject(method = "renderCrosshair", at = @At("HEAD"))
	private void zeta$crosshairPre(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, deltaTracker, 39, VanillaGuiLayers.CROSSHAIR, true);
	}

	@Inject(method = "renderCrosshair", at = @At("RETURN"))
	private void zeta$crosshairPost(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, deltaTracker, 39, VanillaGuiLayers.CROSSHAIR, false);
	}

	@Inject(method = "renderPlayerHealth", at = @At("HEAD"))
	private void zeta$playerHealthPre(GuiGraphics guiGraphics, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, zeta$deltaTracker, 39, VanillaGuiLayers.PLAYER_HEALTH, true);
	}

	@Inject(method = "renderPlayerHealth", at = @At("RETURN"))
	private void zeta$playerHealthPost(GuiGraphics guiGraphics, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, zeta$deltaTracker, 39, VanillaGuiLayers.PLAYER_HEALTH, false);
	}

	@Inject(method = "renderArmor", at = @At("HEAD"))
	private static void zeta$armorPre(GuiGraphics guiGraphics, Player player, int y, int heartRows, int height, int x, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, Minecraft.getInstance().getTimer(), zeta$armorLeftHeight(), VanillaGuiLayers.ARMOR_LEVEL, true);
	}

	@Inject(method = "renderArmor", at = @At("RETURN"))
	private static void zeta$armorPost(GuiGraphics guiGraphics, Player player, int y, int heartRows, int height, int x, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, Minecraft.getInstance().getTimer(), zeta$armorLeftHeight(), VanillaGuiLayers.ARMOR_LEVEL, false);
	}

	@Inject(method = "renderEffects", at = @At("HEAD"))
	private void zeta$potionIconsPre(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, deltaTracker, 39, VanillaGuiLayers.EFFECTS, true);
	}

	@Inject(method = "renderEffects", at = @At("RETURN"))
	private void zeta$potionIconsPost(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, deltaTracker, 39, VanillaGuiLayers.EFFECTS, false);
	}

	@Inject(method = "renderChat", at = @At("HEAD"))
	private void zeta$chatPre(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, deltaTracker, 39, VanillaGuiLayers.CHAT, true);
	}

	@Inject(method = "renderChat", at = @At("RETURN"))
	private void zeta$chatPost(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		FabricZClientEvents.fireOverlay(guiGraphics, deltaTracker, 39, VanillaGuiLayers.CHAT, false);
	}

	@Unique
	private static int zeta$armorLeftHeight() {
		if (!(Minecraft.getInstance().getCameraEntity() instanceof Player player))
			return 39;
		float maxHealth = Math.max((float) player.getAttributeValue(Attributes.MAX_HEALTH), Mth.ceil(player.getHealth()));
		int absorb = Mth.ceil(player.getAbsorptionAmount());
		int healthRows = Mth.ceil((maxHealth + absorb) / 2.0F / 10.0F);
		int rowHeight = Math.max(10 - (healthRows - 2), 3);
		return 39 + healthRows * rowHeight + (rowHeight != 10 ? 10 - rowHeight : 0);
	}
}
