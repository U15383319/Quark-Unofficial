package org.violetmoon.quark.integration.mixin.lootr;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.zestyblaze.lootr.config.ConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.violetmoon.quark.base.Quark;

import java.util.HashMap;

/**
 * Lootr turns the chests of generated structures into Lootr chests through ConfigManager#replacement; this adds Quark's
 * variant chests (which VariantChestsModule puts in structures) to its map, each with its Lootr version.
 * Fabric: Lootr for Fabric has no config-defined replacements, so upstream's addSafeReplacement hook isn't needed.
 */
@Mixin(value = ConfigManager.class, remap = false)
public class ConfigManagerMixin {

    @ModifyExpressionValue(method = "replacement", at = @At(value = "NEW", target = "java/util/HashMap", remap = false), remap = false)
    private static HashMap addQuarkChests(HashMap original) {
        Quark.LOOTR_INTEGRATION.populate(original);
        return original;
    }
}
