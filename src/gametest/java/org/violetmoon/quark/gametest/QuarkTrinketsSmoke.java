package org.violetmoon.quark.gametest;

import org.jetbrains.annotations.Nullable;

import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * The Trinkets side of QuarkClientSmoke (only loaded when Trinkets is installed; singleplayer only): "trinket-equip
 * GROUP/SLOT ITEM" puts an item into the player's first trinket slot of that type, "expect-trinket GROUP/SLOT
 * ITEM|empty" checks it. The test mod's data pack gives players a chest/cape slot that takes elytra.
 */
final class QuarkTrinketsSmoke {

	private QuarkTrinketsSmoke() { }

	static void act(Minecraft mc, String[] a) {
		MinecraftServer server = mc.getSingleplayerServer();
		ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(a[2])));
		server.execute(() -> {
			TrinketInventory inventory = inventory(server.getPlayerList().getPlayer(mc.player.getUUID()), a[1]);
			if(inventory == null)
				System.out.println("QUARK_SMOKE no trinket slot " + a[1]);
			else
				inventory.setItem(0, stack);
		});
	}

	static @Nullable String check(Minecraft mc, String[] a) {
		MinecraftServer server = mc.getSingleplayerServer();
		ServerPlayer player = server.getPlayerList().getPlayer(mc.player.getUUID());
		TrinketInventory inventory = inventory(player, a[1]);
		if(inventory == null)
			return "no trinket slot " + a[1];
		ItemStack stack = inventory.getItem(0);
		if(a[2].equals("empty"))
			return stack.isEmpty() ? null : stack.toString();
		return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.parse(a[2])) ? null : stack.toString();
	}

	private static @Nullable TrinketInventory inventory(@Nullable ServerPlayer player, String slot) {
		if(player == null)
			return null;
		String[] parts = slot.split("/");
		return TrinketsApi.getTrinketComponent(player)
			.map(component -> component.getInventory().getOrDefault(parts[0], java.util.Map.of()).get(parts[1]))
			.orElse(null);
	}
}
