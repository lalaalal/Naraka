package com.yummy.naraka.mixin.client;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.yummy.naraka.client.RenderTypeGroup;
import com.yummy.naraka.client.renderer.FeatureRenderPhaseExtension;
import com.yummy.naraka.client.renderer.feature.NarakaPreparedFrameExtension;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Mixin(FeatureRenderDispatcher.PreparedFrame.class)
public abstract class PreparedFrameMixin implements NarakaPreparedFrameExtension {
    @Shadow
    private @Nullable FeatureFrameContext context;

    @Shadow
    private @Nullable SubmitNodeStorage submitNodeStorage;

    @Shadow
    protected abstract void executePhase(FeatureRenderPhase<?> phase, FeatureFrameContext context, RenderPass renderPass);

    @Shadow
    @Final
    private Map<FeatureRenderPhase<?>, List<FeatureRenderDispatcher.PreparedGroup<?>>> groupsByPhase;

    @Override
    public boolean naraka$hasAnyBloom() {
        SubmitNodeStorage submitNodeStorage = Objects.requireNonNull(this.submitNodeStorage);

        for (SubmitNodeCollection collection : submitNodeStorage.getSubmitsPerOrder().values()) {
            FeatureRenderPhase<?> phase = FeatureRenderPhaseExtension.naraka$cast(collection)
                    .naraka$getPhase(RenderTypeGroup.BLOOM_MASK);
            if (!this.groupsByPhase.getOrDefault(phase, List.of()).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void naraka$executePhase(RenderPass renderPass, RenderTypeGroup renderTypeGroup) {
        FeatureFrameContext context = Objects.requireNonNull(this.context);
        SubmitNodeStorage submitNodeStorage = Objects.requireNonNull(this.submitNodeStorage);

        for (SubmitNodeCollection collection : submitNodeStorage.getSubmitsPerOrder().values()) {
            FeatureRenderPhase<?> phase = FeatureRenderPhaseExtension.naraka$cast(collection)
                    .naraka$getPhase(renderTypeGroup);
            this.executePhase(phase, context, renderPass);
        }
    }
}
