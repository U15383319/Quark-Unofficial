package org.violetmoon.zetaimplfabric.mixin.event;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.violetmoon.zeta.util.ItemAbilities;
import org.violetmoon.zetaimplfabric.event.play.FabricZToolHooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Forge: AxeItem#useOn asks BlockState#getToolModifiedState for each axe action, which fires
 * BlockToolModificationEvent and lets the block (IZetaBlockExtensions here) pick the result.
 */
@Mixin(AxeItem.class)
public abstract class AxeItemMixin {

	@Unique
	private static final ThreadLocal<UseOnContext> ZETA$USE_ON_CONTEXT = new ThreadLocal<>();

	@WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/AxeItem;evaluateNewBlockState(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"))
	private Optional<BlockState> zeta$captureUseOnContext(AxeItem instance, Level level, BlockPos pos, @Nullable Player player, BlockState state, Operation<Optional<BlockState>> original, UseOnContext context) {
		UseOnContext prev = ZETA$USE_ON_CONTEXT.get();
		ZETA$USE_ON_CONTEXT.set(context);
		try {
			return original.call(instance, level, pos, player, state);
		} finally {
			if (prev == null)
				ZETA$USE_ON_CONTEXT.remove();
			else
				ZETA$USE_ON_CONTEXT.set(prev);
		}
	}

	@ModifyVariable(method = "evaluateNewBlockState", at = @At("STORE"), ordinal = 0)
	private Optional<BlockState> zeta$strip(Optional<BlockState> vanilla) {
		UseOnContext context = ZETA$USE_ON_CONTEXT.get();
		return context == null ? vanilla : FabricZToolHooks.modify(vanilla, context, ItemAbilities.AXE_STRIP);
	}

	@ModifyVariable(method = "evaluateNewBlockState", at = @At("STORE"), ordinal = 1)
	private Optional<BlockState> zeta$scrape(Optional<BlockState> vanilla) {
		UseOnContext context = ZETA$USE_ON_CONTEXT.get();
		return context == null ? vanilla : FabricZToolHooks.modify(vanilla, context, ItemAbilities.AXE_SCRAPE);
	}

	@ModifyVariable(method = "evaluateNewBlockState", at = @At("STORE"), ordinal = 2)
	private Optional<BlockState> zeta$waxOff(Optional<BlockState> vanilla) {
		UseOnContext context = ZETA$USE_ON_CONTEXT.get();
		return context == null ? vanilla : FabricZToolHooks.modify(vanilla, context, ItemAbilities.AXE_WAX_OFF);
	}
}
