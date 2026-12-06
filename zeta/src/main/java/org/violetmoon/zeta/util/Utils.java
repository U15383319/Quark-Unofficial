package org.violetmoon.zeta.util;

import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;

public class Utils {
    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static Path modsDir() {
        return FabricLoader.getInstance().getGameDir().resolve("mods");
    }

    public static boolean isDevEnv() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    // modloader services
    public boolean isModLoaded(String modid) {
        return FabricLoader.getInstance().isModLoaded(modid);
    }

    public @Nullable String getModDisplayName(String modid) {
        return FabricLoader.getInstance().getModContainer(modid).map(container -> container.getMetadata().getName()).orElse(null);
    }
}
