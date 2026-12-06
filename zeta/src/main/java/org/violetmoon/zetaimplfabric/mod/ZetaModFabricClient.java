package org.violetmoon.zetaimplfabric.mod;

import org.violetmoon.zeta.client.ZetaClient;
import org.violetmoon.zeta.event.bus.PlayEvent;
import org.violetmoon.zeta.event.play.ZItemTooltip;
import org.violetmoon.zeta.item.IZetaItem;
import org.violetmoon.zeta.block.IZetaBlock;
import org.violetmoon.zeta.mod.ZetaMod;
import org.violetmoon.zeta.module.ZetaModule;
import org.violetmoon.zetaimplfabric.FabricZeta;
import org.violetmoon.zetaimplfabric.client.FabricZetaClient;
import org.violetmoon.zetaimplfabric.client.ZetaSpawnDataClient;
import org.violetmoon.zetaimplfabric.client.event.FabricZClientEvents;

import org.spongepowered.asm.mixin.MixinEnvironment;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/**
 * Zeta's client entrypoint (NeoForge: ZetaModClientProxy + ZetaModClientForge).
 */
public class ZetaModFabricClient implements ClientModInitializer {

	public static ZetaClient ZETA_CLIENT;
	private static boolean initialized = false;

	@Override
	public void onInitializeClient() {
		ensureInitialized();

		// Dev check (gradle runMixinAudit): apply every mixin now, so all failures are logged in one launch, then quit
		if (Boolean.getBoolean("zeta.debug.mixinAudit")) {
			MixinEnvironment.getCurrentEnvironment().audit();
			ZetaMod.ZETA.log.info("Mixin audit finished");
			System.exit(0);
		}
	}

	public static synchronized void ensureInitialized() {
		if (initialized)
			return;
		initialized = true;

		ZetaModFabric.ensureInitialized();
		ZETA_CLIENT = new FabricZetaClient(ZetaMod.ZETA);
		FabricZeta.clientRegistryAccessSupplier = () -> {
			Minecraft mc = Minecraft.getInstance();
			ClientPacketListener conn = mc.getConnection();
			if (conn != null)
				return conn.registryAccess();
			return mc.level != null ? mc.level.registryAccess() : null;
		};

		FabricZClientEvents.init();
		ZetaSpawnDataClient.init();

		ZetaMod.ZETA.playBus.subscribe(ZetaModFabricClient.class);
	}

	@PlayEvent
	public static void onTooltip(ZItemTooltip event) {
		Item item = event.getItemStack().getItem();

		ZetaModule module = null;
		if (item instanceof IZetaItem zi)
			module = zi.getModule();
		if (item instanceof BlockItem bi && bi.getBlock() instanceof IZetaBlock zb)
			zb.getModule(); // (sic) upstream NeoForge code ignores this result too

		if (module != null && !module.isEnabled() && module.category().isAddon())
			event.getToolTip().add(module.category().getDisabledTooltip());
	}
}
