package org.violetmoon.quark.mixin.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.violetmoon.quark.content.tweaks.module.MagmaKeepsConcretePowderModule;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(ConcretePowderBlock.class)
public class ConcretePowderBlockMixin {

	@Inject(method = "touchesLiquid", at = @At("HEAD"), cancellable = true)
	private static void touchesLiquid(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cbi) {
		if(MagmaKeepsConcretePowderModule.preventSolidify(level, pos, level.getBlockState(pos))) {
			cbi.setReturnValue(false);
		}
	}

	@Inject(method = "shouldSolidify", at = @At("HEAD"), cancellable = true)
	private static void shouldSolidify(BlockGetter level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cbi) {
		if(MagmaKeepsConcretePowderModule.preventSolidify(level, pos, state)) {
			cbi.setReturnValue(false);
		}
	}

}
