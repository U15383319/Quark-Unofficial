package org.violetmoon.quark.base;

import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.violetmoon.quark.base.config.QuarkGeneralConfig;
import org.violetmoon.quark.base.proxy.ClientProxy;
import org.violetmoon.quark.base.proxy.CommonProxy;
import org.violetmoon.quark.content.building.module.*;
import org.violetmoon.quark.content.experimental.module.VanillaStoneClustersModule;
import org.violetmoon.quark.content.mobs.module.CrabsModule;
import org.violetmoon.quark.content.tweaks.module.UtilityRecipesModule;
import org.violetmoon.quark.integration.claim.FlanIntegration;
import org.violetmoon.quark.integration.claim.IClaimIntegration;
import org.violetmoon.quark.integration.lootr.ILootrIntegration;
import org.violetmoon.quark.integration.lootr.LootrIntegration;
import org.violetmoon.zeta.Zeta;
import org.violetmoon.zeta.multiloader.Env;
import org.violetmoon.zetaimplfabric.FabricZeta;

import java.nio.file.Path;
import java.text.ParseException;
import java.util.*;
import java.util.function.Consumer;

public class Quark {

	public static final String MOD_ID = "quark";

	public static final Logger LOG = LogManager.getLogger(MOD_ID);

	public static final Zeta ZETA = new FabricZeta(MOD_ID, LogManager.getLogger("quark-zeta"));

	public static Quark instance;
	public static CommonProxy proxy;

	public Quark() {
		instance = this;
		ZETA.start();

		proxy = Env.unsafeRunForDist(() -> ClientProxy::new, () -> CommonProxy::new);
		proxy.start();

		registerBrewingRecipes();
		registerBuiltinResourcePacks();
	}

	public static final IClaimIntegration FLAN_INTEGRATION = ZETA.modIntegration("flan",
			() -> FlanIntegration::new,
			() -> IClaimIntegration.Dummy::new);

	public static final ILootrIntegration LOOTR_INTEGRATION = ZETA.modIntegration("lootr",
			() -> LootrIntegration::new,
			() -> ILootrIntegration.Dummy::new);

	public static ResourceLocation asResource(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public static <T> ResourceKey<T> asResourceKey(ResourceKey<? extends Registry<T>> base, String name) {
		return ResourceKey.create(base, asResource(name));
	}

	public static <T> TagKey<T> asTagKey(ResourceKey<? extends Registry<T>> base, String name) {
		return TagKey.create(base, asResource(name));
	}

	private static void registerBrewingRecipes() {
		FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
			if (CrabsModule.crab_shell != null && CrabsModule.RESILIENCE_NORMAL != null) {
				builder.addMix(Potions.WATER, CrabsModule.crab_shell, Potions.MUNDANE);
				builder.addMix(Potions.AWKWARD, CrabsModule.crab_shell, CrabsModule.RESILIENCE_NORMAL);
				builder.addMix(CrabsModule.RESILIENCE_NORMAL, Items.REDSTONE, CrabsModule.RESILIENCE_LONG);
				builder.addMix(CrabsModule.RESILIENCE_NORMAL, Items.GLOWSTONE_DUST, CrabsModule.RESILIENCE_STRONG);
			}
		});
	}

	private static void registerBuiltinResourcePacks() {
		ModContainer container = FabricLoader.getInstance().getModContainer(MOD_ID).orElse(null);
		if (container == null)
			return;

		if (QuarkGeneralConfig.generateProgrammerArt) {
			ResourceManagerHelper.registerBuiltinResourcePack(
				asResource("quark_programmer_art"),
				container,
				Component.literal("Quark Programmer Art"),
				ResourcePackActivationType.NORMAL
			);
		}
	}

	/**
	 * Registers Quark's conditional tag datapacks (quark_ct_*) and vanilla data override datapacks (quark_vdo_*)
	 * from {@code datapacks/<name>} inside the Quark mod jar. Called from {@code PackRepository} / {@code ServerPacksSource}.
	 */
	public static void addServerDataPacks(Consumer<Pack> packConsumer) {
		ModContainer container = FabricLoader.getInstance().getModContainer(MOD_ID).orElse(null);
		if (container == null)
			return;

		Map<String, Boolean> conditionalTagPacks = new LinkedHashMap<>();
		conditionalTagPacks.put("quark_ct_variant_chests", VariantChestsModule.staticEnabled);
		conditionalTagPacks.put("quark_ct_variant_bookshelves", VariantBookshelvesModule.staticEnabled);
		conditionalTagPacks.put("quark_ct_framed_glass", FramedGlassModule.staticEnabled);
		conditionalTagPacks.put("quark_ct_variant_ladders", VariantLaddersModule.staticEnabled);
		conditionalTagPacks.put("quark_ct_crabs", CrabsModule.staticEnabled);

		for (Map.Entry<String, Boolean> entry : conditionalTagPacks.entrySet()) {
			if (entry.getValue()) {
				addSubDataPack(container, entry.getKey(), packConsumer);
			}
		}

		if (QuarkGeneralConfig.quarkVDO) {
			Map<String, Boolean> vdoPacks = new LinkedHashMap<>();
			vdoPacks.put("quark_vdo_variant_bookshelves", VariantBookshelvesModule.staticEnabled);
			vdoPacks.put("quark_vdo_variant_chests", VariantChestsModule.staticEnabled);
			vdoPacks.put("quark_vdo_variant_ladders", VariantLaddersModule.staticEnabled);
			vdoPacks.put("quark_vdo_nether_wart_sack", CompressedBlocksModule.staticEnabled && CompressedBlocksModule.enableNetherWartSack);
			vdoPacks.put("quark_vdo_better_stone_tools", UtilityRecipesModule.staticEnabled && UtilityRecipesModule.betterStoneToolCrafting);
			vdoPacks.put("quark_vdo_vanilla_stone_clusters", VanillaStoneClustersModule.staticEnabled);

			for (Map.Entry<String, Boolean> entry : vdoPacks.entrySet()) {
				if (entry.getValue()) {
					addSubDataPack(container, entry.getKey(), packConsumer);
				}
			}
		}
	}

	private static void addSubDataPack(ModContainer container, String subPackName, Consumer<Pack> packConsumer) {
		Optional<Path> pathOpt = container.findPath("datapacks/" + subPackName);
		if (pathOpt.isEmpty())
			return;

		PackSelectionConfig packSelectionConfig = new PackSelectionConfig(false, Pack.Position.TOP, false);
		PackLocationInfo packLocationInfo = new PackLocationInfo(
			subPackName,
			Component.literal(subPackName),
			PackSource.BUILT_IN,
			Optional.empty()
		);

		PathPackResources.PathResourcesSupplier pathResourcesSupplier = new PathPackResources.PathResourcesSupplier(pathOpt.get());
		Pack pack = Pack.readMetaAndCreate(packLocationInfo, pathResourcesSupplier, PackType.SERVER_DATA, packSelectionConfig);
		if (pack != null) {
			packConsumer.accept(pack);
		}
	}

	public static void crashOnOldConfig(String moduleName, int parseFailedPosition) throws ParseException {
		final String OLD_VERSION = "1.20.1", THIS_VERSION = "1.21.1";

		String err = "Quark has detected you are likely using a " + OLD_VERSION + " config file." +
				" We recommend you do not do this in " + THIS_VERSION + " as the format has changed." +
				" We recommend you delete your old config and then re-create it with the in-game config menu to prevent issues.";

		Quark.LOG.error("Caught by: " + moduleName);

		throw new ParseException(err, parseFailedPosition);
	}
}
