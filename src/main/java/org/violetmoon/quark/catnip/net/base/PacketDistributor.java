package org.violetmoon.quark.catnip.net.base;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.violetmoon.zetaimplfabric.util.ServerTracker;

public final class PacketDistributor {
	private PacketDistributor() {}

	public static void sendToServer(CustomPacketPayload payload) {
		CatnipClientNetworking.sendToServer(payload);
	}

	public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		ServerPlayNetworking.send(player, payload);
	}

	public static void sendToAllPlayers(CustomPacketPayload payload) {
		MinecraftServer server = ServerTracker.getCurrentServer();
		if (server == null)
			return;
		for (ServerPlayer player : PlayerLookup.all(server)) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload) {
		for (ServerPlayer player : PlayerLookup.tracking(entity)) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload) {
		for (ServerPlayer player : PlayerLookup.tracking(entity)) {
			ServerPlayNetworking.send(player, payload);
		}
		if (entity instanceof ServerPlayer player) {
			ServerPlayNetworking.send(player, payload);
		}
	}

	public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunkPos, CustomPacketPayload payload) {
		for (ServerPlayer player : PlayerLookup.tracking(level, chunkPos)) {
			ServerPlayNetworking.send(player, payload);
		}
	}
}
