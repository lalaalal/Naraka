package com.yummy.naraka.client.renderer.entity.state;

import com.yummy.naraka.client.NarakaTextures;
import com.yummy.naraka.util.Color;
import com.yummy.naraka.world.entity.AbstractHerobrine;
import com.yummy.naraka.world.entity.Afterimage;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

import java.util.Collection;
import java.util.List;

public abstract class AbstractHerobrineRenderState extends SkillUsingMobRenderState implements AfterimageRenderState.Provider {
    private static final Color AFTERIMAGE_COLOR = Color.of(0);

    public boolean isShadow = false;
    public boolean finalModel = false;
    public boolean renderScarf = false;
    public float eyeAlpha = 1;
    public int scarfAlpha = 0xff;
    public int pickaxeLight = LightCoordsUtil.FULL_BRIGHT;
    public int alpha = 0xff;

    public boolean displayPickaxe = true;
    public ItemStackRenderState pickaxe = new ItemStackRenderState();

    public Identifier eyeTexture = NarakaTextures.HEROBRINE_EYE;
    public WavingScarfRenderState scarfRenderState = new WavingScarfRenderState();

    private Collection<AfterimageRenderState> afterimages = List.of();

    protected AbstractHerobrineRenderState() {

    }

    public void updateScarfRenderState(AbstractHerobrine herobrine, float partialTick) {
        renderScarf = herobrine.shouldRenderScarf();
        scarfRenderState.extract(herobrine, getModelType(), partialTick);
    }

    public Identifier getFixedModelTexture() {
        if (isShadow)
            return NarakaTextures.SHADOW_HEROBRINE_SCARF;
        return NarakaTextures.HEROBRINE_SCARF;
    }

    public WavingScarfRenderState.ModelType getModelType() {
        if (finalModel)
            return WavingScarfRenderState.ModelType.BIG;
        return WavingScarfRenderState.ModelType.SMALL;
    }

    public void setAfterimages(AbstractHerobrine herobrine, float partialTicks) {
        this.afterimages = herobrine.getAfterimages().stream()
                .map(afterimage -> createAfterimageRenderState(herobrine, afterimage, partialTicks))
                .toList()
                .reversed();
    }

    private static AfterimageRenderState createAfterimageRenderState(AbstractHerobrine herobrine, Afterimage afterimage, float partialTicks) {
        AfterimageRenderState renderState = new AfterimageRenderState(afterimage, partialTicks, AFTERIMAGE_COLOR);
        renderState.translation = afterimage.translation(herobrine, partialTicks);
        return renderState;
    }

    @Override
    public Collection<AfterimageRenderState> afterimages() {
        return afterimages;
    }
}
