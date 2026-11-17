package org.violetmoon.quark.integration.lootr;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.violetmoon.quark.base.Quark;

import net.zestyblaze.lootr.block.entities.LootrChestBlockEntity;

/**
 * @author WireSegal
 *         Created at 11:32 AM on 7/3/23.
 */
public class LootrVariantChestBlockEntity extends LootrChestBlockEntity {

	public LootrVariantChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public LootrVariantChestBlockEntity(BlockPos pWorldPosition, BlockState pBlockState) {
		this(Quark.LOOTR_INTEGRATION.chestTE(), pWorldPosition, pBlockState);
	}

	// Fabric: upstream overrides Forge's getRenderBoundingBox here, which doesn't exist in vanilla (chests render fine without)
}
