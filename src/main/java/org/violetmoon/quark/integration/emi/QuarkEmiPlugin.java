package org.violetmoon.quark.integration.emi;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.violetmoon.quark.addons.oddities.block.be.MatrixEnchantingTableBlockEntity;
import org.violetmoon.quark.addons.oddities.client.screen.CrateScreen;
import org.violetmoon.quark.addons.oddities.module.BackpackModule;
import org.violetmoon.quark.addons.oddities.module.MatrixEnchantingModule;
import org.violetmoon.quark.addons.oddities.util.Influence;
import org.violetmoon.quark.addons.oddities.util.InfluenceLocations;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.content.building.module.VariantFurnacesModule;
import org.violetmoon.quark.content.tools.item.AncientTomeItem;
import org.violetmoon.quark.content.tools.module.AncientTomesModule;
import org.violetmoon.quark.content.tools.module.PickarangModule;
import org.violetmoon.quark.content.tweaks.module.DiamondRepairModule;
import org.violetmoon.quark.content.tweaks.module.SlabsToBlocksModule;
import org.violetmoon.quark.content.tweaks.recipe.ElytraDuplicationRecipe;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Quark Woven: native EMI support, mirroring the JEI plugin (QuarkJeiPlugin; upstream has no EMI support): the matrix
 * enchanting influences, anvil recipes for ancient tomes, pickarang and diamond repair changes, the slab-to-block and
 * elytra duplication crafting recipes, variant furnaces as workstations, the backpack's crafting grid and the crate
 * screen's extra areas. Item information pages and hiding disabled content are in Zeta's ZetaEmiPlugin.
 */
public class QuarkEmiPlugin implements EmiPlugin {

	public static final ResourceLocation INFLUENCE_ID = Quark.asResource("influence");

	@Override
	public void register(EmiRegistry registry) {
		if(matrix())
			registerInfluences(registry);

		if(Quark.ZETA.modules.isEnabled(AncientTomesModule.class))
			registerAncientTomes(registry);

		if(Quark.ZETA.modules.isEnabled(PickarangModule.class)) {
			registerPickarangRepairs(registry, PickarangModule.pickarang, Items.DIAMOND);
			registerPickarangRepairs(registry, PickarangModule.flamerang, Items.NETHERITE_INGOT);
		}

		if(Quark.ZETA.modules.isEnabled(DiamondRepairModule.class))
			registerDiamondRepairs(registry);

		registerSpecialCrafting(registry);

		if(Quark.ZETA.modules.isEnabled(VariantFurnacesModule.class))
			for(Block furnace : List.of(VariantFurnacesModule.deepslateFurnace, VariantFurnacesModule.blackstoneFurnace)) {
				registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, EmiStack.of(furnace));
				registry.addWorkstation(VanillaEmiRecipeCategories.FUEL, EmiStack.of(furnace));
			}

		if(Quark.ZETA.modules.isEnabled(BackpackModule.class))
			registry.addRecipeHandler(BackpackModule.menuType, new BackpackEmiRecipeHandler());

