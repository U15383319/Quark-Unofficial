package org.violetmoon.quark.content.tweaks.compat;

import org.violetmoon.quark.base.Quark;

import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.player.Player;

/**
 * Fabric: the Trinkets version of upstream's BetterElytraRocketCuriosCompat: an elytra in a trinket slot counts too.
 */
public final class BetterElytraRocketTrinketsCompat {

	private BetterElytraRocketTrinketsCompat() { }

	public static boolean hasTrinketElytra(Player player) {
		return TrinketsApi.getTrinketComponent(player)
			.map(component -> component.isEquipped(stack -> Quark.ZETA.itemExtensions.get(stack).canElytraFlyZeta(stack, player)))
			.orElse(false);
	}
}
