package org.violetmoon.zeta.config;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import org.violetmoon.zeta.Zeta;
import org.violetmoon.zeta.event.bus.LoadEvent;
import org.violetmoon.zeta.event.load.ZRegister;
import org.violetmoon.zeta.module.ZetaModule;
import org.violetmoon.zeta.recipe.FlagIngredient;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ConfigFlagManager {

	public final Zeta zeta;

	private final Set<String> allFlags = new HashSet<>();
	private final Map<String, Boolean> flags = new HashMap<>();

	public final FlagIngredient.Serializer flagIngredientSerializer;

	public static final LootItemConditionType FLAG_CONDITION_TYPE = new LootItemConditionType(FlagLootCondition.CODEC);

	public ConfigFlagManager(Zeta zeta) {
		this.zeta = zeta;
		this.flagIngredientSerializer = new FlagIngredient.Serializer(this, ResourceLocation.fromNamespaceAndPath(zeta.modid, "flag"));

		zeta.loadBus.subscribe(this);
	}

	@LoadEvent
	public void onRegister(ZRegister event) {
		FlagCondition.registerModFlagConditions(zeta.modid);
		ResourceLocation lootCondId = ResourceLocation.fromNamespaceAndPath(zeta.modid, "flag");
		if (!BuiltInRegistries.LOOT_CONDITION_TYPE.containsKey(lootCondId)) {
			Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, lootCondId, FLAG_CONDITION_TYPE);
		}
		CustomIngredientSerializer.register(flagIngredientSerializer);
		SyncedFlagHandler.setupFlagManager(this);
	}

	public void clear() {
		flags.clear();
	}

	public void putFlag(ZetaModule module, String flag, boolean value) {
		flags.put(flag, value && module.isEnabled());
		if(!allFlags.contains(flag)) {
			allFlags.add(flag);
		}
	}

	public void putModuleFlag(ZetaModule module) {
		putFlag(module, module.lowerCaseName(), true);
	}

	public boolean isValidFlag(String flag) {
		return flags.containsKey(flag);
	}

	public boolean getFlag(String flag) {
		Boolean obj = flags.get(flag);
		return obj != null && obj;
	}

	public Set<String> getAllFlags() {
		return allFlags;
	}
}
