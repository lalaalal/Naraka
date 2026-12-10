package com.yummy.naraka;

import com.yummy.naraka.service.NarakaServices;

import java.nio.file.Path;
import java.util.ServiceLoader;

public abstract class Platform {
    private static final Platform INSTANCE = ServiceLoader.load(Platform.class, NarakaServices.class.getClassLoader())
            .findFirst()
            .orElseThrow(() -> new NullPointerException("Failed to load Platform"));

    private final ModLoader modLoader;

    public static Platform getInstance() {
        return INSTANCE;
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
