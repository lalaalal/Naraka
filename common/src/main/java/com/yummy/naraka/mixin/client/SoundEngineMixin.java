package com.yummy.naraka.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.yummy.naraka.client.sound.CategoryVolumeControl;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;
import java.util.Map;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin implements CategoryVolumeControl {
    @Unique
    private final Map<SoundSource, Float> naraka$customVolumes = new HashMap<>();

    @Shadow
    @Final
    private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @Shadow
    protected abstract float calculateVolume(SoundInstance sound);

    @Override
    public float naraka$getCategoryVolume(SoundSource source) {
        return naraka$customVolumes.computeIfAbsent(source, key -> 1f);
    }

    @Override
    public void naraka$updateCategoryVolume(SoundSource source, float volume) {
        naraka$customVolumes.put(source, volume);
        this.instanceToChannel.forEach((soundInstance, channelHandle) -> {
            float actualVolume = this.calculateVolume(soundInstance);
            channelHandle.execute(channel -> {
                if (actualVolume <= 0.0F) {
                    channel.stop();
                } else {
                    channel.setVolume(actualVolume);
                }
            });
        });
    }

    @ModifyReturnValue(method = "calculateVolume(FLnet/minecraft/sounds/SoundSource;)F", at = @At("RETURN"))
    private float checkMasterGain(float original, @Local(argsOnly = true) SoundSource source) {
        return original * naraka$customVolumes.computeIfAbsent(source, key -> 1f)
                * naraka$customVolumes.computeIfAbsent(SoundSource.MASTER, key -> 1f);
    }
}
