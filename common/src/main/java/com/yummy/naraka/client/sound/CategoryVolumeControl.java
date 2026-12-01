package com.yummy.naraka.client.sound;

import net.minecraft.sounds.SoundSource;

public interface CategoryVolumeControl {
    float naraka$getCategoryVolume(SoundSource source);

    void naraka$updateCategoryVolume(SoundSource source, float volume);
}
