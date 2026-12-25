package org.violetmoon.quark.gametest;

import static org.violetmoon.quark.gametest.QuarkTestUtil.block;
import static org.violetmoon.quark.gametest.QuarkTestUtil.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.violetmoon.quark.addons.oddities.block.be.MatrixEnchantingTableBlockEntity;
import org.violetmoon.quark.addons.oddities.inventory.EnchantmentMatrix;
import org.violetmoon.quark.addons.oddities.inventory.MatrixEnchantingMenu;
import org.violetmoon.quark.addons.oddities.module.BackpackModule;
import org.violetmoon.quark.addons.oddities.module.MatrixEnchantingModule;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.base.components.QuarkDataComponents;
import org.violetmoon.quark.content.automation.module.FeedingTroughModule;
import org.violetmoon.quark.content.experimental.module.GameNerfsModule;
import org.violetmoon.quark.content.mobs.entity.Crab;
import org.violetmoon.quark.content.mobs.entity.Forgotten;
import org.violetmoon.quark.content.mobs.entity.Foxhound;
import org.violetmoon.quark.content.mobs.entity.Stoneling;
import org.violetmoon.quark.content.mobs.entity.Toretoise;
import org.violetmoon.quark.content.mobs.module.CrabsModule;
import org.violetmoon.quark.content.mobs.module.ForgottenModule;
import org.violetmoon.quark.content.mobs.module.FoxhoundModule;
import org.violetmoon.quark.content.mobs.module.ShibaModule;
import org.violetmoon.quark.content.mobs.module.StonelingsModule;
import org.violetmoon.quark.content.mobs.module.ToretoiseModule;
import org.violetmoon.quark.content.mobs.module.WraithModule;
import org.violetmoon.quark.content.tools.base.RuneColor;
import org.violetmoon.quark.content.tools.item.AncientTomeItem;
import org.violetmoon.quark.content.tools.module.AncientTomesModule;
import org.violetmoon.quark.content.tools.module.ColorRunesModule;
import org.violetmoon.quark.content.tools.recipe.SmithingRuneRecipe;
import org.violetmoon.zeta.block.SimpleFluidloggedBlock;
import org.violetmoon.zeta.event.bus.ZResult;
import org.violetmoon.zeta.util.ZetaTags;
import org.violetmoon.zetaimplfabric.event.play.FabricZEntityEvents;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * Tests covering 1.21.1-specific content, DataComponents, Fabric loot injection, and ported hooks.
 */
public class Quark121Tests implements FabricGameTest {

