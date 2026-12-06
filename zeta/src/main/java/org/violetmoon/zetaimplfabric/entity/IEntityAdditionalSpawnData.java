package org.violetmoon.zetaimplfabric.entity;

import net.minecraft.network.RegistryFriendlyByteBuf;

/**
 * Fabric stand-in for NeoForge's net.neoforged.neoforge.entity.IEntityWithComplexSpawn: extra data sent with the
 * entity's spawn packet. ServerEntityMixin appends a {@link ZetaSpawnData} payload right behind vanilla's
 * ClientboundAddEntityPacket in the same bundle.
 */
public interface IEntityAdditionalSpawnData {
	void writeSpawnData(RegistryFriendlyByteBuf buffer);

	void readSpawnData(RegistryFriendlyByteBuf additionalData);
}
