package org.violetmoon.quark.mixin.mixins;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrownTrident;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.quark.content.tools.module.ColorRunesModule;

import java.util.function.Consumer;

@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
	@Final
	@Shadow
	private Entity entity;

	@Invoker
	protected abstract void invokeBroadcastAndSend(Packet<?> packet);

	@Inject(method = "sendDirtyEntityData", at = @At("HEAD"))
	private void updateTridentData(CallbackInfo ci) {
		if(entity instanceof ThrownTrident trident)
			ColorRunesModule.syncTrident(p -> invokeBroadcastAndSend(ServerPlayNetworking.createS2CPacket(p)), trident, false);
	}

	@Inject(method = "sendPairingData", at = @At("HEAD"))
	private void pairTridentData(ServerPlayer player, Consumer<Packet<ClientGamePacketListener>> consumer, CallbackInfo ci) {
		if(entity instanceof ThrownTrident trident) {
			ColorRunesModule.syncTrident(p -> ServerPlayNetworking.send(player, p), trident, true);
		}
	}

}
