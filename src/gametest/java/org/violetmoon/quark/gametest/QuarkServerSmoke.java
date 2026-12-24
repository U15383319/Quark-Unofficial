package org.violetmoon.quark.gametest;

import java.util.Map;
import java.util.TreeMap;

import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

/**
 * Server side of the multiplayer smoke run (off unless -Dquark.smoke.server=true): makes joining players operators,
 * so QuarkClientSmoke can set up its scene with commands, and stops the server once the last player has left. With
 * -Dquark.smoke.server.commands it runs those commands ("|"-separated) after startup and stops (runProductionWorldgen).
 */
public class QuarkServerSmoke implements DedicatedServerModInitializer {

	@Override
	public void onInitializeServer() {
		if(!Boolean.getBoolean("quark.smoke.server"))
			return;

		// -Dquark.smoke.server.commands: run once the server has started (output goes to the log), then stop; a "wait N"
		// step lets N ticks pass (e.g. for Lootr, which converts chests in the ticks after their chunk loads)
		String commands = System.getProperty("quark.smoke.server.commands", "");
		if(!commands.isBlank()) {
			java.util.ArrayDeque<String> queue = new java.util.ArrayDeque<>();
			for(String command : commands.split("\\|"))
				if(!command.isBlank())
					queue.add(command.trim());
			int[] waiting = { 0 };
			ServerTickEvents.END_SERVER_TICK.register(server -> {
				if(queue.isEmpty() || waiting[0]-- > 0)
					return;
				while(!queue.isEmpty()) {
					String command = queue.poll();
					if(command.startsWith("wait ")) {
						waiting[0] = Integer.parseInt(command.substring(5).trim());
						return;
					}
					long start = System.currentTimeMillis();
					server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
					System.out.println("QUARK_SMOKE_SERVER ran '" + command + "' (" + (System.currentTimeMillis() - start) + " ms)");
				}
				System.out.println("QUARK_SMOKE_SERVER commands done, stopping");
				server.halt(false);
			});
		}

		// "/quarksmoke chests X Z RADIUS": counts the chest-like blocks around X Z, all heights (runProductionWorldgen)
		// "/quarksmoke corundum X Z RADIUS": counts quark:*corundum* blocks around X Z, all heights (runProductionWorldgen)
		CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> dispatcher.register(
			Commands.literal("quarksmoke")
				.then(Commands.literal("chests")
					.then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer())
						.then(Commands.argument("radius", IntegerArgumentType.integer(1, 256)).executes(ctx -> {
							int x = IntegerArgumentType.getInteger(ctx, "x"), z = IntegerArgumentType.getInteger(ctx, "z");
							int r = IntegerArgumentType.getInteger(ctx, "radius");
							ServerLevel level = ctx.getSource().getLevel();
							Map<String, Integer> counts = new TreeMap<>();
							BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
							for(int bx = x - r; bx <= x + r; bx++)
								for(int bz = z - r; bz <= z + r; bz++)
									for(int by = level.getMinBuildHeight(); by < level.getMaxBuildHeight(); by++) {
										Block block = level.getBlockState(pos.set(bx, by, bz)).getBlock();
										String id = BuiltInRegistries.BLOCK.getKey(block).toString();
										if(id.contains("chest") || id.contains("barrel"))
											counts.merge(id, 1, Integer::sum);
									}
							System.out.println("QUARK_SMOKE_SERVER chests around " + x + " " + z + ": " + counts);
							return counts.size();
						})))))
				.then(Commands.literal("corundum")
					.then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z", IntegerArgumentType.integer())
						.then(Commands.argument("radius", IntegerArgumentType.integer(1, 256)).executes(ctx -> {
							int x = IntegerArgumentType.getInteger(ctx, "x"), z = IntegerArgumentType.getInteger(ctx, "z");
							int r = IntegerArgumentType.getInteger(ctx, "radius");
							ServerLevel level = ctx.getSource().getLevel();
							Map<String, Integer> counts = new TreeMap<>();
							BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
							for(int bx = x - r; bx <= x + r; bx++)
								for(int bz = z - r; bz <= z + r; bz++)
									for(int by = 0; by <= 64; by++) {
										Block block = level.getBlockState(pos.set(bx, by, bz)).getBlock();
										String id = BuiltInRegistries.BLOCK.getKey(block).toString();
										if(id.contains("corundum"))
											counts.merge(id, 1, Integer::sum);
									}
							System.out.println("QUARK_SMOKE_SERVER corundum around " + x + " " + z + " (r=" + r + "): " + counts);
							return counts.size();
						})))))
				.then(Commands.literal("permafrost").executes(ctx -> {
					ServerLevel level = ctx.getSource().getLevel();
					BlockPos[] origins = { BlockPos.ZERO, new BlockPos(3000, 0, 0), new BlockPos(0, 0, 3000), new BlockPos(-3000, 0, -3000) };
					for(BlockPos origin : origins) {
						var found = level.findClosestBiome3d(b -> b.is(Biomes.FROZEN_PEAKS), origin, 6400, 32, 64);
						if(found == null) continue;
						BlockPos center = found.getFirst();
						Map<String, Integer> counts = new TreeMap<>();
						BlockPos firstPermafrost = null;
						int maxSurfaceY = 0;
						BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
						int r = 96;
						for(int bx = center.getX() - r; bx <= center.getX() + r; bx++)
							for(int bz = center.getZ() - r; bz <= center.getZ() + r; bz++) {
								int surf = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, bx, bz);
								if(surf > maxSurfaceY) maxSurfaceY = surf;
								for(int by = 80; by <= 180; by++) {
									Block block = level.getBlockState(pos.set(bx, by, bz)).getBlock();
									String id = BuiltInRegistries.BLOCK.getKey(block).toString();
									if(id.contains("permafrost")) {
										counts.merge(id, 1, Integer::sum);
										if(firstPermafrost == null)
											firstPermafrost = pos.immutable();
									}
								}
							}
						System.out.println("QUARK_SMOKE_SERVER permafrost near frozen_peaks " + center.toShortString() + " (maxY=" + maxSurfaceY + "): " + counts + ", first=" + (firstPermafrost != null ? firstPermafrost.toShortString() : "none"));
						if(firstPermafrost != null) return counts.size();
					}
					return 0;
				}))));

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			server.getPlayerList().op(handler.getPlayer().getGameProfile());
			System.out.println("QUARK_SMOKE_SERVER op " + handler.getPlayer().getGameProfile().getName());
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> server.execute(() -> {
			if(server.getPlayerList().getPlayerCount() <= 1) {
				System.out.println("QUARK_SMOKE_SERVER last player left, stopping");
				server.halt(false);
			}
		}));

		// never outlive a test run, even if the client never connects or never leaves
		int[] ticks = { 0 };
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if(++ticks[0] == 20 * 300) {
				System.out.println("QUARK_SMOKE_SERVER time limit reached, stopping");
				server.halt(false);
			}
		});
	}
}