		registry.addExclusionArea(CrateScreen.class, (screen, out) -> screen.getExtraAreas()
				.forEach(area -> out.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()))));
	}

	private static boolean matrix() {
		return Quark.ZETA.modules.isEnabled(MatrixEnchantingModule.class) && MatrixEnchantingModule.allowInfluencing && !MatrixEnchantingModule.candleInfluencingFailed;
	}

	private static void registerInfluences(EmiRegistry registry) {
		Level level = Minecraft.getInstance().level;
		if(level == null)
			return;

		EmiStack table = EmiStack.of(MatrixEnchantingModule.automaticallyConvert ? Blocks.ENCHANTING_TABLE : MatrixEnchantingModule.matrixEnchanter);
		EmiRecipeCategory category = new EmiRecipeCategory(INFLUENCE_ID, EmiStack.of(MatrixEnchantingModule.matrixEnchanter)) {
			@Override
			public Component getName() {
				return Component.translatable("quark.jei.influence");
			}
		};
		registry.addCategory(category);
		registry.addWorkstation(category, table);

		for(DyeColor color : DyeColor.values()) {
			Block candle = MatrixEnchantingTableBlockEntity.CANDLES.get(color.getId());
			addInfluence(registry, category, level, candle, MatrixEnchantingModule.candleInfluences.get(color));
		}
		for(var entry : MatrixEnchantingModule.customInfluences.entrySet())
			addInfluence(registry, category, level, entry.getKey().getBlock(), entry.getValue().influence());
	}

	private static void addInfluence(EmiRegistry registry, EmiRecipeCategory category, Level level, Block block, InfluenceLocations locations) {
		if(locations == null)
			return;
		Influence influence = locations.toInfluence(level);
		ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
		InfluenceEmiRecipe recipe = new InfluenceEmiRecipe(category, synthetic("influence", key.getNamespace(), key.getPath()), block, influence);
		if(recipe.hasAny())
			registry.addRecipe(recipe);
	}

	private static void registerAncientTomes(EmiRegistry registry) {
		Level level = Minecraft.getInstance().level;
		var validEnchants = AncientTomesModule.getValidEnchants(level != null ? level.registryAccess() : null);
		for(Holder<Enchantment> enchant : validEnchants) {
			ResourceLocation key = enchant.unwrapKey().map(ResourceKey::location).orElse(Quark.asResource("unknown"));
			int max = enchant.value().getMaxLevel();
			registry.addRecipe(new QuarkEmiAnvilRecipe(synthetic("ancient_tome", key.getNamespace(), key.getPath()),
					EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchant, max)),
					AncientTomeItem.getEnchantedItemStack(enchant),
					EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchant, max + 1))));
		}
	}

	// repair ratios as in the JEI plugin
	private static void registerPickarangRepairs(EmiRegistry registry, Item pickarang, Item material) {
		ResourceLocation key = BuiltInRegistries.ITEM.getKey(pickarang);
		ItemStack nearlyBroken = new ItemStack(pickarang);
		nearlyBroken.setDamageValue(nearlyBroken.getMaxDamage() - 1);
		ItemStack veryDamaged = nearlyBroken.copy();
		veryDamaged.setDamageValue(veryDamaged.getMaxDamage() * 3 / 4);
		ItemStack damaged = nearlyBroken.copy();
		damaged.setDamageValue(damaged.getMaxDamage() * 2 / 4);

		registry.addRecipe(new QuarkEmiAnvilRecipe(synthetic("repair", key.getPath(), "material"), nearlyBroken, new ItemStack(material), veryDamaged));
		registry.addRecipe(new QuarkEmiAnvilRecipe(synthetic("repair", key.getPath(), "tool"), veryDamaged, veryDamaged, damaged));
	}

	private static void registerDiamondRepairs(EmiRegistry registry) {
		// the vanilla repairs that DiamondRepairModule replaces or removes
		registry.removeRecipes(recipe -> recipe.getCategory() == VanillaEmiRecipeCategories.ANVIL_REPAIRING && !(recipe instanceof QuarkEmiAnvilRecipe)
				&& isChangedRepair(recipe));

		for(Item item : DiamondRepairModule.repairChanges.keySet()) {
			ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
			ItemStack left = new ItemStack(item);
			ItemStack out = left.copy();
			int max = left.getOrDefault(DataComponents.MAX_DAMAGE, 0);
			if(max <= 0)
				continue;
			left.setDamageValue(max - 1);
			out.setDamageValue(max - max / 4);
			for(Item repair : DiamondRepairModule.repairChanges.get(item)) {
				ResourceLocation repairKey = BuiltInRegistries.ITEM.getKey(repair);
				registry.addRecipe(new QuarkEmiAnvilRecipe(synthetic("diamond_repair", key.getNamespace(), key.getPath(), repairKey.getNamespace(), repairKey.getPath()),
						left, new ItemStack(repair), out));
			}
		}
	}

	// like the JEI plugin's hideAnvilRepairRecipes: the left item's repairs are changed and the right one repairs it
	private static boolean isChangedRepair(EmiRecipe recipe) {
		List<EmiIngredient> inputs = recipe.getInputs();
		if(inputs.size() < 2)
			return false;
		for(EmiStack leftStack : inputs.get(0).getEmiStacks()) {
			ItemStack left = leftStack.getItemStack();
			Item item = left.getItem();
			if(!DiamondRepairModule.repairChanges.containsKey(item) && !DiamondRepairModule.unrepairableItems.contains(item))
				continue;
			for(EmiStack right : inputs.get(1).getEmiStacks())
				if(item.isValidRepairItem(left, right.getItemStack()))
					return true;
		}
		return false;
	}

	private static void registerSpecialCrafting(EmiRegistry registry) {
		// these are special recipes, which EMI doesn't show by itself (the JEI plugin's crafting category extensions)
		if(Quark.ZETA.modules.isEnabled(SlabsToBlocksModule.class))
			for(Map.Entry<Item, Item> entry : SlabsToBlocksModule.recipes.entrySet()) {
				ResourceLocation key = BuiltInRegistries.ITEM.getKey(entry.getKey());
				EmiStack slab = EmiStack.of(entry.getKey());
				registry.addRecipe(new EmiCraftingRecipe(List.of(slab, slab), EmiStack.of(entry.getValue()),
						synthetic("slab_to_block", key.getNamespace(), key.getPath()), true));
			}

		var level = Minecraft.getInstance().level;
		if(level == null)
			return;
		for(RecipeHolder<CraftingRecipe> holder : registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
			if(!(holder.value() instanceof ElytraDuplicationRecipe elytra))
				continue;
			List<EmiIngredient> inputs = new ArrayList<>();
			for(Ingredient ingredient : elytra.getIngredients())
				inputs.add(EmiIngredient.of(ingredient));
			ResourceLocation id = holder.id();
			registry.addRecipe(new EmiCraftingRecipe(inputs, EmiStack.of(elytra.getResultItem(level.registryAccess())),
					synthetic("elytra_duplication", id.getNamespace(), id.getPath()), true) {
				@Override
				public void addWidgets(WidgetHolder widgets) {
					super.addWidgets(widgets);
					widgets.addText(Component.translatable("quark.jei.makes_copy"), 60, 46, 0x555555, false);
				}

				@Override
				public int getDisplayHeight() {
					return super.getDisplayHeight() + 10;
				}
			});
		}
	}

	// EMI ids of recipes that aren't data pack recipes start with "/"
	private static ResourceLocation synthetic(String... path) {
		return Quark.asResource("/" + String.join("/", path));
	}
}
