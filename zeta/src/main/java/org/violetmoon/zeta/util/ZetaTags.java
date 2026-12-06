package org.violetmoon.zeta.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/**
 * Fabric stand-in for the parts of NeoForge's {@code net.neoforged.neoforge.common.Tags} that Quark uses.
 * <p>
 * In 1.21+, Fabric API (conventional tags v2) and NeoForge share the unified {@code c:} tag namespace and paths.
 */
public final class ZetaTags {

	private ZetaTags() { }

	public static final class Blocks {
		public static final TagKey<Block> CHESTS = tag("chests");
		public static final TagKey<Block> CHESTS_TRAPPED = tag("chests/trapped");
		public static final TagKey<Block> TRAPPED_CHESTS = CHESTS_TRAPPED;
		public static final TagKey<Block> STONES = tag("stones");
		public static final TagKey<Block> STONE = STONES;
		public static final TagKey<Block> ORES_DIAMOND = tag("ores/diamond");

		private static TagKey<Block> tag(String name) {
			return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", name));
		}
	}

	public static final class Items {
		public static final TagKey<Item> CHESTS_WOODEN = tag("chests/wooden");
		public static final TagKey<Item> GEMS_DIAMOND = tag("gems/diamond");
		public static final TagKey<Item> GEMS_LAPIS = tag("gems/lapis");
		public static final TagKey<Item> ENCHANTABLES = tag("enchantables");
		public static final TagKey<Item> ENCHANTING_FUELS = tag("enchanting_fuels");

		private static TagKey<Item> tag(String name) {
			return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", name));
		}
	}

	public static final class Biomes {
		public static final TagKey<Biome> IS_PLAINS = tag("is_plains");
		public static final TagKey<Biome> IS_SANDY = tag("is_sandy");
		public static final TagKey<Biome> IS_SNOWY = tag("is_snowy");
		public static final TagKey<Biome> IS_SWAMP = tag("is_swamp");
		public static final TagKey<Biome> IS_VOID = tag("is_void");
		public static final TagKey<Biome> IS_SAVANNA = tag("is_savanna");
		public static final TagKey<Biome> IS_JUNGLE = tag("is_jungle");
		public static final TagKey<Biome> IS_MUSHROOM = tag("is_mushroom");
		public static final TagKey<Biome> IS_COLD_OVERWORLD = tag("is_cold/overworld");

		private static TagKey<Biome> tag(String name) {
			return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", name));
		}
	}
}
