package org.violetmoon.quark.integration.jade;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.violetmoon.quark.addons.oddities.block.be.MatrixEnchantingTableBlockEntity;
import org.violetmoon.quark.base.Quark;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

public enum MatrixEnchantingComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!config.get(JadeIds.MC_TOTAL_ENCHANTMENT_POWER)) {
            return;
        }
        int power = MatrixEnchantingTableBlockEntity.calculateBookshelfPower(accessor.getLevel(), accessor.getPosition());
        if (power > 0) {
            Component line = Component.translatable("jade.ench_power", IThemeHelper.get().info(power));
            if (!tooltip.replace(JadeIds.MC_TOTAL_ENCHANTMENT_POWER, line)) {
                tooltip.add(line, JadeIds.MC_TOTAL_ENCHANTMENT_POWER);
            }
        } else {
            tooltip.remove(JadeIds.MC_TOTAL_ENCHANTMENT_POWER);
        }
    }

    @Override
    public int getDefaultPriority() {
        // Run right after Jade's vanilla TotalEnchantmentPowerProvider (-400) so we replace its vanilla count.
        return -399;
    }

    @Override
    public ResourceLocation getUid() {
        return Quark.asResource("matrix_enchanting_power");
    }
}
