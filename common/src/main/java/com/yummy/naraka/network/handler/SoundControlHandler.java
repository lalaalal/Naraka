package com.yummy.naraka.network.handler;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.client.service.NarakaClientServices;
import com.yummy.naraka.client.sound.CategoryVolumeControl;
import com.yummy.naraka.network.NetworkManager;
import com.yummy.naraka.network.packet.SoundControlPacket;
import com.yummy.naraka.util.JobManager;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class SoundControlHandler {
    public static void handle(SoundControlPacket packet, NetworkManager.Context context) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            CategoryVolumeControl categoryVolumeControl = (CategoryVolumeControl) minecraft.getSoundManager();
            float startVolume = categoryVolumeControl.naraka$getCategoryVolume(packet.source());
            NarakaClientServices.CLIENT_JOB_MANAGER.register(NarakaMod.location("volume." + packet.source().getName()), new SoundControlJob(packet, startVolume));
        });
    }

    private static class SoundControlJob implements JobManager.Job<Minecraft> {
        private int tickCount = 0;
        private final float startVolume;
        private final SoundControlPacket packet;

        private SoundControlJob(SoundControlPacket packet, float startVolume) {
            this.packet = packet;
            this.startVolume = startVolume;
        }

        @Override
        public void tick(Minecraft instance) {
            CategoryVolumeControl categoryVolumeControl = (CategoryVolumeControl) instance.getSoundManager();
            float delta = Mth.clamp(tickCount / (float) packet.duration(), 0, 1);
            float currentVolume = packet.interpolate(delta, startVolume);
            categoryVolumeControl.naraka$updateCategoryVolume(packet.source(), currentVolume);
            tickCount += 1;
        }

        @Override
        public boolean finished() {
            return tickCount > packet.duration();
        }
    }
}
