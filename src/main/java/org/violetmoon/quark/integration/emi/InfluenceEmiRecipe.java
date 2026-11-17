package org.violetmoon.quark.integration.emi;

import java.util.ArrayList;
import java.util.List;

import org.violetmoon.quark.addons.oddities.util.Influence;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.content.client.tooltip.EnchantedBookTooltips;
import org.violetmoon.quark.content.experimental.module.EnchantmentsBegoneModule;
import org.violetmoon.quark.content.tools.base.RuneColor;
import org.violetmoon.quark.content.tools.module.ColorRunesModule;
import org.violetmoon.zeta.util.ItemNBTHelper;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Block;

/**
 * EMI version of the JEI InfluenceCategory/InfluenceEntry: a candle (or other block) and the enchantments it boosts
 * and dampens on the matrix enchanting table. The books of the influenced enchantments are outputs, so "recipes" of
 * an enchanted book lead here.
 */
public class InfluenceEmiRecipe extends BasicEmiRecipe {

	public static final ResourceLocation TEXTURE = new ResourceLocation(Quark.MOD_ID, "textures/gui/jei_influence.png");

	private final EmiStack block;
	private final EmiStack boost;
	private final EmiStack dampen;

	public InfluenceEmiRecipe(EmiRecipeCategory category, ResourceLocation id, Block block, Influence influence) {
		super(category, id, 72, 36);
		this.block = EmiStack.of(block);
		this.boost = EmiStack.of(book(influence.boost(), RuneColor.GREEN, ChatFormatting.GREEN, "quark.jei.boost_influence"));
		this.dampen = EmiStack.of(book(influence.dampen(), RuneColor.RED, ChatFormatting.RED, "quark.jei.dampen_influence"));
		inputs.add(this.block);
		for(Enchantment enchantment : influence.boost())
			addBooks(enchantment);
		for(Enchantment enchantment : influence.dampen())
			addBooks(enchantment);
	}

	public boolean hasAny() {
		return !boost.isEmpty() || !dampen.isEmpty();
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
		widgets.addTexture(TEXTURE, 0, 0, 72, 36, 0, 0, 72, 36, 128, 128);
		widgets.addSlot(block, 0, 9).drawBack(false);
		widgets.addSlot(boost, 54, 0).drawBack(false);
		widgets.addSlot(dampen, 54, 18).drawBack(false);
	}

	private void addBooks(Enchantment enchantment) {
		for(int level = 1; level <= enchantment.getMaxLevel(); level++)
			outputs.add(EmiStack.of(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, level))));
	}

	// same as InfluenceEntry#getEnchantedBook
	private static ItemStack book(List<Enchantment> enchantments, RuneColor runeColor, ChatFormatting chatColor, String locKey) {
		ItemStack stack = ItemStack.EMPTY;
		for(Enchantment enchantment : new ArrayList<>(enchantments)) {
			if(EnchantmentsBegoneModule.shouldBegone(enchantment))
				continue;
			if(stack.isEmpty()) {
				stack = ColorRunesModule.withRune(new ItemStack(Items.ENCHANTED_BOOK), runeColor)
						.setHoverName(Component.translatable(locKey).withStyle(chatColor));
				ItemNBTHelper.setBoolean(stack, EnchantedBookTooltips.TABLE_ONLY_DISPLAY, true);
			}
			EnchantedBookItem.addEnchantment(stack, new EnchantmentInstance(enchantment, enchantment.getMaxLevel()));
		}
		return stack;
	}
}
