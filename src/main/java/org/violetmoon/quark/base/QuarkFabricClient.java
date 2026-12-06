package org.violetmoon.quark.base;

import org.violetmoon.quark.addons.oddities.client.particle.MagnetParticleRenderType;
import org.violetmoon.quark.catnip.animation.AnimationTickHolder;
import org.violetmoon.quark.content.client.tooltip.EnchantedBookTooltips;
import org.violetmoon.zetaimplfabric.client.FabricZetaClient;
import org.violetmoon.zetaimplfabric.mod.ZetaModFabricClient;

import net.fabricmc.api.ClientModInitializer;

/**
 * Quark's Fabric client entrypoint: fires the client setup events Forge sent on the mod bus.
 */
public class QuarkFabricClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ZetaModFabricClient.ensureInitialized();

		AnimationTickHolder.registerClientEvents();
		MagnetParticleRenderType.registerClient();
		EnchantedBookTooltips.registerClientEvents();
		((FabricZetaClient) QuarkClient.ZETA_CLIENT).finishClientSetup();
	}
}
