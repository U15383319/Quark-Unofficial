package org.violetmoon.zetaimplfabric.event.play;

import java.util.Optional;

import org.violetmoon.zeta.block.ext.IZetaBlockExtensions;
import org.violetmoon.zeta.util.ItemAbility;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * NeoForge BlockState#getToolModifiedState for the vanilla tools.
 */
public final class FabricZToolHooks {

	private FabricZToolHooks() { }

	public static Optional<BlockState> modify(Optional<BlockState> vanilla, UseOnContext context, ItemAbility ability) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);

		BlockState proposed = state.getBlock() instanceof IZetaBlockExtensions ext
			? ext.getToolModifiedStateZeta(state, context, ability, false)
			: vanilla.orElse(null);

		return Optional.ofNullable(FabricZWorldEvents.fireToolModification(level, pos, state, ability, proposed));
	}
}
