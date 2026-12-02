package com.yummy.naraka;

import java.nio.file.Path;
import java.util.ServiceLoader;

public abstract class Platform {
    private final ModLoader modLoader;

    public static final Platform PLATFORM = ServiceLoader.load(Platform.class, NarakaMod.class.getClassLoader())
            .findFirst()
            .orElseThrow(() -> new NullPointerException("Failed to load Platform"));

    public static Platform getInstance() {
        return PLATFORM;
    }

    protected Platform(ModLoader modLoader) {
        this.modLoader = modLoader;
    }

    public ModLoader getModLoader() {
        return modLoader;
    }

    public abstract Side getSide();

    public abstract boolean isDevelopmentEnvironment();

    public abstract Path getConfigurationPath();

    public abstract boolean modExists(String id);

    public enum Side {
        CLIENT, SERVER
    }

    public enum ModLoader {
        FABRIC, NEO_FORGE
    }
}
