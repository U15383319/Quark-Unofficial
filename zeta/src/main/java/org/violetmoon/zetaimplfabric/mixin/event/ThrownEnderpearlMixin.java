package org.violetmoon.zetaimplfabric.mixin.event;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.violetmoon.zetaimplfabric.event.play.FabricZEntityEvents;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin {

	// Forge EntityTeleportEvent.EnderPearl
	@WrapOperation(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;changeDimension(Lnet/minecraft/world/level/portal/DimensionTransition;)Lnet/minecraft/world/entity/Entity;"))
	private Entity zeta$teleport(Entity entity, DimensionTransition transition, Operation<Entity> original) {
		Vec3 pos = transition.pos();
		FabricZEntityEvents.EntityTeleport event = FabricZEntityEvents.fireTeleport(entity, pos.x, pos.y, pos.z);
		if(event.isCanceled())
			return entity;
		DimensionTransition updated = new DimensionTransition(
			transition.newLevel(),
			new Vec3(event.getTargetX(), event.getTargetY(), event.getTargetZ()),
			transition.speed(),
			transition.yRot(),
			transition.xRot(),
			transition.missingRespawnBlock(),
			transition.postDimensionTransition()
		);
		return original.call(entity, updated);
	}
}
