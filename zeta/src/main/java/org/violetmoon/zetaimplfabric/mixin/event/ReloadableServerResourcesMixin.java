package org.violetmoon.zetaimplfabric.mixin.event;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.violetmoon.zetaimplfabric.event.play.FabricZWorldEvents;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.server.ReloadableServerRegistries;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.PreparableReloadListener;

@Mixin(ReloadableServerResources.class)
public abstract class ReloadableServerResourcesMixin {

	@Shadow
	@Final
	private ReloadableServerRegistries.Holder fullRegistryHolder;

	// Forge AddReloadListenerEvent: extra listeners run after the vanilla (and Fabric) ones
	@ModifyReturnValue(method = "listeners", at = @At("RETURN"))
	private List<PreparableReloadListener> zeta$addReloadListeners(List<PreparableReloadListener> listeners) {
		List<PreparableReloadListener> result = new ArrayList<>(listeners);
		result.addAll(FabricZWorldEvents.fireAddReloadListener((ReloadableServerResources) (Object) this, this.fullRegistryHolder.get()));
		return result;
	}
}
