package org.violetmoon.zeta.integration;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.violetmoon.zeta.Zeta;
import org.violetmoon.zeta.config.ZetaGeneralConfig;
import org.violetmoon.zeta.event.load.ZGatherHints;
import org.violetmoon.zeta.module.IDisableable;
import org.violetmoon.zeta.util.RegistryUtil;
import org.violetmoon.zeta.util.zetalist.ZetaList;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

/**
 * Zeta Woven: what ZetaJeiPlugin does, for EMI (Zeta has no EMI support upstream). EMI lists every registered item,
 * not only the creative tabs' contents, so disabled content is hidden here: disabled Zeta items and blocks, and the
 * potions (and tipped arrows) of disabled potion types. Item information pages come from the same @Hint gathering as
 * JEI's.
 */
public class ZetaEmiPlugin implements EmiPlugin {

	@Override
	public void register(EmiRegistry registry) {
		if (ZetaGeneralConfig.hideDisabledContent)
			hideDisabledContent(registry);

		if (ZetaGeneralConfig.enableJeiItemInfo) {
			ClientPacketListener connection = Minecraft.getInstance().getConnection();
			if (connection != null) {
				List<Item> blacklist = RegistryUtil.massRegistryGet(ZetaGeneralConfig.suppressedInfo, BuiltInRegistries.ITEM);
				for (Zeta z : ZetaList.INSTANCE.getZetas())
					z.loadBus.fire(new EmiGatherHints(registry, z.modid, connection.registryAccess(), blacklist), ZGatherHints.class);
			}
		}
	}

	private static void hideDisabledContent(EmiRegistry registry) {
		Set<Potion> hiddenPotions = new HashSet<>();
		for (Zeta z : ZetaList.INSTANCE.getZetas())
			for (var holder : z.registry.getRegisteredObjects(Registries.POTION))
				if (holder.value() instanceof IDisableable<?> d && !d.isEnabled())
					hiddenPotions.add(holder.value());

		registry.removeEmiStacks(emiStack -> {
			ItemStack stack = emiStack.getItemStack();
			if (stack.isEmpty())
				return false;
			if (!IDisableable.isEnabled(stack.getItem()))
				return true;
			if (stack.getItem() instanceof PotionItem || stack.getItem() instanceof TippedArrowItem) {
				PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
				if (contents != null && contents.potion().isPresent()) {
					return hiddenPotions.contains(contents.potion().get().value());
				}
			}
			return false;
		});
	}
}
