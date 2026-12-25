package org.violetmoon.zetaimplfabric.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.violetmoon.zeta.config.IZetaConfigInternals;
import org.violetmoon.zeta.config.SectionDefinition;
import org.violetmoon.zeta.config.ValueDefinition;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Same as NeoForge's ForgeBackedConfig; ModConfigSpec is provided by Forge Config API Port, so the resulting TOML file
 * is identical to the NeoForge version's.
 */
public class FabricBackedConfig implements IZetaConfigInternals {
	private final Map<ValueDefinition<?>, ModConfigSpec.ConfigValue<?>> definitionsToValues = new HashMap<>();

	public FabricBackedConfig(SectionDefinition rootSection, ModConfigSpec.Builder builder) {
		walkSection(rootSection, builder, true);
	}

	private void walkSection(SectionDefinition sect, ModConfigSpec.Builder builder, boolean root) {
		if (!root) {
			builder.comment(sect.commentToArray());
			builder.push(sect.name);
		}

		for (ValueDefinition<?> value : sect.getValues())
			addValue(value, builder);

		for (SectionDefinition subsection : sect.getSubsections())
			walkSection(subsection, builder, false);

		if (!root)
			builder.pop();
	}

	private <T> void addValue(ValueDefinition<T> val, ModConfigSpec.Builder builder) {
		builder.comment(val.commentToArray());

		ModConfigSpec.ConfigValue<?> value;
		if (val.defaultValue instanceof List<?> list)
			value = builder.defineList(val.name, list, val::validate);
		else
			value = builder.define(List.of(val.name), () -> val.defaultValue, val::validate, val.defaultValue.getClass());

		definitionsToValues.put(val, value);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> T get(ValueDefinition<T> definition) {
		ModConfigSpec.ConfigValue<T> value = (ModConfigSpec.ConfigValue<T>) definitionsToValues.get(definition);
		return value.get();
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> void set(ValueDefinition<T> definition, T value) {
		ModConfigSpec.ConfigValue<T> cv = (ModConfigSpec.ConfigValue<T>) definitionsToValues.get(definition);
		cv.set(value);
	}

	@Override
	public void flush() {
		// just pick one; they all point to the same FileConfig anyway
		definitionsToValues.values().iterator().next().save();
	}

	/**
	 * Captures a defensive snapshot of every config value currently loaded in the backing spec,
	 * used by {@link ConfigEventDispatcher} to skip duplicate reload notifications when nothing changed.
	 */
	public Map<ValueDefinition<?>, Object> snapshotValues() {
		Map<ValueDefinition<?>, Object> snapshot = new HashMap<>(definitionsToValues.size());
		for (Map.Entry<ValueDefinition<?>, ModConfigSpec.ConfigValue<?>> entry : definitionsToValues.entrySet()) {
			Object val = entry.getValue().get();
			snapshot.put(entry.getKey(), val instanceof List<?> list ? new ArrayList<>(list) : val);
		}
		return snapshot;
	}
}
