package org.violetmoon.quark.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.base.QuarkClient;
import org.violetmoon.quark.base.client.config.QButton;
import org.violetmoon.quark.base.client.config.QuarkConfigHomeScreen;
import org.violetmoon.quark.base.network.message.RequestEmoteMessage;
import org.violetmoon.quark.base.network.message.SortInventoryMessage;
import org.violetmoon.quark.catnip.net.base.PacketDistributor;
import org.violetmoon.quark.content.tweaks.client.emote.EmoteHandler;
import org.violetmoon.zeta.client.config.screen.SectionScreen;
import org.violetmoon.zeta.config.ChangeSet;
import org.violetmoon.zeta.config.SectionDefinition;
import org.violetmoon.zeta.module.ZetaCategory;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Client smoke run (off unless -Dquark.smoke=true), in singleplayer or connected to a server. Once the player is in
 * a world it runs the steps in -Dquark.smoke.commands, separated by "|":
 * <ul>
 * <li>a command ("/..."; in singleplayer run by the integrated server with operator rights, on a server sent as the
 * player, whom QuarkServerSmoke makes an operator)</li>
 * <li>"wait N" ticks; "shot" saves screenshots/quark-smoke-N.png; "camera first|back|front" switches the view; "sneak on|off"</li>
 * <li>"sort": Quark's sort-inventory packet; "emote NAME": Quark's emote request packet;
 * "use X Y Z": right-clicks the block with the main hand, as a player would</li>
 * <li>checks of what this client sees, retried for up to 3 seconds: "expect-inv SLOT ITEM|empty|nonempty",
 * "expect-block X Y Z BLOCK [PROPERTY=VALUE]", "expect-entity ENTITY X Y Z", "expect-emote"</li>
 * <li>with JEI installed (QuarkJeiSmoke): "jei-search TEXT", "jei-uses ITEM", "jei-recipes ITEM", "jei-category ID" open
 * JEI; "close" closes the screen; "expect-jei-category ID", "expect-jei-info ITEM", "expect-jei-visible ITEM",
 * "expect-jei-hidden ITEM", "expect-jei-recipes TYPE N" check what Quark's JEI plugins registered</li>
 * <li>"use-item" (main hand, at nothing), "respawn", "attack-entity ENTITY" (the nearest one), "expect-count SLOT N"</li>
 * <li>with Trinkets installed (QuarkTrinketsSmoke, singleplayer): "trinket-equip GROUP/SLOT ITEM",
 * "expect-trinket GROUP/SLOT ITEM|empty"</li>
 * <li>with EMI installed (QuarkEmiSmoke): "emi-search", "emi-uses", "emi-recipes", "emi-category" and
 * "expect-emi-category ID", "expect-emi-info ITEM", "expect-emi-visible ITEM", "expect-emi-hidden ITEM",
 * "expect-emi-recipe ID", "expect-emi-workstation CATEGORY ITEM"</li>
 * </ul>
 * Results are logged as "QUARK_SMOKE PASS/FAIL ..."; then it quits. Used with runProductionSmoke and
 * runProductionMultiplayer to look at Quark next to Sodium and Iris, and over a real server connection.
 */
public class QuarkClientSmoke implements ClientModInitializer {

	private static final int SETTLE_TICKS = 100;
	private static final int EXPECT_TICKS = 60;

	private final List<String> steps = new ArrayList<>();
	private int step = 0;
	private int wait = 0;
	private int shots = 0;
	private int passed = 0;
	private int failed = 0;
	private int expectTicks = 0;
	private boolean firstStep = true;
	private boolean keepHudVisible = false;

	@Override
	public void onInitializeClient() {
		if(!Boolean.getBoolean("quark.smoke"))
			return;

		for(String s : System.getProperty("quark.smoke.commands", "").split("\\|"))
			if(!s.isBlank())
				steps.add(s.trim());
		if(steps.stream().noneMatch(s -> s.equals("shot") || s.startsWith("expect")))
			steps.add("shot");

		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
	}

	private boolean joined = false;

