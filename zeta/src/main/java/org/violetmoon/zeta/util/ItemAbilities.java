package org.violetmoon.zeta.util;

import java.util.Set;

import org.violetmoon.zeta.item.ext.IZetaItemExtensions;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;

/**
 * Fabric stand-in for NeoForge's net.neoforged.neoforge.common.ItemAbilities, including the default ability sets
 * NeoForge patches onto vanilla tool classes.
 */
public final class ItemAbilities {

	public static final ItemAbility AXE_DIG = ItemAbility.get("axe_dig");
	public static final ItemAbility PICKAXE_DIG = ItemAbility.get("pickaxe_dig");
	public static final ItemAbility SHOVEL_DIG = ItemAbility.get("shovel_dig");
	public static final ItemAbility HOE_DIG = ItemAbility.get("hoe_dig");
	public static final ItemAbility SWORD_DIG = ItemAbility.get("sword_dig");
	public static final ItemAbility SHEARS_DIG = ItemAbility.get("shears_dig");
	public static final ItemAbility AXE_STRIP = ItemAbility.get("axe_strip");
	public static final ItemAbility AXE_SCRAPE = ItemAbility.get("axe_scrape");
	public static final ItemAbility AXE_WAX_OFF = ItemAbility.get("axe_wax_off");
	public static final ItemAbility SHOVEL_FLATTEN = ItemAbility.get("shovel_flatten");
	public static final ItemAbility SHOVEL_DOUSE = ItemAbility.get("shovel_douse");
	public static final ItemAbility SWORD_SWEEP = ItemAbility.get("sword_sweep");
	public static final ItemAbility SHEARS_HARVEST = ItemAbility.get("shears_harvest");
	public static final ItemAbility SHEARS_CARVE = ItemAbility.get("shears_carve");
	public static final ItemAbility SHEARS_DISARM = ItemAbility.get("shears_disarm");
	public static final ItemAbility SHEARS_TRIM = ItemAbility.get("shears_trim");
	public static final ItemAbility SHEARS_REMOVE_ARMOR = ItemAbility.get("shears_remove_armor");
	public static final ItemAbility HOE_TILL = ItemAbility.get("till");
	public static final ItemAbility SHIELD_BLOCK = ItemAbility.get("shield_block");
	public static final ItemAbility FISHING_ROD_CAST = ItemAbility.get("fishing_rod_cast");
	public static final ItemAbility TRIDENT_THROW = ItemAbility.get("trident_throw");
	public static final ItemAbility BRUSH_BRUSH = ItemAbility.get("brush_brush");
	public static final ItemAbility FIRESTARTER_LIGHT = ItemAbility.get("firestarter_light");

	public static final Set<ItemAbility> DEFAULT_AXE_ACTIONS = Set.of(AXE_DIG, AXE_STRIP, AXE_SCRAPE, AXE_WAX_OFF);
	public static final Set<ItemAbility> DEFAULT_HOE_ACTIONS = Set.of(HOE_DIG, HOE_TILL);
	public static final Set<ItemAbility> DEFAULT_SHOVEL_ACTIONS = Set.of(SHOVEL_DIG, SHOVEL_FLATTEN, SHOVEL_DOUSE);
	public static final Set<ItemAbility> DEFAULT_PICKAXE_ACTIONS = Set.of(PICKAXE_DIG);
	public static final Set<ItemAbility> DEFAULT_SWORD_ACTIONS = Set.of(SWORD_DIG, SWORD_SWEEP);
	public static final Set<ItemAbility> DEFAULT_SHEARS_ACTIONS = Set.of(SHEARS_DIG, SHEARS_HARVEST, SHEARS_CARVE, SHEARS_DISARM, SHEARS_TRIM, SHEARS_REMOVE_ARMOR);
	public static final Set<ItemAbility> DEFAULT_SHIELD_ACTIONS = Set.of(SHIELD_BLOCK);
	public static final Set<ItemAbility> DEFAULT_FISHING_ROD_ACTIONS = Set.of(FISHING_ROD_CAST);
	public static final Set<ItemAbility> DEFAULT_BRUSH_ACTIONS = Set.of(BRUSH_BRUSH);

	private ItemAbilities() { }

	public static boolean canPerformAction(ItemStack stack, ItemAbility ability) {
		Item item = stack.getItem();
		if (ability == SHEARS_CARVE && item instanceof IZetaItemExtensions ext)
			return ext.canShearZeta(stack);

		if (item instanceof AxeItem)
			return DEFAULT_AXE_ACTIONS.contains(ability);
		if (item instanceof HoeItem)
			return DEFAULT_HOE_ACTIONS.contains(ability);
		if (item instanceof ShovelItem)
			return DEFAULT_SHOVEL_ACTIONS.contains(ability);
		if (item instanceof PickaxeItem)
			return DEFAULT_PICKAXE_ACTIONS.contains(ability);
		if (item instanceof SwordItem)
			return DEFAULT_SWORD_ACTIONS.contains(ability);
		if (item instanceof ShearsItem)
			return DEFAULT_SHEARS_ACTIONS.contains(ability);
		if (item instanceof ShieldItem)
			return DEFAULT_SHIELD_ACTIONS.contains(ability);
		if (item instanceof FishingRodItem)
			return DEFAULT_FISHING_ROD_ACTIONS.contains(ability);
		if (item instanceof BrushItem)
			return DEFAULT_BRUSH_ACTIONS.contains(ability);
		return false;
	}
}
