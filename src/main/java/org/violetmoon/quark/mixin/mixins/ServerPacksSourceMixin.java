package org.violetmoon.quark.mixin.mixins;

import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.level.validation.DirectoryValidator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.violetmoon.quark.base.Quark;

import java.nio.file.Path;
import java.util.LinkedHashSet;

@Mixin(ServerPacksSource.class)
public class ServerPacksSourceMixin {

	@Inject(method = "createPackRepository(Ljava/nio/file/Path;Lnet/minecraft/world/level/validation/DirectoryValidator;)Lnet/minecraft/server/packs/repository/PackRepository;", at = @At("RETURN"))
	private static void quark$addServerDataPacks(Path folders, DirectoryValidator validator, CallbackInfoReturnable<PackRepository> cir) {
		quark$attach(cir.getReturnValue());
	}

	@Inject(method = "createVanillaTrustedRepository", at = @At("RETURN"))
	private static void quark$addTrustedServerDataPacks(CallbackInfoReturnable<PackRepository> cir) {
		quark$attach(cir.getReturnValue());
	}

	@Unique
	private static void quark$attach(PackRepository repo) {
		if (repo != null) {
			var mutableSources = new LinkedHashSet<>(repo.sources);
			mutableSources.add((RepositorySource) Quark::addServerDataPacks);
			repo.sources = mutableSources;
		}
	}
}