	// GlassShardModule (1.21.1): Fabric LootTableEvents.MODIFY injects shard drops for clear glass and all 16 stained colors
	@GameTest(template = EMPTY_STRUCTURE)
	public void allGlassColorsDropShards(GameTestHelper helper) {
		BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
		assertDropsShard(helper, Blocks.GLASS, item("clear_shard"), pos);
		for(DyeColor color : DyeColor.values()) {
			Block glass = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(color.getSerializedName() + "_stained_glass"));
			Item shard = item(color.getSerializedName() + "_shard");
			assertDropsShard(helper, glass, shard, pos);
		}
		helper.succeed();
	}

	private static void assertDropsShard(GameTestHelper helper, Block glass, Item expectedShard, BlockPos pos) {
		List<ItemStack> drops = Block.getDrops(glass.defaultBlockState(), helper.getLevel(), pos, null);
		int count = drops.stream().filter(s -> s.is(expectedShard)).mapToInt(ItemStack::getCount).sum();
		helper.assertTrue(count >= 1 && count <= 4, glass + " dropped " + drops + ", expected " + expectedShard);
	}

	// AncientWoodModule: ZLootTableLoad injects quark:ancient_sapling into vanilla sniffer digging loot table
	@GameTest(template = EMPTY_STRUCTURE)
	public void snifferDiggingDropsAncientSapling(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		LootTable table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.SNIFFER_DIGGING);
		Item sapling = item("ancient_sapling");
		LootParams params = new LootParams.Builder(level)
			.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(new BlockPos(2, 1, 2))))
			.withParameter(LootContextParams.THIS_ENTITY, FakePlayer.get(level))
			.create(LootContextParamSets.GIFT);

		boolean found = false;
		for(int i = 0; i < 200 && !found; i++) {
			for(ItemStack drop : table.getRandomItems(params)) {
				if(drop.is(sapling)) {
					found = true;
					break;
				}
			}
		}
		helper.assertTrue(found, "sniffer digging loot table never dropped quark:ancient_sapling in 200 rolls");
		helper.succeed();
	}

	// PetalsOnWaterModule / CherryGroveWaterPetalsModule (1.21.1): water_pink_petals survives only on source water and drops pink_petals
	@GameTest(template = EMPTY_STRUCTURE)
	public void waterPetalsSurviveOnWaterAndDrop(GameTestHelper helper) {
		Block waterPetals = block("water_pink_petals");
		BlockPos waterPos = new BlockPos(2, 1, 2);
		BlockPos stonePos = new BlockPos(4, 1, 2);
		helper.setBlock(waterPos, Blocks.WATER);
		helper.setBlock(stonePos, Blocks.STONE);

		BlockState state = waterPetals.defaultBlockState();
		helper.assertTrue(state.canSurvive(helper.getLevel(), helper.absolutePos(waterPos.above())), "water_pink_petals should survive on source water");
		helper.assertFalse(state.canSurvive(helper.getLevel(), helper.absolutePos(stonePos.above())), "water_pink_petals should not survive on stone");

		List<ItemStack> drops = Block.getDrops(state, helper.getLevel(), helper.absolutePos(waterPos.above()), null);
		helper.assertTrue(drops.stream().anyMatch(s -> s.is(Items.PINK_PETALS)), "water_pink_petals dropped " + drops);
		helper.succeed();
	}

	// AncientTomesModule + QuarkDataComponents.TOME_ENCHANTMENTS: Sharpness V sword + Sharpness tome -> Sharpness VI in anvil
	@GameTest(template = EMPTY_STRUCTURE)
	public void ancientTomeOverlevelsInAnvil(GameTestHelper helper) {
		Holder<Enchantment> sharpness = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);
		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
		sword.enchant(sharpness, sharpness.value().getMaxLevel());
		ItemStack tome = AncientTomeItem.getEnchantedItemStack(sharpness);

		FakePlayer player = FakePlayer.get(helper.getLevel());
		AnvilMenu menu = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));
		menu.getSlot(0).set(sword);
		menu.getSlot(1).set(tome);
		ItemStack out = menu.getSlot(2).getItem();

		int level = EnchantmentHelper.getItemEnchantmentLevel(sharpness, out);
		helper.assertTrue(level == sharpness.value().getMaxLevel() + 1, "expected Sharpness VI from ancient tome, got level " + level + " on " + out);
		helper.succeed();
	}

	// ColorRunesModule + SmithingRuneRecipe + QuarkDataComponents.RUNE_COLOR: smithing applies rune color and persists via Codec
	@GameTest(template = EMPTY_STRUCTURE)
	public void smithingRuneColorsEnchantedItem(GameTestHelper helper) {
		Holder<Enchantment> sharpness = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);
		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
		sword.enchant(sharpness, 1);

		SmithingRecipeInput input = new SmithingRecipeInput(new ItemStack(item("smithing_template_rune")), sword, new ItemStack(Items.RED_DYE));
		Optional<RecipeHolder<SmithingRecipe>> recipe = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, helper.getLevel());
		helper.assertTrue(recipe.isPresent() && recipe.get().value() instanceof SmithingRuneRecipe, "SmithingRuneRecipe did not match smithing_template_rune + enchanted sword + red_dye");

		ItemStack assembled = recipe.get().value().assemble(input, helper.getLevel().registryAccess());
		helper.assertTrue(ColorRunesModule.getStackColor(assembled) == RuneColor.RED, "expected RED rune color, got " + ColorRunesModule.getStackColor(assembled));

		var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
		Tag encoded = ItemStack.CODEC.encodeStart(ops, assembled).getOrThrow();
		ItemStack decoded = ItemStack.CODEC.parse(ops, encoded).getOrThrow();
		helper.assertTrue(ColorRunesModule.getStackColor(decoded) == RuneColor.RED, "RUNE_COLOR lost after ItemStack.CODEC round-trip");
		helper.assertTrue(ColorRunesModule.getStackColor(new ItemStack(item("smithing_template_rune"))) == RuneColor.RAINBOW, "smithing_template_rune should report RAINBOW via IRuneColorProvider");
		helper.succeed();
	}

	// SeedPouchItem + QuarkDataComponents.STORED_ITEM / ITEM_COUNT: absorbs seeds and round-trips through ItemStack.CODEC
	@GameTest(template = EMPTY_STRUCTURE)
	public void seedPouchStoresAndPersistsSeeds(GameTestHelper helper) {
		FakePlayer player = FakePlayer.get(helper.getLevel());
		ItemStack pouch = new ItemStack(item("seed_pouch"));
		Container inv = new SimpleContainer(1);
		inv.setItem(0, pouch);
		Slot slot = new Slot(inv, 0, 0, 0);

		final ItemStack[] cursor = { new ItemStack(Items.WHEAT_SEEDS, 16) };
		SlotAccess access = new SlotAccess() {
			@Override
			public ItemStack get() {
				return cursor[0];
			}

			@Override
			public boolean set(ItemStack stack) {
				cursor[0] = stack;
				return true;
			}
		};

		boolean handled = pouch.getItem().overrideOtherStackedOnMe(pouch, cursor[0], slot, ClickAction.SECONDARY, player, access);
		helper.assertTrue(handled, "seed pouch did not absorb wheat seeds");
		helper.assertTrue(cursor[0].isEmpty(), "seeds remained on cursor: " + cursor[0]);
		helper.assertTrue(Integer.valueOf(16).equals(pouch.get(QuarkDataComponents.ITEM_COUNT)), "expected ITEM_COUNT=16, got " + pouch.get(QuarkDataComponents.ITEM_COUNT));

		var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
		Tag encoded = ItemStack.CODEC.encodeStart(ops, pouch).getOrThrow();
		ItemStack decoded = ItemStack.CODEC.parse(ops, encoded).getOrThrow();
		helper.assertTrue(Integer.valueOf(16).equals(decoded.get(QuarkDataComponents.ITEM_COUNT)), "ITEM_COUNT lost after CODEC round-trip");
		helper.assertTrue(decoded.get(QuarkDataComponents.STORED_ITEM) != null && decoded.get(QuarkDataComponents.STORED_ITEM).stack().is(Items.WHEAT_SEEDS), "STORED_ITEM lost after CODEC round-trip");
		helper.succeed();
	}

	// GameNerfsModule: EntityElytraEvents.ALLOW (dimension-locked elytra) & GameRulesMixin -> ZEntityMobGriefing (selective mob griefing)
	@GameTest(template = EMPTY_STRUCTURE)
	public void gameNerfsElytraAndMobGriefingHooksWork(GameTestHelper helper) {
		GameNerfsModule module = Quark.ZETA.modules.get(GameNerfsModule.class);
		boolean wasEnabled = module.isEnabled();
		FakePlayer player = FakePlayer.get(helper.getLevel());
		Creeper creeper = helper.spawn(EntityType.CREEPER, new BlockPos(2, 1, 2));
		try {
			module.setEnabled(Quark.ZETA, true);
			module.configChanged(null);

			// Overworld is not in elytraAllowedDimensions (default: [minecraft:the_end])
			helper.assertFalse(EntityElytraEvents.ALLOW.invoker().allowElytraFlight(player), "EntityElytraEvents.ALLOW should block elytra in overworld when GameNerfsModule is enabled");

			// GameRulesMixin routes RULE_MOBGRIEFING through ZEntityMobGriefing; Creeper is in nonGriefingEntities
			Entity prev = FabricZEntityEvents.swapGriefer(creeper);
			boolean creeperCanGrief;
			try {
				creeperCanGrief = helper.getLevel().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
			} finally {
				FabricZEntityEvents.restoreGriefer(prev);
			}
			helper.assertFalse(creeperCanGrief, "ZEntityMobGriefing should disable mobGriefing for creeper when GameNerfsModule is enabled");
		} finally {
			module.setEnabled(Quark.ZETA, wasEnabled);
			module.configChanged(null);
		}
		helper.succeed();
	}

	// SimpleFluidloggedBlock (grate): getPickupSound(BlockState) matches the contained fluid
	@GameTest(template = EMPTY_STRUCTURE)
	public void fluidloggedGratePickupSoundMatchesFluid(GameTestHelper helper) {
		Block grate = block("grate");
		helper.assertTrue(grate instanceof SimpleFluidloggedBlock, "quark:grate should implement SimpleFluidloggedBlock");
		SimpleFluidloggedBlock fluidlogged = (SimpleFluidloggedBlock) grate;

		BlockState waterState = fluidlogged.withFluid(grate.defaultBlockState(), Fluids.WATER);
		Optional<SoundEvent> waterSound = fluidlogged.getPickupSound(waterState);
		helper.assertTrue(waterSound.isPresent() && waterSound.get() == SoundEvents.BUCKET_FILL, "expected BUCKET_FILL for waterlogged grate, got " + waterSound);

		BlockState lavaState = fluidlogged.withFluid(grate.defaultBlockState(), Fluids.LAVA);
		Optional<SoundEvent> lavaSound = fluidlogged.getPickupSound(lavaState);
		helper.assertTrue(lavaSound.isPresent() && lavaSound.get() == SoundEvents.BUCKET_FILL_LAVA, "expected BUCKET_FILL_LAVA for lavalogged grate, got " + lavaSound);
		helper.succeed();
	}

	// AncientTomesModule: creative tab population + stronghold library loot table injection + EnchantTome loot function
	@GameTest(template = EMPTY_STRUCTURE)
	public void ancientTomeCreativeAndStrongholdLoot(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		helper.assertTrue(!AncientTomesModule.validEnchants.isEmpty(), "AncientTomesModule.validEnchants should be populated by ZAddReloadListener");

		AncientTomeItem tomeItem = (AncientTomeItem) AncientTomesModule.ancient_tome;
		List<ItemStack> creativeItems = tomeItem.appendItemsToCreativeTab(level.registryAccess());
		helper.assertTrue(creativeItems.size() >= 20, "expected >= 20 ancient tomes in creative tab, got " + creativeItems.size());
		for (ItemStack stack : creativeItems) {
			helper.assertTrue(AncientTomesModule.getTomeEnchantment(stack) != null, "creative tab ancient tome missing TOME_ENCHANTMENTS: " + stack);
		}

		// Roll stronghold_library chest loot table to confirm ZLootTableLoad injected quark:ancient_tome with EnchantTome
		LootTable table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.STRONGHOLD_LIBRARY);
		LootParams params = new LootParams.Builder(level)
			.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
			.create(LootContextParamSets.CHEST);

		int tomeDrops = 0;
		for (int i = 0; i < 60; i++) {
			for (ItemStack drop : table.getRandomItems(params)) {
				if (drop.is(AncientTomesModule.ancient_tome)) {
					helper.assertTrue(AncientTomesModule.getTomeEnchantment(drop) != null, "stronghold_library ancient tome had no enchantment: " + drop);
					tomeDrops++;
				}
			}
		}
		helper.assertTrue(tomeDrops > 0, "expected quark:ancient_tome drops from minecraft:chests/stronghold_library across 60 rolls, got 0");
		helper.succeed();
	}

	// FabricZetaBiomeModifier + Mob spawn configs/predicates: verify all core Quark mobs are added to their biomes
	@GameTest(template = EMPTY_STRUCTURE)
	public void mobBiomeSpawnsAndPredicates(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);

		helper.assertTrue(ToretoiseModule.spawnConfig.isEnabled(), "ToretoiseModule.spawnConfig not enabled");
		helper.assertTrue(StonelingsModule.spawnConfig.isEnabled(), "StonelingsModule.spawnConfig not enabled");
		helper.assertTrue(CrabsModule.spawnConfig.isEnabled(), "CrabsModule.spawnConfig not enabled");
		helper.assertTrue(ShibaModule.spawnConfig.isEnabled(), "ShibaModule.spawnConfig not enabled");
		helper.assertTrue(FoxhoundModule.spawnConfig.isEnabled(), "FoxhoundModule.spawnConfig not enabled");
		helper.assertTrue(WraithModule.spawnConfig.isEnabled(), "WraithModule.spawnConfig not enabled");

		Biome plains = biomes.getOrThrow(Biomes.PLAINS);
		Biome dripstone = biomes.getOrThrow(Biomes.DRIPSTONE_CAVES);
		Biome beach = biomes.getOrThrow(Biomes.BEACH);
		Biome stonyPeaks = biomes.getOrThrow(Biomes.STONY_PEAKS);
		Biome netherWastes = biomes.getOrThrow(Biomes.NETHER_WASTES);
		Biome soulSandValley = biomes.getOrThrow(Biomes.SOUL_SAND_VALLEY);

		helper.assertTrue(hasSpawn(plains, MobCategory.MONSTER, ToretoiseModule.toretoiseType), "toretoise missing from plains MONSTER spawns");
		helper.assertTrue(hasSpawn(dripstone, MobCategory.MONSTER, ToretoiseModule.toretoiseType), "toretoise missing from dripstone_caves MONSTER spawns");
		helper.assertTrue(!hasSpawn(netherWastes, MobCategory.MONSTER, ToretoiseModule.toretoiseType), "toretoise should not be in nether_wastes spawns");
		helper.assertTrue(hasSpawn(dripstone, MobCategory.MONSTER, StonelingsModule.stonelingType), "stoneling missing from dripstone_caves MONSTER spawns");
		helper.assertTrue(hasSpawn(beach, MobCategory.CREATURE, CrabsModule.crabType), "crab missing from beach CREATURE spawns");
		helper.assertTrue(hasSpawn(stonyPeaks, MobCategory.CREATURE, ShibaModule.shibaType), "shiba missing from stony_peaks CREATURE spawns");
		helper.assertTrue(hasSpawn(netherWastes, MobCategory.MONSTER, FoxhoundModule.foxhoundType), "foxhound missing from nether_wastes MONSTER spawns");
		helper.assertTrue(netherWastes.getMobSettings().getMobSpawnCost(FoxhoundModule.foxhoundType) == null, "foxhound in nether_wastes should not have soul_sand_valley spawn cost");
		helper.assertTrue(hasSpawn(soulSandValley, MobCategory.MONSTER, FoxhoundModule.foxhoundType), "foxhound missing from soul_sand_valley MONSTER spawns");
		helper.assertTrue(soulSandValley.getMobSettings().getMobSpawnCost(FoxhoundModule.foxhoundType) != null, "foxhound in soul_sand_valley should have spawn cost");
		helper.assertTrue(hasSpawn(soulSandValley, MobCategory.MONSTER, WraithModule.wraithType), "wraith missing from soul_sand_valley MONSTER spawns");
		helper.assertTrue(soulSandValley.getMobSettings().getMobSpawnCost(WraithModule.wraithType) != null, "wraith in soul_sand_valley should have spawn cost");

		// Verify Toretoise and Stoneling spawnPredicate & checkSpawnRules on deepslate at Y <= 0 in darkness
		BlockPos caveFloor = helper.absolutePos(new BlockPos(2, 1, 2));
		// Build a dark deepslate enclosure at a safe Y <= 0 directly in the flat gametest world (flat world starts at Y=-60)
		for (int dx = 0; dx <= 4; dx++) {
			for (int dz = 0; dz <= 4; dz++) {
				for (int dy = 0; dy <= 3; dy++) {
					BlockPos p = helper.absolutePos(new BlockPos(dx, dy, dz));
					boolean border = dx == 0 || dx == 4 || dz == 0 || dz == 4 || dy == 0 || dy == 3;
					level.setBlock(p, border ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
				}
			}
		}
		BlockPos spawnPos = helper.absolutePos(new BlockPos(2, 1, 2));
		helper.assertTrue(spawnPos.getY() <= ToretoiseModule.maxYLevel, "gametest spawnPos should be at Y <= 0, got " + spawnPos.getY());

		// Verify Crab & Foxhound spawnPredicate on sand / netherrack
		BlockPos sandPos = helper.absolutePos(new BlockPos(6, 1, 2));
		level.setBlock(sandPos.below(), Blocks.SAND.defaultBlockState(), 3);
		level.setBlock(sandPos, Blocks.AIR.defaultBlockState(), 3);
		helper.assertTrue(Crab.spawnPredicate(CrabsModule.crabType, level, MobSpawnType.NATURAL, sandPos, level.random),
			"Crab.spawnPredicate failed on sand under sky light");

		BlockPos netherrackPos = helper.absolutePos(new BlockPos(8, 1, 2));
		level.setBlock(netherrackPos.below(), Blocks.NETHERRACK.defaultBlockState(), 3);
		level.setBlock(netherrackPos, Blocks.AIR.defaultBlockState(), 3);
		helper.assertTrue(Foxhound.spawnPredicate(FoxhoundModule.foxhoundType, level, MobSpawnType.NATURAL, netherrackPos, level.random),
			"Foxhound.spawnPredicate failed on netherrack");

		// Wait a few ticks for the light engine to darken the deepslate enclosure
		helper.runAfterDelay(5, () -> {
			String diag = "diff=" + level.getDifficulty()
				+ ", light=" + level.getMaxLocalRawBrightness(spawnPos)
				+ ", below=" + level.getBlockState(spawnPos.below())
				+ ", validSpawn=" + level.getBlockState(spawnPos.below()).isValidSpawn(level, spawnPos.below(), ToretoiseModule.toretoiseType);
			helper.assertTrue(SpawnPlacements.checkSpawnRules(ToretoiseModule.toretoiseType, level, MobSpawnType.NATURAL, spawnPos, level.random),
				"Toretoise SpawnPlacements.checkSpawnRules failed (" + diag + ")");
			helper.assertTrue(SpawnPlacements.checkSpawnRules(StonelingsModule.stonelingType, level, MobSpawnType.NATURAL, spawnPos, level.random),
				"Stoneling SpawnPlacements.checkSpawnRules failed (" + diag + ")");

			Toretoise toretoise = ToretoiseModule.toretoiseType.create(level);
			toretoise.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
			helper.assertTrue(toretoise.checkSpawnRules(level, MobSpawnType.NATURAL), "Toretoise.checkSpawnRules failed on deepslate in overworld");

			Stoneling stoneling = StonelingsModule.stonelingType.create(level);
			stoneling.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
			helper.assertTrue(stoneling.checkSpawnRules(level, MobSpawnType.NATURAL), "Stoneling.checkSpawnRules failed on deepslate in overworld");

			helper.succeed();
		});
	}

	// Toretoise.hurt + dropOre: hitting a Toretoise carrying ore with a pickaxe drops ore without throwing on LootContextParams.TOOL
	@GameTest(template = EMPTY_STRUCTURE)
	public void toretoiseBackMiningDropsOre(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
		Toretoise toretoise = ToretoiseModule.toretoiseType.create(level);
		toretoise.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		toretoise.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
		level.addFreshEntity(toretoise);
		helper.assertTrue(toretoise.getOreType() > 0, "finalizeSpawn should give Toretoise ore on its back");

		FakePlayer player = FakePlayer.get(level);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
		float healthBefore = toretoise.getHealth();
		boolean damaged = toretoise.hurt(level.damageSources().playerAttack(player), 4.0F);
		helper.assertFalse(damaged, "mining Toretoise ore with pickaxe should harvest ore instead of hurting Toretoise");
		helper.assertTrue(toretoise.getOreType() == 0, "Toretoise ore should be cleared after mining");
		helper.assertTrue(toretoise.getHealth() == healthBefore, "Toretoise should not lose health when mining its ore");

		List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, toretoise.getBoundingBox().inflate(3.0));
		helper.assertTrue(!drops.isEmpty(), "expected ore ItemEntity drops when mining Toretoise back");
		helper.succeed();
	}

	// MatrixEnchantingMenu + c:enchanting_fuels: lapis lazuli is accepted by the fuel slot
	@GameTest(template = EMPTY_STRUCTURE)
	public void matrixEnchantingAcceptsLapisFuel(GameTestHelper helper) {
		ItemStack lapis = new ItemStack(Items.LAPIS_LAZULI);
		helper.assertTrue(lapis.is(ZetaTags.Items.ENCHANTING_FUELS), "minecraft:lapis_lazuli not in c:enchanting_fuels");

		BlockPos rel = new BlockPos(2, 1, 2);
		helper.setBlock(rel, block("matrix_enchanter"));
		MatrixEnchantingTableBlockEntity be = (MatrixEnchantingTableBlockEntity) helper.getBlockEntity(rel);
		FakePlayer player = FakePlayer.get(helper.getLevel());
		MatrixEnchantingMenu menu = new MatrixEnchantingMenu(1, player.getInventory(), be);
		helper.assertTrue(menu.getSlot(1).mayPlace(lapis), "MatrixEnchantingMenu lapis slot rejected minecraft:lapis_lazuli");
		helper.succeed();
	}

	// MatrixEnchanting: enchantability via FabricItemExtensions, short-block gap, piece add/rotate/place/merge, books, and candle influence
	@GameTest(template = EMPTY_STRUCTURE)
	public void matrixEnchantingFullWorkflow(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		HolderLookup.RegistryLookup<Enchantment> enchants = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		Holder<Enchantment> efficiency = enchants.getOrThrow(Enchantments.EFFICIENCY);
		Holder<Enchantment> sharpness = enchants.getOrThrow(Enchantments.SHARPNESS);
		Holder<Enchantment> piercing = enchants.getOrThrow(Enchantments.PIERCING);

		// Enchantability lookup via Zeta extensions must delegate to Item#getEnchantmentValue
		ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
		ItemStack book = new ItemStack(Items.BOOK);
		ItemStack shears = new ItemStack(Items.SHEARS);
		helper.assertTrue(Quark.ZETA.itemExtensions.get(pick).getEnchantmentValueZeta(pick) == 10, "diamond_pickaxe enchantability should be 10");
		helper.assertTrue(Quark.ZETA.itemExtensions.get(book).getEnchantmentValueZeta(book) == 1, "book enchantability should be 1");
		helper.assertTrue(Quark.ZETA.itemExtensions.get(shears).getEnchantmentValueZeta(shears) == 0, "shears enchantability should be 0");

		// Primary enchantment eligibility matches vanilla/Fabric canBeEnchantedWith (no anvil-only Sharpness on Axe; Pickarang allows Piercing)
		helper.assertFalse(new ItemStack(Items.DIAMOND_AXE).canBeEnchantedWith(sharpness, EnchantingContext.PRIMARY), "diamond axe should not accept Sharpness as a primary enchant");
		helper.assertTrue(new ItemStack(item("pickarang")).canBeEnchantedWith(piercing, EnchantingContext.PRIMARY), "pickarang should accept Piercing as a primary enchant");

		// Place Matrix Enchanter with 16 bookshelves around it (10 south + 6 east)
		BlockPos rel = new BlockPos(3, 2, 3);
		BlockPos abs = helper.absolutePos(rel);
		helper.setBlock(rel, block("matrix_enchanter"));
		for(int x = -2; x <= 2; x++) {
			for(int y = 0; y <= 1; y++) {
				helper.setBlock(rel.offset(x, y, 2), Blocks.BOOKSHELF);
			}
		}
		for(int z = -1; z <= 1; z++) {
			for(int y = 0; y <= 1; y++) {
				helper.setBlock(rel.offset(2, y, z), Blocks.BOOKSHELF);
			}
		}

		// Carpet gap (short block <= 3px) keeps full power (15 cap); stone at the same gap drops it to 14
		helper.setBlock(rel.offset(0, 0, 1), Blocks.WHITE_CARPET);
		helper.assertTrue(MatrixEnchantingTableBlockEntity.calculateBookshelfPower(level, abs) == 15,
			"expected bookshelf power 15 with carpet gap, got " + MatrixEnchantingTableBlockEntity.calculateBookshelfPower(level, abs));
		helper.setBlock(rel.offset(0, 0, 1), Blocks.STONE);
		helper.assertTrue(MatrixEnchantingTableBlockEntity.calculateBookshelfPower(level, abs) == 14,
			"expected bookshelf power 14 with stone gap, got " + MatrixEnchantingTableBlockEntity.calculateBookshelfPower(level, abs));
		helper.setBlock(rel.offset(0, 0, 1), Blocks.WHITE_CARPET);

		MatrixEnchantingTableBlockEntity be = (MatrixEnchantingTableBlockEntity) helper.getBlockEntity(rel);

		// Putting shears (0 enchantability in #c:enchantables) sets zeroEnchantabilityButInTag and blocks generation
		be.setItem(0, shears);
		be.tick();
		helper.assertTrue(be.zeroEnchantabilityButInTag, "shears should set zeroEnchantabilityButInTag");
		helper.assertFalse(be.matrix.canGeneratePiece(be), "shears should not allow piece generation when allowZeroEnchantability is false");

		// Swapping to diamond pickaxe must reset zeroEnchantabilityButInTag and allow generation
		be.setItem(0, pick);
		be.setItem(1, new ItemStack(Items.LAPIS_LAZULI, 4));
		be.tick();
		helper.assertFalse(be.zeroEnchantabilityButInTag, "zeroEnchantabilityButInTag did not reset when switching to diamond pickaxe");
		helper.assertTrue(be.enchantability == 10, "expected enchantability 10, got " + be.enchantability);
		helper.assertTrue(be.bookshelfPower == 15, "expected bookshelfPower 15, got " + be.bookshelfPower);
		helper.assertTrue(be.charge == MatrixEnchantingModule.chargePerLapis, "expected lapis charge " + MatrixEnchantingModule.chargePerLapis + ", got " + be.charge);
		helper.assertTrue(be.matrix != null && be.matrix.canGeneratePiece(be), "diamond pickaxe should be able to generate matrix pieces");

		FakePlayer player = FakePlayer.get(level);
		boolean prevInstabuild = player.getAbilities().instabuild;
		int prevXpLevel = player.experienceLevel;
		try {
			player.getAbilities().instabuild = false;
			player.experienceLevel = 100;

			// Generate piece, rotate it, place it, and verify output pickaxe gets enchanted
			be.onOperation(player, MatrixEnchantingTableBlockEntity.OPER_ADD, 0, 0, 0);
			helper.assertTrue(be.matrix.benchedPieces.size() == 1, "expected 1 benched piece after OPER_ADD, got " + be.matrix.benchedPieces.size());
			helper.assertTrue(be.charge == MatrixEnchantingModule.chargePerLapis - 1, "expected charge to decrease by 1");
			helper.assertTrue(be.getItem(0).has(QuarkDataComponents.STACK_MATRIX), "slot 0 item should store STACK_MATRIX after OPER_ADD");

			int pieceId = be.matrix.benchedPieces.getFirst();
			EnchantmentMatrix.Piece piece = be.matrix.pieces.get(pieceId);
			int beforeX = piece.blocks[1][0];
			int beforeY = piece.blocks[1][1];
			be.onOperation(player, MatrixEnchantingTableBlockEntity.OPER_ROTATE, pieceId, 0, 0);
			helper.assertTrue(piece.blocks[1][0] == beforeY && piece.blocks[1][1] == -beforeX, "OPER_ROTATE did not rotate piece blocks");

			boolean placed = false;
			for(int x = 0; x < EnchantmentMatrix.MATRIX_WIDTH && !placed; x++) {
				for(int y = 0; y < EnchantmentMatrix.MATRIX_HEIGHT && !placed; y++) {
					if(be.matrix.canPlace(piece, x, y)) {
						be.onOperation(player, MatrixEnchantingTableBlockEntity.OPER_PLACE, pieceId, x, y);
						placed = true;
					}
				}
			}
			helper.assertTrue(placed && be.matrix.placedPieces.contains(pieceId), "failed to place generated piece on matrix");
			be.tick();
			ItemStack outPick = be.getItem(2);
			helper.assertTrue(outPick.is(Items.DIAMOND_PICKAXE), "expected enchanted diamond pickaxe in output slot, got " + outPick);
			helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(piece.enchant, outPick) == piece.level, "output pickaxe missing placed enchantment");
			helper.assertFalse(outPick.has(QuarkDataComponents.STACK_MATRIX), "output pickaxe should not retain STACK_MATRIX");

			// Merge two Efficiency I pieces -> Efficiency II
			EnchantmentMatrix.Piece placedEff = new EnchantmentMatrix.Piece();
			placedEff.enchant = efficiency;
			placedEff.level = 1;
			placedEff.blocks = new int[][] { { 0, 0 } };
			placedEff.x = 0;
			placedEff.y = 0;
			EnchantmentMatrix.Piece hoverEff = new EnchantmentMatrix.Piece();
			hoverEff.enchant = efficiency;
			hoverEff.level = 1;
			hoverEff.blocks = new int[][] { { 0, 0 } };
			be.matrix.pieces.clear();
			be.matrix.placedPieces.clear();
			be.matrix.benchedPieces.clear();
			be.matrix.pieces.put(10, placedEff);
			be.matrix.pieces.put(11, hoverEff);
			be.matrix.placedPieces.add(10);
			be.matrix.benchedPieces.add(11);
			be.onOperation(player, MatrixEnchantingTableBlockEntity.OPER_MERGE, 10, 11, 0);
			be.tick();
			helper.assertTrue(placedEff.level == 2, "OPER_MERGE should upgrade Efficiency I to II, got " + placedEff.level);
			helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(efficiency, be.getItem(2)) == 2, "output pickaxe should have Efficiency II after merge");

			// Book enchanting: generate & place a piece and verify output becomes an Enchanted Book
			be.setItem(0, book);
			be.tick();
			helper.assertTrue(be.enchantability == 1 && !be.zeroEnchantabilityButInTag, "book should have enchantability 1 and zeroEnchantabilityButInTag=false");
			helper.assertTrue(be.matrix != null && be.matrix.canGeneratePiece(be), "book should allow piece generation");
			be.onOperation(player, MatrixEnchantingTableBlockEntity.OPER_ADD, 0, 0, 0);
			helper.assertTrue(be.matrix.benchedPieces.size() == 1, "expected 1 benched piece for book");
			int bookPieceId = be.matrix.benchedPieces.getFirst();
			EnchantmentMatrix.Piece bookPiece = be.matrix.pieces.get(bookPieceId);
			boolean placedBook = false;
			for(int x = 0; x < EnchantmentMatrix.MATRIX_WIDTH && !placedBook; x++) {
				for(int y = 0; y < EnchantmentMatrix.MATRIX_HEIGHT && !placedBook; y++) {
					if(be.matrix.canPlace(bookPiece, x, y)) {
						be.onOperation(player, MatrixEnchantingTableBlockEntity.OPER_PLACE, bookPieceId, x, y);
						placedBook = true;
					}
				}
			}
			helper.assertTrue(placedBook, "failed to place book piece on matrix");
			be.tick();
			ItemStack outBook = be.getItem(2);
			helper.assertTrue(outBook.is(Items.ENCHANTED_BOOK), "expected Enchanted Book in output slot, got " + outBook);
			helper.assertTrue(EnchantmentHelper.getEnchantmentsForCrafting(outBook).getLevel(bookPiece.enchant) == bookPiece.level, "output enchanted book missing placed enchantment");
		} finally {
			player.getAbilities().instabuild = prevInstabuild;
			player.experienceLevel = prevXpLevel;
		}

		// Candle influencing (Blue candle boosts Efficiency; Soul Sand beneath inverts it to dampen)
		helper.setBlock(rel.offset(-2, 0, 0), Blocks.BLUE_CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true).setValue(CandleBlock.CANDLES, 4));
		be.updateEnchantPower();
		helper.assertTrue(Integer.valueOf(4).equals(be.influences.get(efficiency.value())),
			"expected +4 Efficiency influence from 4 lit blue candles, got " + be.influences.get(efficiency.value()));
		helper.setBlock(rel.offset(-2, -1, 0), Blocks.SOUL_SAND);
		be.updateEnchantPower();
		helper.assertTrue(Integer.valueOf(-4).equals(be.influences.get(efficiency.value())),
			"expected -4 Efficiency influence from 4 lit blue candles on soul sand, got " + be.influences.get(efficiency.value()));

		helper.succeed();
	}

	// FeedingTroughModule + BackpackModule: standard MenuType (not ExtendedScreenHandlerType) so plain openMenu works, and backpack default dye color is leather brown
	@GameTest(template = EMPTY_STRUCTURE)
	public void feedingTroughAndBackpackMenusOpenCleanly(GameTestHelper helper) {
		helper.assertFalse(FeedingTroughModule.menuType instanceof ExtendedScreenHandlerType, "FeedingTroughModule.menuType must not be ExtendedScreenHandlerType");
		helper.assertFalse(BackpackModule.menuType instanceof ExtendedScreenHandlerType, "BackpackModule.menuType must not be ExtendedScreenHandlerType");
		helper.assertTrue(Quark.ZETA.dyeables.getColor(new ItemStack(item("backpack"))).rgb() == net.minecraft.world.item.component.DyedItemColor.LEATHER_COLOR,
			"undyed backpack should default to leather brown");
		helper.succeed();
	}

	// SmithingRuneRecipe: re-dyeing an item from color A to color B directly overwrites to B (not blank), blocks B->B, and empty addition produces blank
	@GameTest(template = EMPTY_STRUCTURE)
	public void smithingRuneRedyeDirectOverwrite(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Holder<Enchantment> eff = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.EFFICIENCY);
		ItemStack pick = new ItemStack(Items.NETHERITE_PICKAXE);
		pick.enchant(eff, 1);

		ItemStack template = new ItemStack(ColorRunesModule.rune);

		// A: Pink
		SmithingRecipeInput toPink = new SmithingRecipeInput(template, pick, new ItemStack(Items.PINK_DYE));
		Optional<RecipeHolder<SmithingRecipe>> pinkHolder = level.getRecipeManager().getRecipeFor(RecipeType.SMITHING, toPink, level);
		helper.assertTrue(pinkHolder.isPresent() && pinkHolder.get().value() instanceof SmithingRuneRecipe, "expected SmithingRuneRecipe for pink dye");
		ItemStack pinkPick = pinkHolder.get().value().assemble(toPink, level.registryAccess());
		helper.assertTrue(ColorRunesModule.getStackColor(pinkPick) == RuneColor.PINK, "expected PINK after first dye");

		// A -> B: Pink -> Black
		SmithingRecipeInput pinkToBlack = new SmithingRecipeInput(template, pinkPick, new ItemStack(Items.BLACK_DYE));
		Optional<RecipeHolder<SmithingRecipe>> blackHolder = level.getRecipeManager().getRecipeFor(RecipeType.SMITHING, pinkToBlack, level);
		helper.assertTrue(blackHolder.isPresent() && blackHolder.get().value() instanceof SmithingRuneRecipe, "expected SmithingRuneRecipe for black dye");
		ItemStack blackPick = blackHolder.get().value().assemble(pinkToBlack, level.registryAccess());
		helper.assertTrue(ColorRunesModule.getStackColor(blackPick) == RuneColor.BLACK, "expected direct overwrite to BLACK, not blank");

		// B -> B: Black -> Black is blocked (returns EMPTY)
		SmithingRecipeInput blackToBlack = new SmithingRecipeInput(template, blackPick, new ItemStack(Items.BLACK_DYE));
		helper.assertTrue(blackHolder.get().value().assemble(blackToBlack, level.registryAccess()).isEmpty(), "re-dyeing same color should return EMPTY");

		// Empty addition -> BLANK
		SmithingRecipeInput toBlank = new SmithingRecipeInput(template, blackPick, ItemStack.EMPTY);
		Optional<RecipeHolder<SmithingRecipe>> blankHolder = level.getRecipeManager().getRecipeFor(RecipeType.SMITHING, toBlank, level);
		helper.assertTrue(blankHolder.isPresent() && blankHolder.get().value() instanceof SmithingRuneRecipe, "expected SmithingRuneRecipe for blank");
		ItemStack blankPick = blankHolder.get().value().assemble(toBlank, level.registryAccess());
		helper.assertTrue(ColorRunesModule.getStackColor(blankPick) == RuneColor.BLANK, "empty addition should produce BLANK");
		helper.succeed();
	}

	// ServerLevelMixin + FabricZEntityEvents: death-drop capture intercepts ItemEntity flushed directly to ServerLevel#addFreshEntity
	// (e.g. by PuzzlesLib or SophisticatedCore RETURN hooks running before Zeta's priority-1500 dropAllDeathLoot RETURN)
	@GameTest(template = EMPTY_STRUCTURE)
	public void deathDropCaptureInterceptsFlushedServerLevelDrops(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
		ItemEntity flushedDrop = new ItemEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, new ItemStack(Items.DIAMOND));
		List<ItemEntity> captured = new ArrayList<>();

		FabricZEntityEvents.pushDeathDropCapture(level, captured);
		try {
			helper.assertTrue(level.addFreshEntity(flushedDrop), "addFreshEntity should return true while capturing");
			// Duplicate flush should not add twice
			helper.assertTrue(level.addFreshEntity(flushedDrop), "duplicate addFreshEntity should return true while capturing");
		} finally {
			FabricZEntityEvents.popDeathDropCapture();
		}

		helper.assertTrue(captured.size() == 1 && captured.get(0) == flushedDrop, "expected flushed drop captured exactly once, got " + captured.size());
		helper.assertTrue(level.getEntity(flushedDrop.getUUID()) == null, "captured drop must not have entered ServerLevel yet");

		// After pop, addFreshEntity spawns normally
		helper.assertTrue(level.addFreshEntity(flushedDrop), "addFreshEntity after pop should succeed");
		helper.assertTrue(level.getEntity(flushedDrop.getUUID()) == flushedDrop, "drop should exist in ServerLevel after pop");
		flushedDrop.discard();
		helper.succeed();
	}

	// FabricZEntityEvents.CheckSpawn + ForgottenModule: CheckSpawn#getResult() defaults to true so natural skeletons below maxHeightForSpawn can be replaced by a Forgotten
	@GameTest(template = EMPTY_STRUCTURE)
	public void forgottenReplacesNaturalSkeletonBelowMaxHeight(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ForgottenModule module = Quark.ZETA.modules.get(ForgottenModule.class);
		double prevRate = module.forgottenSpawnRate;
		int prevMaxY = module.maxHeightForSpawn;

		BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
		helper.assertTrue(pos.getY() < 0, "gametest position should be below Y=0, got " + pos.getY());
		var searchBox = new net.minecraft.world.phys.AABB(pos).inflate(2.0);

		try {
			module.forgottenSpawnRate = 1.0;
			module.maxHeightForSpawn = 0;

			// Natural skeleton below maxHeightForSpawn -> replaced by Forgotten and original spawn denied
			Skeleton naturalSkeleton = EntityType.SKELETON.create(level);
			naturalSkeleton.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			ZResult naturalRes = FabricZEntityEvents.fireCheckSpawn(naturalSkeleton, level, naturalSkeleton.getX(), naturalSkeleton.getY(), naturalSkeleton.getZ(), null, MobSpawnType.NATURAL);
			helper.assertTrue(naturalRes == ZResult.DENY, "expected CheckSpawn to return DENY when Forgotten replaces Skeleton, got " + naturalRes);

			List<Forgotten> spawned = level.getEntitiesOfClass(Forgotten.class, searchBox);
			helper.assertTrue(spawned.size() == 1, "expected 1 Forgotten spawned, got " + spawned.size());
			Forgotten forgotten = spawned.getFirst();
			helper.assertTrue(forgotten.getItemBySlot(EquipmentSlot.HEAD).is(ForgottenModule.forgotten_hat), "spawned Forgotten missing forgotten_hat");
			helper.assertTrue(forgotten.getMainHandItem().is(Items.BOW), "spawned Forgotten missing bow in main hand");
			forgotten.discard();

			// Spawner skeleton -> never replaced
			Skeleton spawnerSkeleton = EntityType.SKELETON.create(level);
			spawnerSkeleton.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			ZResult spawnerRes = FabricZEntityEvents.fireCheckSpawn(spawnerSkeleton, level, spawnerSkeleton.getX(), spawnerSkeleton.getY(), spawnerSkeleton.getZ(), null, MobSpawnType.SPAWNER);
			helper.assertTrue(spawnerRes != ZResult.DENY, "spawner skeleton should not be replaced by Forgotten");
			helper.assertTrue(level.getEntitiesOfClass(Forgotten.class, searchBox).isEmpty(), "spawner skeleton should not spawn Forgotten");

			// Skeleton above maxHeightForSpawn -> not replaced
			module.maxHeightForSpawn = pos.getY() - 5;
			Skeleton highSkeleton = EntityType.SKELETON.create(level);
			highSkeleton.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
			ZResult highRes = FabricZEntityEvents.fireCheckSpawn(highSkeleton, level, highSkeleton.getX(), highSkeleton.getY(), highSkeleton.getZ(), null, MobSpawnType.NATURAL);
			helper.assertTrue(highRes != ZResult.DENY, "skeleton above maxHeightForSpawn should not be replaced");
			helper.assertTrue(level.getEntitiesOfClass(Forgotten.class, searchBox).isEmpty(), "skeleton above maxHeightForSpawn should not spawn Forgotten");
		} finally {
			module.forgottenSpawnRate = prevRate;
			module.maxHeightForSpawn = prevMaxY;
		}
		helper.succeed();
	}

	// ConfigEventDispatcher + FabricBackedConfig: duplicate reload callbacks with identical values are skipped
	@GameTest(template = EMPTY_STRUCTURE)
	public void configReloadDeduplicatesUnchangedFlush(GameTestHelper helper) {
		var general = Quark.ZETA.configManager.getGeneralSection();
		@SuppressWarnings("unchecked")
		var def = (org.violetmoon.zeta.config.ValueDefinition<Boolean>) general.getValues().stream()
			.filter(v -> v.defaultValue instanceof Boolean)
			.findFirst().orElseThrow();

		int[] reloads = { 0 };
		boolean[] active = { false };
		Quark.ZETA.configManager.addOnReloadListener("gametest_dedup", ignored -> {
			if (active[0])
				reloads[0]++;
		});
		active[0] = true;

		boolean original = Quark.ZETA.configInternals.get(def);
		try {
			// Unchanged flush should be skipped
			Quark.ZETA.configInternals.flush();
			helper.assertTrue(reloads[0] == 0, "unchanged flush should not trigger reload, got " + reloads[0]);

			// Changing value and flushing twice should only reload once
			Quark.ZETA.configInternals.set(def, !original);
			Quark.ZETA.configInternals.flush();
			Quark.ZETA.configInternals.flush();
			helper.assertTrue(reloads[0] == 1, "expected exactly 1 reload after change + duplicate flush, got " + reloads[0]);

			// Restoring value and flushing twice should reload once more
			Quark.ZETA.configInternals.set(def, original);
			Quark.ZETA.configInternals.flush();
			Quark.ZETA.configInternals.flush();
			helper.assertTrue(reloads[0] == 2, "expected 2 reloads after restore + duplicate flush, got " + reloads[0]);
		} finally {
			active[0] = false;
			if (!Boolean.valueOf(original).equals(Quark.ZETA.configInternals.get(def))) {
				Quark.ZETA.configInternals.set(def, original);
				Quark.ZETA.configInternals.flush();
			}
		}
		helper.succeed();
	}

	private static boolean hasSpawn(Biome biome, MobCategory category, EntityType<?> type) {
		return biome.getMobSettings().getMobs(category).unwrap().stream().anyMatch(d -> d.type == type);
	}
}
