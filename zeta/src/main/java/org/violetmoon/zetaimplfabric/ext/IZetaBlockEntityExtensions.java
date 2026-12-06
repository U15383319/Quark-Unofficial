package org.violetmoon.zetaimplfabric.ext;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * NeoForge IBlockEntityExtension#getPersistentData, injected onto BlockEntity and saved as "ForgeData".
 */
public interface IZetaBlockEntityExtensions {

	default CompoundTag serializeNBT(HolderLookup.Provider provider) {
		return ((net.minecraft.world.level.block.entity.BlockEntity) this).saveWithFullMetadata(provider);
	}

	default CompoundTag getPersistentData() {
		throw new AssertionError("implemented by BlockEntityExtMixin");
	}
}
