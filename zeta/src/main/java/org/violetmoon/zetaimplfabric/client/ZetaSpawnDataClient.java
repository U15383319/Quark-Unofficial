package org.violetmoon.zetaimplfabric.client;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.violetmoon.zetaimplfabric.entity.IEntityAdditionalSpawnData;
import org.violetmoon.zetaimplfabric.entity.ZetaSpawnData;

/**
 * Client half of {@link ZetaSpawnData}.
 */
public final class ZetaSpawnDataClient {

	private ZetaSpawnDataClient() { }

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(ZetaSpawnData.TYPE, (payload, context) -> {
			int id = payload.entityId();
			byte[] bytes = payload.data();
			context.client().execute(() -> {
				if (context.client().level != null && context.client().level.getEntity(id) instanceof IEntityAdditionalSpawnData entity) {
					RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), context.client().level.registryAccess());
					try {
						entity.readSpawnData(buf);
					} finally {
						buf.release();
					}
				}
			});
		});
	}
}
