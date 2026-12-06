package org.violetmoon.zeta.util;

/**
 * Fabric stand-in for NeoForge's net.neoforged.neoforge.common.util.TriState.
 */
public enum TriState {
	TRUE,
	FALSE,
	DEFAULT;

	public boolean isTrue() {
		return this == TRUE;
	}

	public boolean isFalse() {
		return this == FALSE;
	}

	public boolean isDefault() {
		return this == DEFAULT;
	}

	public boolean toBoolean(boolean defaultValue) {
		return switch (this) {
			case TRUE -> true;
			case FALSE -> false;
			case DEFAULT -> defaultValue;
		};
	}

	public static TriState of(boolean value) {
		return value ? TRUE : FALSE;
	}
}
