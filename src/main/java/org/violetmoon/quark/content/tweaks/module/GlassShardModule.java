package org.violetmoon.quark.content.tweaks.module;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.content.tweaks.block.DirtyGlassBlock;
import org.violetmoon.zeta.block.ZetaBlock;
import org.violetmoon.zeta.block.ZetaInheritedPaneBlock;
import org.violetmoon.zeta.event.bus.LoadEvent;
import org.violetmoon.zeta.event.load.ZCommonSetup;
import org.violetmoon.zeta.event.load.ZRegister;
import org.violetmoon.zeta.item.ZetaItem;
import org.violetmoon.zeta.module.ZetaLoadModule;
import org.violetmoon.zeta.module.ZetaModule;
import org.violetmoon.zeta.registry.CreativeTabManager;
import org.violetmoon.zeta.util.MiscUtil;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

/**
 * @author WireSegal
 *         Created at 12:26 PM on 8/24/19.
 */
@ZetaLoadModule(category = "tweaks")
public class GlassShardModule extends ZetaModule {

	public static ZetaBlock dirtyGlass;
	public static ZetaInheritedPaneBlock dirtyGlassPane;

	public static TagKey<Item> shardTag;

	public static Item clearShard;
	public static Item dirtyShard;

	public static final Map<DyeColor, Item> shardColors = new EnumMap<>(DyeColor.class);

	private static final Map<ResourceKey<LootTable>, ResourceKey<LootTable>> GLASS_LOOT_INJECTIONS = createGlassLootInjections();

	private static Map<ResourceKey<LootTable>, ResourceKey<LootTable>> createGlassLootInjections() {
		Map<ResourceKey<LootTable>, ResourceKey<LootTable>> map = new HashMap<>();
		addGlassInjection(map, "blocks/glass");
		for (DyeColor color : DyeColor.values()) {
			addGlassInjection(map, "blocks/" + color.getSerializedName() + "_stained_glass");
		}
		return Map.copyOf(map);
	}

	private static void addGlassInjection(Map<ResourceKey<LootTable>, ResourceKey<LootTable>> map, String path) {
		ResourceKey<LootTable> target = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace(path));
		ResourceKey<LootTable> inject = ResourceKey.create(Registries.LOOT_TABLE, Quark.asResource("inject/" + path));
		map.put(target, inject);
	}

	@LoadEvent
	public final void register(ZRegister event) {
		dirtyGlass = new DirtyGlassBlock("dirty_glass", this,
				Block.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.3F).sound(SoundType.GLASS));

		dirtyGlassPane = (ZetaInheritedPaneBlock) new ZetaInheritedPaneBlock(dirtyGlass).setCreativeTab(CreativeModeTabs.COLORED_BLOCKS, Blocks.WHITE_STAINED_GLASS_PANE, true);

        CreativeTabManager.startChain(CreativeModeTabs.INGREDIENTS, false, false, Items.PINK_DYE);
        clearShard = new ZetaItem("clear_shard", this, new Item.Properties()).setCreativeTab(CreativeModeTabs.INGREDIENTS, Items.PINK_DYE, false);
		dirtyShard = new ZetaItem("dirty_shard", this, new Item.Properties()).setCreativeTab(CreativeModeTabs.INGREDIENTS);

		for(DyeColor color : MiscUtil.CREATIVE_COLOR_ORDER)
			shardColors.put(color, new ZetaItem(color.getSerializedName() + "_shard", this, new Item.Properties()).setCreativeTab(CreativeModeTabs.INGREDIENTS));
		CreativeTabManager.endChain();
	}

	@LoadEvent
	public final void setup(ZCommonSetup event) {
		shardTag = Quark.asTagKey(Registries.ITEM,"shards");
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!isEnabled())
				return;

			ResourceKey<LootTable> injectKey = GLASS_LOOT_INJECTIONS.get(key);
			if (injectKey != null) {
				tableBuilder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(injectKey)));
			}
		});
	}
}
