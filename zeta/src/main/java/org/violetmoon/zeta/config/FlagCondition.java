package org.violetmoon.zeta.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.violetmoon.zeta.mod.ZetaMod;

import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author WireSegal
 *         Created at 1:23 PM on 8/24/19.
 */
public record FlagCondition(String flag, Optional<Boolean> extraCondition, ResourceConditionType<FlagCondition> conditionType) implements ResourceCondition {

	private static final Set<ResourceLocation> REGISTERED_TYPES = ConcurrentHashMap.newKeySet();

	public static final MapCodec<FlagCondition> CODEC = createCodec(null);

	public static final ResourceConditionType<FlagCondition> ZETA_FLAG_TYPE = createAndRegister(
			ResourceLocation.fromNamespaceAndPath(ZetaMod.ZETA_ID, "flag"), false);

	public FlagCondition(String flag, Optional<Boolean> extraCondition) {
		this(flag, extraCondition, ZETA_FLAG_TYPE);
	}

	private static MapCodec<FlagCondition> createCodec(@Nullable ResourceConditionType<FlagCondition> type) {
		return RecordCodecBuilder.mapCodec(inst -> inst.group(
				Codec.STRING.fieldOf("flag").forGetter(FlagCondition::flag),
				Codec.BOOL.optionalFieldOf("extraCondition").forGetter(FlagCondition::extraCondition)
		).apply(inst, (f, extra) -> new FlagCondition(f, extra, type != null ? type : ZETA_FLAG_TYPE)));
	}

	public static ResourceConditionType<FlagCondition> createAndRegister(ResourceLocation id, boolean checkAdvancements) {
		final ResourceConditionType<FlagCondition>[] holder = new ResourceConditionType[1];
		MapCodec<FlagCondition> codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
				Codec.STRING.fieldOf("flag").forGetter(FlagCondition::flag),
				Codec.BOOL.optionalFieldOf("extraCondition").forGetter(FlagCondition::extraCondition)
		).apply(inst, (f, extra) -> new FlagCondition(
				f,
				checkAdvancements ? Optional.of(extra.orElse(true) && ZetaGeneralConfig.enableModdedAdvancements) : extra,
				holder[0]
		)));
		ResourceConditionType<FlagCondition> type = ResourceConditionType.create(id, codec);
		holder[0] = type;
		if (REGISTERED_TYPES.add(id)) {
			ResourceConditions.register(type);
		}
		return type;
	}

	public static void registerModFlagConditions(String modid) {
		// Ensure zeta:flag is initialized
		ZETA_FLAG_TYPE.id();
		createAndRegister(ResourceLocation.fromNamespaceAndPath(modid, "flag"), false);
		createAndRegister(ResourceLocation.fromNamespaceAndPath(modid, "advancement_flag"), true);
	}

	@Override
	public ResourceConditionType<?> getType() {
		return conditionType;
	}

	@Override
	public boolean test(@Nullable HolderLookup.Provider registryLookup) {
		if (flag.contains("%"))
			throw new RuntimeException("Illegal flag: " + flag);

		Set<ConfigManager> managers = ConfigManager.EVIL_CONFIG_STORAGE_THAT_I_NEED;
		for (Iterator<ConfigManager> iterator = managers.iterator(); iterator.hasNext(); ) {
			ConfigManager configManager = iterator.next();
			ConfigFlagManager cfm = configManager.getConfigFlagManager();

			if (!cfm.isValidFlag(flag)) {
				if (iterator.hasNext())
					continue;

				cfm.zeta.log.warn("Non-existent flag {} being used", flag);
				// return true for unknown flags
				return true;
			}

			boolean cond = extraCondition.orElse(true);
			return cond && cfm.getFlag(flag);
		}
		return true;
	}
}
