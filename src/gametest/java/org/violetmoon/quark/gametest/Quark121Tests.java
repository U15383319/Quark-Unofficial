package org.violetmoon.quark.gametest;

import static org.violetmoon.quark.gametest.QuarkTestUtil.block;
import static org.violetmoon.quark.gametest.QuarkTestUtil.item;

import java.util.List;
import java.util.Optional;

import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.base.components.QuarkDataComponents;
import org.violetmoon.quark.content.experimental.module.GameNerfsModule;
import org.violetmoon.quark.content.tools.base.RuneColor;
import org.violetmoon.quark.content.tools.item.AncientTomeItem;
import org.violetmoon.quark.content.tools.module.ColorRunesModule;
import org.violetmoon.quark.content.tools.recipe.SmithingRuneRecipe;
import org.violetmoon.zeta.block.SimpleFluidloggedBlock;
import org.violetmoon.zetaimplfabric.event.play.FabricZEntityEvents;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.monster.Creeper;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
}
