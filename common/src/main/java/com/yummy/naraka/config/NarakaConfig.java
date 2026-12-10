package com.yummy.naraka.config;

import com.mojang.logging.LogUtils;
import com.yummy.naraka.Platform;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class NarakaConfig {
    private static final Logger LOG = LogUtils.getLogger();
    private static @Nullable WatchService watchService;

    private static final Set<Configuration> CONFIGURATIONS = new HashSet<>();

    public static final NarakaCommonConfig COMMON = register(NarakaCommonConfig::new);
    public static final NarakaClientConfig CLIENT = registerForClient(NarakaClientConfig::new);
    public static final OreOutlineColorConfiguration ORE_COLORS = registerForClient(OreOutlineColorConfiguration::new);

    private static <T extends Configuration> T register(Supplier<T> provider) {
        T configuration = provider.get();
        configuration.loadValues();

        CONFIGURATIONS.add(configuration);
        return configuration;
    }

    private static <T extends Configuration> T registerForClient(Supplier<T> provider) {
        T configuration = provider.get();
        if (Platform.getInstance().getSide() == Platform.Side.CLIENT) {
            configuration.loadValues();
            CONFIGURATIONS.add(configuration);
        }
        return configuration;
    }

    public static void initialize() {
        try {
            watchService = FileSystems.getDefault().newWatchService();
            ConfigFile.CONFIG_PATH.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);
            Thread thread = new Thread(NarakaConfig::updateOnConfigChanges);
            thread.setName("Config Watcher");
            thread.start();
        } catch (IOException e) {
            LOG.warn("Cannot watch config directory ({})", ConfigFile.CONFIG_PATH);
        }
    }

    public static void saveAll() {
        for (Configuration configuration : CONFIGURATIONS)
            configuration.saveValues();
    }

    private static void updateOnConfigChanges() {
        if (watchService == null)
            return;
        try {
            WatchKey watchKey;
            while ((watchKey = watchService.take()) != null) {
                for (WatchEvent<?> event : watchKey.pollEvents()) {
                    String changedFileName = event.context().toString();
                    CONFIGURATIONS.stream().filter(configuration -> configuration.getFileName().equals(changedFileName))
                            .findAny()
                            .ifPresent(Configuration::loadValues);
                }
                watchKey.reset();
            }
        } catch (ClosedWatchServiceException | InterruptedException ignored) {

        }
    }

    public static void stopWatching() {
        try {
            if (watchService != null)
                watchService.close();
        } catch (IOException ignored) {

        }
    }
}
