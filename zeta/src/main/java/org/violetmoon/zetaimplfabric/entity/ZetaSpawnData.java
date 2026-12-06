package org.violetmoon.zetaimplfabric.entity;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * Replaces NeoForge's IEntityWithComplexSpawn packet bundling. Vanilla's add-entity packet is used; for entities with
 * {@link IEntityAdditionalSpawnData}, ServerEntityMixin puts a second packet with their extra data right behind it in
 * the bundle vanilla sends when a player starts tracking the entity, and the client applies it once the entity exists.
 */
public final class ZetaSpawnData {

	public static final ResourceLocation CHANNEL = ResourceLocation.fromNamespaceAndPath("zeta", "spawn_data");
	public static final CustomPacketPayload.Type<Payload> TYPE = new CustomPacketPayload.Type<>(CHANNEL);

	public static final StreamCodec<RegistryFriendlyByteBuf, Payload> STREAM_CODEC = new StreamCodec<>() {
		@Override
		public Payload decode(RegistryFriendlyByteBuf buf) {
			int entityId = buf.readVarInt();
			int len = buf.readVarInt();
			byte[] bytes = new byte[len];
			buf.readBytes(bytes);
			return new Payload(entityId, bytes);
		}

		@Override
		public void encode(RegistryFriendlyByteBuf buf, Payload payload) {
			buf.writeVarInt(payload.entityId());
			buf.writeVarInt(payload.data().length);
			buf.writeBytes(payload.data());
		}
	};

	private static boolean registered = false;

	private ZetaSpawnData() { }

	public static synchronized void init() {
		if (registered)
			return;
		registered = true;
		PayloadTypeRegistry.playS2C().register(TYPE, STREAM_CODEC);
	}

	/**
	 * @return the extra spawn data packet for this entity, or null if it has none
	 */
	@SuppressWarnings("unchecked")
	public static @Nullable Packet<ClientGamePacketListener> getSpawnDataPacket(Entity entity) {
		if (!(entity instanceof IEntityAdditionalSpawnData data))
			return null;

		RegistryAccess registryAccess = entity.level().registryAccess();
		RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
		try {
			data.writeSpawnData(buf);
			byte[] bytes = new byte[buf.readableBytes()];
			buf.readBytes(bytes);
			return (Packet<ClientGamePacketListener>) (Packet<?>) ServerPlayNetworking.createS2CPacket(new Payload(entity.getId(), bytes));
		} finally {
			buf.release();
		}
	}

	public record Payload(int entityId, byte[] data) implements CustomPacketPayload {
		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
