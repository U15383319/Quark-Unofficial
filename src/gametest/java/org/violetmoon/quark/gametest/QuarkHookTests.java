package org.violetmoon.quark.gametest;

import java.util.ArrayList;
import java.util.List;

import org.violetmoon.zetaimplfabric.event.play.FabricZEntityEvents;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantmentTableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Checks the vanilla call sites of Zeta's block extensions (Forge IForgeBlock hooks) in a real level.
 */
public class QuarkHookTests implements FabricGameTest {

	// getEnchantPowerBonus: Quark bookshelves aren't in minecraft:enchantment_power_provider
	@GameTest(template = EMPTY_STRUCTURE)
	public void bookshelfPowersEnchantingTable(GameTestHelper helper) {
		BlockPos table = new BlockPos(3, 1, 3);
		helper.setBlock(table, Blocks.ENCHANTING_TABLE);
		helper.setBlock(table.offset(-2, 0, 0), quark("spruce_bookshelf"));
		helper.assertTrue(EnchantmentTableBlock.isValidBookShelf(helper.getLevel(), helper.absolutePos(table), new BlockPos(-2, 0, 0)), "spruce bookshelf gives no enchanting power");
		helper.succeed();
	}

	// canSustainPlant: saplings grow on hedges
	@GameTest(template = EMPTY_STRUCTURE)
	public void saplingSurvivesOnHedge(GameTestHelper helper) {
		BlockPos soil = new BlockPos(3, 1, 3);
		helper.setBlock(soil, quark("oak_hedge"));
		BlockState sapling = Blocks.OAK_SAPLING.defaultBlockState();
		helper.assertTrue(sapling.canSurvive(helper.getLevel(), helper.absolutePos(soil.above())), "sapling can't stay on a hedge");

		helper.setBlock(soil, Blocks.STONE);
		helper.assertFalse(sapling.canSurvive(helper.getLevel(), helper.absolutePos(soil.above())), "sapling can stay on stone");
		helper.succeed();
	}

	// isLadder: rope is climbable
	@GameTest(template = EMPTY_STRUCTURE)
	public void ropeIsLadder(GameTestHelper helper) {
		BlockPos pos = new BlockPos(3, 2, 3);
		helper.setBlock(pos.above(), Blocks.STONE);
		helper.setBlock(pos, quark("rope"));
		Zombie zombie = helper.spawn(EntityType.ZOMBIE, pos);
		helper.assertTrue(zombie.onClimbable(), "zombie in rope isn't climbing");
		helper.succeed();
	}

	// ServerLevelMixin + FabricZEntityEvents: death-drop capture intercepts ItemEntity flushed directly to ServerLevel#addFreshEntity
	@GameTest(template = EMPTY_STRUCTURE)
	public void deathDropCaptureInterceptsFlushedServerLevelDrops(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
		ItemEntity flushedDrop = new ItemEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, new ItemStack(Items.DIAMOND));
		List<ItemEntity> captured = new ArrayList<>();

		FabricZEntityEvents.pushDeathDropCapture(level, captured);
		try {
			helper.assertTrue(level.addFreshEntity(flushedDrop), "addFreshEntity should return true while capturing");
			helper.assertTrue(level.addFreshEntity(flushedDrop), "duplicate addFreshEntity should return true while capturing");
		} finally {
			FabricZEntityEvents.popDeathDropCapture();
		}

		helper.assertTrue(captured.size() == 1 && captured.get(0) == flushedDrop, "expected flushed drop captured exactly once, got " + captured.size());
		helper.assertTrue(level.getEntity(flushedDrop.getUUID()) == null, "captured drop must not have entered ServerLevel yet");

		helper.assertTrue(level.addFreshEntity(flushedDrop), "addFreshEntity after pop should succeed");
		helper.assertTrue(level.getEntity(flushedDrop.getUUID()) == flushedDrop, "drop should exist in ServerLevel after pop");
		flushedDrop.discard();
		helper.succeed();
	}

	private static Block quark(String name) {
		return BuiltInRegistries.BLOCK.get(new ResourceLocation("quark", name));
	}
}