	private int ticksWithoutWorld = 0;

	private void tick(Minecraft mc) {
		if(!joined && ++ticksWithoutWorld == 20 * 150) {
			result(false, "never got into a world (stuck at " + (mc.screen == null ? "no screen" : mc.screen.getClass().getSimpleName()) + ")");
			System.out.println("QUARK_SMOKE done: " + passed + " passed, " + failed + " failed, " + shots + " screenshot(s)");
			mc.stop();
			return;
		}
		if(joined && mc.screen instanceof DisconnectedScreen) {
			result(false, "disconnected from the server (see the server log)");
			System.out.println("QUARK_SMOKE done: " + passed + " passed, " + failed + " failed, " + shots + " screenshot(s)");
			mc.stop();
			return;
		}
		if(mc.player == null || mc.level == null || mc.getConnection() == null)
			return;
		joined = true;
		// screenshots without HUD, chat or the tutorial toast (unless explicitly shown for UI tests)
		if(!keepHudVisible)
			mc.options.hideGui = true;
		// the window may lose focus during a test run; don't let the game pause then
		mc.options.pauseOnLostFocus = false;
		mc.getTutorial().setStep(TutorialSteps.NONE);

		if(firstStep) {
			// let the world load (and the server make us an operator)
			firstStep = false;
			wait = SETTLE_TICKS;
		}
		if(wait > 0) {
			wait--;
			return;
		}
		if(step >= steps.size()) {
			System.out.println("QUARK_SMOKE done: " + passed + " passed, " + failed + " failed, " + shots + " screenshot(s)");
			mc.stop();
			return;
		}

		String s = steps.get(step);
		String[] a = s.split("\\s+");
		try {
			if(s.startsWith("expect")) {
				BooleanSupplier check = expectation(mc, a);
				if(check.getAsBoolean()) {
					result(true, s);
				} else if(++expectTicks >= EXPECT_TICKS) {
					result(false, s + " (saw: " + describe(mc, a) + ")");
				} else
					return; // try again next tick
				expectTicks = 0;
				step++;
				return;
			}

			step++;
			switch(a[0]) {
				case "shot" -> {
					String name = "quark-smoke-" + (++shots) + ".png";
					Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> System.out.println("QUARK_SMOKE " + msg.getString()));
					wait = 5;
				}
				case "wait" -> wait = Integer.parseInt(a[1]);
				case "sneak" -> mc.options.keyShift.setDown(a[1].equals("on"));
				case "camera" -> mc.options.setCameraType(switch(a[1]) {
					case "back" -> CameraType.THIRD_PERSON_BACK;
					case "front" -> CameraType.THIRD_PERSON_FRONT;
					default -> CameraType.FIRST_PERSON;
				});
				case "sort" -> {
					PacketDistributor.sendToServer(new SortInventoryMessage(true));
					System.out.println("QUARK_SMOKE sent sort");
				}
				case "emote" -> {
					PacketDistributor.sendToServer(new RequestEmoteMessage(a[1]));
					System.out.println("QUARK_SMOKE sent emote " + a[1]);
				}
				case "jei-search", "jei-uses", "jei-recipes", "jei-category" -> {
					QuarkJeiSmoke.act(mc, a);
					wait = 20;
				}
				case "emi-search", "emi-uses", "emi-recipes", "emi-category" -> {
					QuarkEmiSmoke.act(mc, a);
					wait = 20;
				}
				case "trinket-equip" -> {
					QuarkTrinketsSmoke.act(mc, a);
					wait = 10;
				}
				// right-clicks with the main hand item, at nothing
				case "use-item" -> {
					var result = mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
					System.out.println("QUARK_SMOKE used item -> " + result);
					wait = 5;
				}
				case "respawn" -> {
					mc.player.respawn();
					mc.setScreen(null);
					wait = 20;
				}
				// left-clicks the nearest entity of a type within 8 blocks
				case "attack-entity" -> {
					var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(a[1]));
					Entity target = mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(8), e -> e.getType() == type)
						.stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(mc.player))).orElseThrow();
					mc.gameMode.attack(mc.player, target);
					System.out.println("QUARK_SMOKE attacked " + target);
					wait = 10;
				}
				case "close" -> mc.setScreen(null);
				case "open-title" -> {
					mc.setScreen(new TitleScreen());
					wait = 5;
				}
				case "open-config" -> {
					mc.setScreen(new QuarkConfigHomeScreen(null));
					wait = 5;
				}
				case "open-config-tooltip" -> {
					String catName = a.length > 1 ? a[1] : "oddities";
					ZetaCategory cat = Quark.ZETA.modules.getInhabitedCategories().stream()
						.filter(c -> c.name.equals(catName)).findFirst().orElseThrow();
					SectionDefinition sec = Quark.ZETA.configManager.getCategorySection(cat);
					int argIdx = 2;
					if(a.length > 2 && !a[2].matches("\\d+")) {
						String subName = a[2];
						sec = sec.getSubsections().stream()
							.filter(sub -> sub.name.equalsIgnoreCase(subName) || sub.name.replace(" ", "_").equalsIgnoreCase(subName))
							.findFirst().orElseThrow();
						argIdx = 3;
					}
					final SectionDefinition targetSec = sec;
					int rowIndex = a.length > argIdx ? Integer.parseInt(a[argIdx]) : 0;
					mc.setScreen(new SectionScreen(QuarkClient.ZETA_CLIENT, null, new ChangeSet(Quark.ZETA.configInternals), targetSec) {
						@Override
						public void render(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float pt) {
							int rowLeft = this.list.getRowLeft();
							int rowTop = this.list.getY() + 4 - (int) this.list.getScrollAmount() + rowIndex * 30;
							var val = targetSec.getValues().stream().skip(rowIndex).findFirst().orElse(null);
							if(val != null) {
								String label = val.getTranslatedDisplayName(net.minecraft.client.resources.language.I18n::get);
								mx = rowLeft + 10 + this.font.width(label + " ") + 4;
								my = rowTop + 6;
							}
							super.render(g, mx, my, pt);
						}
					});
					wait = 5;
				}
				case "open-chat" -> {
					keepHudVisible = true;
					mc.options.hideGui = false;
					mc.setScreen(new ChatScreen(""));
					wait = 5;
				}
				case "show-hud" -> {
					keepHudVisible = true;
					mc.options.hideGui = false;
				}
				case "use" -> {
					BlockPos pos = new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
					var result = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
					System.out.println("QUARK_SMOKE used " + pos.toShortString() + " -> " + result);
					wait = 5;
				}
				default -> runCommand(mc, s);
			}
		} catch(Exception e) {
			result(false, s + " threw " + e);
			step = Math.max(step, steps.indexOf(s) + 1);
		}
	}

	private void runCommand(Minecraft mc, String s) {
		String cmd = s.startsWith("/") ? s.substring(1) : s;
		MinecraftServer server = mc.getSingleplayerServer();
		if(server != null) {
			var player = server.getPlayerList().getPlayer(mc.player.getUUID());
			server.execute(() -> {
				server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4), cmd);
				System.out.println("QUARK_SMOKE ran '" + cmd + "'");
			});
		} else {
			mc.player.connection.sendCommand(cmd);
			System.out.println("QUARK_SMOKE sent '" + cmd + "'");
		}
		wait = 10;
	}

	private BooleanSupplier expectation(Minecraft mc, String[] a) {
		return switch(a[0]) {
			case "expect-inv" -> () -> {
				ItemStack stack = mc.player.getInventory().getItem(Integer.parseInt(a[1]));
				if(a[2].equals("empty"))
					return stack.isEmpty();
				if(a[2].equals("nonempty"))
					return !stack.isEmpty();
				return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.parse(a[2]));
			};
			case "expect-block" -> () -> {
				BlockState state = mc.level.getBlockState(new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3])));
				if(!BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(ResourceLocation.parse(a[4])))
					return false;
				if(a.length < 6)
					return true;
				String[] kv = a[5].split("=");
				return state.getProperties().stream().anyMatch(p -> p.getName().equals(kv[0]) && state.getValue(p).toString().equals(kv[1]));
			};
			case "expect-server-block" -> () -> {
				MinecraftServer server = mc.getSingleplayerServer();
				if(server == null)
					return false;
				BlockPos pos = new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
				BlockState state = server.overworld().getBlockState(pos);
				if(!BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(ResourceLocation.parse(a[4])))
					return false;
				if(a.length < 6)
					return true;
				String[] kv = a[5].split("=");
				return state.getProperties().stream().anyMatch(p -> p.getName().equals(kv[0]) && state.getValue(p).toString().equals(kv[1]));
			};
			case "expect-chat-emotes" -> () -> mc.screen instanceof ChatScreen && !mc.screen.renderables.isEmpty();
			case "expect-entity" -> () -> !entities(mc, a).isEmpty();
			case "expect-emote" -> () -> EmoteHandler.getPlayerEmote(mc.player) != null;
			case "expect-title-qbutton" -> () -> mc.screen instanceof TitleScreen && mc.screen.children().stream().anyMatch(w -> w instanceof QButton);
			case "expect-count" -> () -> mc.player.getInventory().getItem(Integer.parseInt(a[1])).getCount() == Integer.parseInt(a[2]);
			case "expect-trinket" -> () -> QuarkTrinketsSmoke.check(mc, a) == null;
			case "expect-jei-category", "expect-jei-info", "expect-jei-visible", "expect-jei-hidden", "expect-jei-recipes" -> () -> QuarkJeiSmoke.check(a) == null;
			case "expect-emi-category", "expect-emi-info", "expect-emi-visible", "expect-emi-hidden", "expect-emi-recipe", "expect-emi-workstation", "expect-emi-info-count", "expect-emi-category-count" -> () -> QuarkEmiSmoke.check(a) == null;
			default -> throw new IllegalArgumentException("unknown check " + a[0]);
		};
	}

	private List<Entity> entities(Minecraft mc, String[] a) {
		var type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(a[1]));
		Vec3 at = new Vec3(Double.parseDouble(a[2]), Double.parseDouble(a[3]), Double.parseDouble(a[4]));
		return mc.level.getEntities((Entity) null, new AABB(at, at).inflate(4), e -> e.getType() == type);
	}

	private String describe(Minecraft mc, String[] a) {
		return switch(a[0]) {
			case "expect-inv" -> mc.player.getInventory().getItem(Integer.parseInt(a[1])).toString();
			case "expect-block" -> mc.level.getBlockState(new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]))).toString();
			case "expect-server-block" -> {
				MinecraftServer server = mc.getSingleplayerServer();
				yield server == null ? "no integrated server" : server.overworld().getBlockState(new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]))).toString();
			}
			case "expect-chat-emotes" -> "screen=" + mc.screen + ", renderables=" + (mc.screen == null ? -1 : mc.screen.renderables.size());
			case "expect-entity" -> entities(mc, a).size() + " matching";
			case "expect-emote" -> "no emote";
			case "expect-title-qbutton" -> "screen=" + mc.screen + ", qButton missing";
			case "expect-count" -> mc.player.getInventory().getItem(Integer.parseInt(a[1])).toString();
			case "expect-trinket" -> QuarkTrinketsSmoke.check(mc, a);
			case "expect-jei-category", "expect-jei-info", "expect-jei-visible", "expect-jei-hidden", "expect-jei-recipes" -> QuarkJeiSmoke.check(a);
			case "expect-emi-category", "expect-emi-info", "expect-emi-visible", "expect-emi-hidden", "expect-emi-recipe", "expect-emi-workstation", "expect-emi-info-count", "expect-emi-category-count" -> QuarkEmiSmoke.check(a);
			default -> "?";
		};
	}

	private void result(boolean ok, String what) {
		if(ok)
			passed++;
		else
			failed++;
		System.out.println("QUARK_SMOKE " + (ok ? "PASS " : "FAIL ") + what);
	}
}
