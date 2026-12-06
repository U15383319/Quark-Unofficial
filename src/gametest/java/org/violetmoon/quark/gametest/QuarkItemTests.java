package org.violetmoon.quark.gametest;

import static org.violetmoon.quark.gametest.QuarkTestUtil.item;

import org.violetmoon.quark.content.tools.module.TrowelModule;
import org.violetmoon.zeta.item.handler.ItemHandlers;

import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;

/**
 * Item extension hooks (Forge IForgeItem) on Quark items.
 */
public class QuarkItemTests implements FabricGameTest {

	// onEntityItemUpdate: a dropped backpack spills its contents
	// placing a shulker box into a bottled cloud keeps its contents and name (an upstream bug lost them)
	@GameTest(template = EMPTY_STRUCTURE)
	public void cloudKeepsShulkerBoxContents(GameTestHelper helper) {
		BlockPos pos = new BlockPos(2, 2, 2);
		helper.setBlock(pos, QuarkTestUtil.block("cloud"));

		ItemStack box = new ItemStack(Items.SHULKER_BOX);
		net.minecraft.core.NonNullList<ItemStack> contents = net.minecraft.core.NonNullList.withSize(27, ItemStack.EMPTY);
		contents.set(0, new ItemStack(Items.DIAMOND, 7));
		box.set(DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.fromItems(contents));
		box.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Stuff"));

		FakePlayer player = FakePlayer.get(helper.getLevel());
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, box);
		BlockPos abs = helper.absolutePos(pos);
		helper.getLevel().getBlockState(abs).useItemOn(box, helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND,
			new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(abs), net.minecraft.core.Direction.UP, abs, false));

		helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.SHULKER_BOX, pos);
		if(!(helper.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity shulker))
			throw new net.minecraft.gametest.framework.GameTestAssertException("no shulker box block entity");
		helper.assertTrue(shulker.getItem(0).is(Items.DIAMOND) && shulker.getItem(0).getCount() == 7, "contents lost: " + shulker.getItem(0));
		helper.assertTrue(shulker.hasCustomName() && shulker.getCustomName().getString().equals("Stuff"), "name lost: " + shulker.getCustomName());
		helper.succeed();
	}

	@GameTest(template = EMPTY_STRUCTURE)
	public void droppedBackpackSpillsContents(GameTestHelper helper) {
		ItemStack backpack = new ItemStack(item("backpack"));
		ItemStack rest = ItemHandlers.get(backpack).orElseThrow().insertItem(0, new ItemStack(Items.DIAMOND, 3), false);
		helper.assertTrue(rest.isEmpty(), "backpack didn't take the diamonds");

		BlockPos pos = new BlockPos(2, 2, 2);
		Vec3 at = Vec3.atCenterOf(helper.absolutePos(pos));
		helper.getLevel().addFreshEntity(new ItemEntity(helper.getLevel(), at.x, at.y, at.z, backpack));

		helper.succeedWhen(() -> helper.assertItemEntityCountIs(Items.DIAMOND, pos, 3, 3));
	}

	// getEnchantmentValue: backpacks can't be enchanted at a table (the leather armor they are made of can)
	@GameTest(template = EMPTY_STRUCTURE)
	public void backpackHasNoEnchantmentValue(GameTestHelper helper) {
		RandomSource random = RandomSource.create(0);
		helper.assertTrue(EnchantmentHelper.getEnchantmentCost(random, 2, 15, new ItemStack(item("backpack"))) == 0, "backpack can be enchanted at a table");
		helper.assertTrue(EnchantmentHelper.getEnchantmentCost(random, 2, 15, new ItemStack(Items.LEATHER_CHESTPLATE)) > 0, "leather chestplate can't be enchanted at a table");
		helper.succeed();
	}

	// isBookEnchantable: the anvil won't apply books to a backpack
	@GameTest(template = EMPTY_STRUCTURE)
	public void anvilRefusesBooksOnBackpack(GameTestHelper helper) {
		Holder<Enchantment> protection = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION);
		ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(protection, 1));
		helper.assertTrue(anvilResult(helper, new ItemStack(item("backpack")), book.copy()).isEmpty(), "anvil applies a book to a backpack");
		helper.assertFalse(anvilResult(helper, new ItemStack(Items.LEATHER_CHESTPLATE), book.copy()).isEmpty(), "anvil doesn't apply a book to a leather chestplate");
		helper.succeed();
	}

	// Trowel durability config (1.21.1): maxDamage == 0 makes placing blocks with the trowel cost no durability
	@GameTest(template = EMPTY_STRUCTURE)
	public void trowelDurabilityFollowsConfig(GameTestHelper helper) {
		BlockPos base = new BlockPos(2, 1, 2);
		helper.setBlock(base, net.minecraft.world.level.block.Blocks.STONE);

		FakePlayer player = FakePlayer.get(helper.getLevel());
		player.getInventory().clearContent();
		ItemStack trowel = new ItemStack(item("trowel"));
		player.getInventory().setItem(0, trowel);
		player.getInventory().setItem(1, new ItemStack(Items.DIRT, 4));
		player.getInventory().selected = 0;

		BlockPos abs = helper.absolutePos(base);
		trowel.useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND,
			new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(abs), net.minecraft.core.Direction.UP, abs, false)));

		helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.DIRT, base.above());
		if(TrowelModule.maxDamage == 0)
			helper.assertTrue(trowel.getDamageValue() == 0, "trowel took damage despite maxDamage=0: " + trowel.getDamageValue());
		else
			helper.assertTrue(trowel.getDamageValue() == 1, "trowel damage " + trowel.getDamageValue() + ", expected 1");
		helper.succeed();
	}

	private static ItemStack anvilResult(GameTestHelper helper, ItemStack left, ItemStack right) {
		FakePlayer player = FakePlayer.get(helper.getLevel());
		AnvilMenu menu = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));
		menu.getSlot(0).set(left);
		menu.getSlot(1).set(right);
		return menu.getSlot(2).getItem();
	}
}
