package com.yummy.naraka.client.renderer.entity.state;

import com.yummy.naraka.core.component.NarakaDataComponentTypes;
import com.yummy.naraka.world.entity.AbstractHerobrine;
import com.yummy.naraka.world.entity.ScarfWavingData;
import com.yummy.naraka.world.entity.data.EntityDataHelper;
import com.yummy.naraka.world.entity.data.NarakaEntityDataTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class WavingScarfRenderState {
    private static final List<ModelData> PHASE_2_MODEL_DATA = List.of(
            ModelData.of(WavingScarfTexture.PHASE_2_BACK, WavingScarfPose.PHASE_2_BACK),
            ModelData.of(WavingScarfTexture.PHASE_2_FRONT, WavingScarfPose.PHASE_2_FRONT)
    );
    private static final List<ModelData> PHASE_3_MODEL_DATA = List.of(
            ModelData.of(WavingScarfTexture.PHASE_3, WavingScarfPose.PHASE_3)
    );
    private static final List<ModelData> HUMANOID = List.of(
            ModelData.of(WavingScarfTexture.PHASE_3, WavingScarfPose.HUMANOID)
    );

    public boolean display = false;
    public List<ScarfMesh> scarfMeshList = List.of();

    public void extract(AbstractHerobrine herobrine, ModelType type, float partialTick) {
        this.display = herobrine.shouldRenderScarf();
        this.scarfMeshList = ScarfMesh.fromModelData(type.modelData, herobrine.getScarfWavingData(), partialTick);
    }

    public void extract(LivingEntity livingEntity, float partialTick) {
        ItemStack itemStack = livingEntity.getItemBySlot(EquipmentSlot.CHEST);
        ScarfWavingData wavingData = EntityDataHelper.getRawEntityData(livingEntity, NarakaEntityDataTypes.SCARF_WAVING_DATA.get());

        this.display = itemStack.has(NarakaDataComponentTypes.HEROBRINE_SCARF.get());
        this.scarfMeshList = ScarfMesh.fromModelData(HUMANOID, wavingData, partialTick);
    }

    public record ModelData(WavingScarfTexture textureInfo, WavingScarfPose pose) {
        public static ModelData of(WavingScarfTexture textureInfo, WavingScarfPose pose) {
            return new ModelData(textureInfo, pose);
        }
    }

    public enum ModelType {
        SMALL(PHASE_2_MODEL_DATA),
        BIG(PHASE_3_MODEL_DATA);

        public final List<ModelData> modelData;

        ModelType(List<ModelData> modelData) {
            this.modelData = modelData;
        }
    }
}
