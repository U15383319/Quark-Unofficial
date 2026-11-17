package org.violetmoon.quark.integration;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Fabric: applies the mixins into other mods (quark_integrations.mixins.json) only when that mod is installed; the
 * mixin's package below "mixin" names the mod (mixin.lootr.* needs Lootr).
 */
public class QuarkIntegrationMixinPlugin implements IMixinConfigPlugin {

	private static final String PACKAGE = "org.violetmoon.quark.integration.mixin.";

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		String rest = mixinClassName.substring(PACKAGE.length());
		String modId = rest.substring(0, rest.indexOf('.'));
		return FabricLoader.getInstance().isModLoaded(modId);
	}

	@Override
	public void onLoad(String mixinPackage) { }

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) { }

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) { }
}
