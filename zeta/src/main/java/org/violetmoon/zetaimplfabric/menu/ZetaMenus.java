package org.violetmoon.zetaimplfabric.menu;

import java.util.function.Consumer;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Replaces NeoForge's IMenuTypeExtension and ServerPlayer#openMenu(provider, extraData).
 */
public final class ZetaMenus {

	private ZetaMenus() { }

	public record RawBufData(byte[] bytes) {
		public static final StreamCodec<RegistryFriendlyByteBuf, RawBufData> STREAM_CODEC = new StreamCodec<>() {
			@Override
			public RawBufData decode(RegistryFriendlyByteBuf buf) {
				int len = buf.readVarInt();
				byte[] data = new byte[len];
				buf.readBytes(data);
				return new RawBufData(data);
			}

			@Override
			public void encode(RegistryFriendlyByteBuf buf, RawBufData value) {
				buf.writeVarInt(value.bytes().length);
				buf.writeBytes(value.bytes());
			}
		};
	}

	@FunctionalInterface
	public interface MenuFactory<T extends AbstractContainerMenu> {
		T create(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf);
	}

	public static <T extends AbstractContainerMenu> ExtendedScreenHandlerType<T, RawBufData> create(MenuFactory<T> factory) {
		return new ExtendedScreenHandlerType<>((syncId, inventory, data) -> {
			RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data.bytes()), inventory.player.level().registryAccess());
			try {
				return factory.create(syncId, inventory, buf);
			} finally {
				buf.release();
			}
		}, RawBufData.STREAM_CODEC);
	}

	public static void openScreen(ServerPlayer player, MenuProvider provider) {
		openScreen(player, provider, buf -> { });
	}

	public static void openScreen(ServerPlayer player, MenuProvider provider, BlockPos pos) {
		openScreen(player, provider, buf -> buf.writeBlockPos(pos));
	}

	public static void openScreen(ServerPlayer player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extraData) {
		player.openMenu(new ExtendedScreenHandlerFactory<RawBufData>() {
			@Override
			public RawBufData getScreenOpeningData(ServerPlayer p) {
				RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), p.level().registryAccess());
				try {
					extraData.accept(buf);
					byte[] bytes = new byte[buf.readableBytes()];
					buf.readBytes(bytes);
					return new RawBufData(bytes);
				} finally {
					buf.release();
				}
			}

			@Override
			public Component getDisplayName() {
				return provider.getDisplayName();
			}

			@Override
			public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player p) {
				return provider.createMenu(containerId, inventory, p);
			}
		});
	}
}
