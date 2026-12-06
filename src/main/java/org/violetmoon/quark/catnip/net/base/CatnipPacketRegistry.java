package org.violetmoon.quark.catnip.net.base;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class CatnipPacketRegistry {
	public final String modId;
	public final String networkVersion;

	private final Set<PacketType<?>> packets = new HashSet<>();
	public final Set<PacketType<?>> packetsView = Collections.unmodifiableSet(packets);

	private boolean packetsRegistered = false;

	public CatnipPacketRegistry(String modId, int networkVersion) {
		this(modId, String.valueOf(networkVersion));
	}

	public CatnipPacketRegistry(String modId, String networkVersion) {
		this.modId = modId;
		this.networkVersion = networkVersion;
	}

	public void registerPacket(PacketType<?> packetType) {
		if (packetsRegistered)
			throw new IllegalStateException("Cannot register more packets after registerAllPackets() has been called!");

		packets.add(packetType);
	}

	@SuppressWarnings("unchecked")
	public void registerAllPackets() {
		if (packetsRegistered)
			throw new IllegalStateException("Cannot call registerAllPackets() more than once!");

		boolean isClient = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;

		for (CatnipPacketRegistry.PacketType<?> type : packetsView) {
			boolean clientbound = ClientboundPacketPayload.class.isAssignableFrom(type.clazz());
			boolean serverbound = ServerboundPacketPayload.class.isAssignableFrom(type.clazz());
			if (clientbound && serverbound) {
				throw new IllegalStateException("Packet class is both clientbound and serverbound: " + type.clazz());
			} else if (clientbound) {
				CatnipPacketRegistry.PacketType<ClientboundPacketPayload> casted = (CatnipPacketRegistry.PacketType<ClientboundPacketPayload>) type;
				PayloadTypeRegistry.playS2C().register(casted.type(), casted.codec());
				if (isClient) {
					CatnipClientNetworking.registerReceiver(casted);
				}
			} else if (serverbound) {
				CatnipPacketRegistry.PacketType<ServerboundPacketPayload> casted = (CatnipPacketRegistry.PacketType<ServerboundPacketPayload>) type;
				PayloadTypeRegistry.playC2S().register(casted.type(), casted.codec());
				// Fabric API's ServerPlayNetworkAddon already dispatches receivers on the server main thread via server.execute().
				// Wrapping in a second ctx.server().execute() re-enqueues packets to the back of MinecraftServer's reentrant
				// queue, breaking packet order relative to vanilla packets (e.g. DoubleDoorMessage vs ServerboundUseItemOnPacket).
				ServerPlayNetworking.registerGlobalReceiver(casted.type(), (payload, ctx) ->
					payload.handle(ctx.player())
				);
			}
		}
		packetsRegistered = true;
	}

	public record PacketType<T extends BasePacketPayload>(CustomPacketPayload.Type<T> type, Class<T> clazz, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {}
}
