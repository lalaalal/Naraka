package com.yummy.naraka.client;

import com.yummy.naraka.client.event.ClientEventInitializer;
import com.yummy.naraka.client.init.*;
import com.yummy.naraka.core.registries.RegistryProxyProvider;
import com.yummy.naraka.util.JobManager;
import net.minecraft.client.Minecraft;

import java.util.ServiceLoader;

public final class NarakaClientServices {
    public static final ClientEventInitializer CLIENT_EVENT_INITIALIZER = load(ClientEventInitializer.class);

    public static final HudRendererRegistry.Registrar HUD_RENDERER_REGISTRY = load(HudRendererRegistry.Registrar.class);
    public static final KeyMappingRegistry.Registrar KEY_MAPPING_REGISTRY = load(KeyMappingRegistry.Registrar.class);
    public static final ModelLayerRegistry.Registrar MODEL_LAYER_REGISTRY = load(ModelLayerRegistry.Registrar.class);
    public static final RenderPipelineRegistry.Registrar RENDER_PIPELINE_REGISTRY = load(RenderPipelineRegistry.Registrar.class);
    public static final ResourceReloadListenerRegistry.Registrar RESOURCE_RELOAD_LISTENER_REGISTRY = load(ResourceReloadListenerRegistry.Registrar.class);
    public static final BuiltinResourcePackRegistry.Registrar BUILTIN_RESOURCE_PACK_REGISTRY = load(BuiltinResourcePackRegistry.Registrar.class);
    public static final RegistryProxyProvider REGISTRY_PROXY_PROVIDER = load(RegistryProxyProvider.class);

    public static final JobManager<Minecraft> CLIENT_JOB_MANAGER = new JobManager<>();

    private NarakaClientServices() {
    }

    public static <T> T load(Class<T> clazz) {
        return ServiceLoader.load(clazz, NarakaClientServices.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load client service for " + clazz.getName()));
    }

    public static void initialize() {

    }
}
