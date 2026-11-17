package org.violetmoon.quark.content.tweaks.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.violetmoon.quark.addons.oddities.entity.TotemOfHoldingEntity;

import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import dev.emi.trinkets.api.event.TrinketDropCallback;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Fabric: the Trinkets version of upstream's TotemOfHoldingCuriosCompat. The trinkets a player drops on death go into
 * the totem with the other drops; this remembers which slot each was in, so collecting the totem puts them back there.
 * Slots are numbered in one flat list over all trinket slots (TrinketComponent#getInventory order), like Curios'
 * equipped curios handler upstream.
 */
public final class TotemOfHoldingTrinketsCompat {

	// Trinkets empties each slot as it drops it, so the slots are copied when the first one drops (before any is emptied)
	private static final Map<UUID, Snapshot> SNAPSHOTS = new ConcurrentHashMap<>();

	private record Snapshot(long gameTime, List<ItemStack> slots) { }

	private TotemOfHoldingTrinketsCompat() { }

	public static void init() {
		TrinketDropCallback.EVENT.register((rule, stack, ref, entity) -> {
			if(entity instanceof Player player && !player.level().isClientSide) {
				long time = player.level().getGameTime();
				Snapshot old = SNAPSHOTS.get(player.getUUID());
				if(old == null || old.gameTime() != time)
					SNAPSHOTS.put(player.getUUID(), new Snapshot(time, copySlots(player)));
			}
			return rule;
		});
	}

	public static void saveCurios(Player player, TotemOfHoldingEntity totem) {
		Snapshot snapshot = SNAPSHOTS.remove(player.getUUID());
		if(snapshot == null || snapshot.gameTime() != player.level().getGameTime())
			return; // no trinkets dropped in this death
		snapshot.slots().forEach(totem::addCurios);
	}

	/**
	 * Puts the stack back into the trinket slot it came from, if that slot is empty.
	 *
	 * @return null if it was put back, otherwise the stack
	 */
	public static ItemStack equipCurios(Player player, List<ItemStack> equipedCurios, ItemStack stack) {
		List<SlotRef> slots = slots(player);
		for(int i = 0; i < equipedCurios.size() && i < slots.size(); i++) {
			if(!stack.is(equipedCurios.get(i).getItem()))
				continue;
			SlotRef slot = slots.get(i);
			if(!slot.inventory().getItem(slot.index()).isEmpty())
				continue;
			slot.inventory().setItem(slot.index(), stack);
			return null;
		}
		return stack;
	}

	private record SlotRef(TrinketInventory inventory, int index) { }

	private static List<SlotRef> slots(Player player) {
		List<SlotRef> slots = new ArrayList<>();
		TrinketsApi.getTrinketComponent(player).map(TrinketComponent::getInventory).ifPresent(groups ->
			groups.values().forEach(group -> group.values().forEach(inventory -> {
				for(int i = 0; i < inventory.getContainerSize(); i++)
					slots.add(new SlotRef(inventory, i));
			})));
		return slots;
	}

	private static List<ItemStack> copySlots(Player player) {
		List<ItemStack> copy = new ArrayList<>();
		for(SlotRef slot : slots(player))
			copy.add(slot.inventory().getItem(slot.index()).copy());
		return copy;
	}
}
