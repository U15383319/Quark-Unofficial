package org.violetmoon.quark.mixin.mixins.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.quark.content.tools.client.render.GlintRenderTypes;

import java.util.SequencedMap;

@Mixin(RenderBuffers.class)
public class RenderBuffersMixin {

	@Inject(method = "<init>", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/MultiBufferSource;immediateWithBuffers(Ljava/util/SequencedMap;Lcom/mojang/blaze3d/vertex/ByteBufferBuilder;)Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"))
	private void addGlintTypes(int bufferCount, CallbackInfo ci, @Local SequencedMap<RenderType, ByteBufferBuilder> map) {
		if (map instanceof Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder> linkedMap) {
			GlintRenderTypes.addGlintTypes(linkedMap);
		}
	}
}
