package org.violetmoon.quark.catnip.net.base;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

@Environment(EnvType.CLIENT)
public final class CatnipClientNetworking {
	private CatnipClientNetworking() {}

	public static void registerReceiver(CatnipPacketRegistry.PacketType<ClientboundPacketPayload> packetType) {
		// ClientPlayNetworkAddon already dispatches receivers on the client main thread; do not re-enqueue.
		ClientPlayNetworking.registerGlobalReceiver(packetType.type(), (payload, ctx) ->
			payload.handle(ctx.player())
		);
	}

	public static void sendToServer(CustomPacketPayload payload) {
		ClientPlayNetworking.send(payload);
	}
}
