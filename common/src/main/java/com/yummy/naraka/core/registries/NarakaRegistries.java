package com.yummy.naraka.core.registries;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.core.posteffects.DynamicPostEffectType;
import com.yummy.naraka.util.interpolation.EasingFunction;
import com.yummy.naraka.world.entity.data.EntityDataType;
import com.yummy.naraka.world.item.equipmentset.EquipmentSetEffect;
import com.yummy.naraka.world.item.reinforcement.ReinforcementEffect;
import com.yummy.naraka.world.overlay.ProgressOverlayExtensionType;
import com.yummy.naraka.world.structure.generation.StructureGenerationPointProvider;
import com.yummy.naraka.world.structure.piece.StructurePieceFactory;
import com.yummy.naraka.world.structure.protection.ProtectionPredicate;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class NarakaRegistries {
    public static final RegistryReader<StructurePieceFactory> STRUCTURE_PIECE_FACTORY = RegistryFactory.create(Keys.STRUCTURE_PIECE_FACTORY);
    public static final RegistryReader<StructureGenerationPointProvider> STRUCTURE_GENERATION_POINT_PROVIDER = RegistryFactory.create(Keys.STRUCTURE_GENERATION_POINT_PROVIDER);
    public static final RegistryReader<ProtectionPredicate> PROTECTION_PREDICATE = RegistryFactory.create(Keys.PROTECTION_PREDICATE);
    public static final RegistryReader<EntityDataType<?, ?>> ENTITY_DATA_TYPE = RegistryFactory.create(Keys.ENTITY_DATA_TYPE);
    public static final RegistryReader<ReinforcementEffect> REINFORCEMENT_EFFECT = RegistryFactory.create(Keys.REINFORCEMENT_EFFECT);
    public static final RegistryReader<EquipmentSetEffect.Type<?>> EQUIPMENT_SET_EFFECT_TYPE = RegistryFactory.create(Keys.EQUIPMENT_SET_EFFECT_TYPE);
    public static final RegistryReader<ProgressOverlayExtensionType<?>> PROGRESS_OVERLAY_EXTENSION_TYPE = RegistryFactory.create(Keys.PROGRESS_OVERLAY_EXTENSION_TYPE);
    public static final RegistryReader<DynamicPostEffectType<?>> DYNAMIC_POST_EFFECT_TYPE = RegistryFactory.create(Keys.DYNAMIC_POST_EFFECT_TYPE);
    public static final RegistryReader<EasingFunction> EASING_FUNCTION = RegistryFactory.create(Keys.EASING_FUNCTION);

    public static void initialize() {

    }

    public static class Keys {
        public static final ResourceKey<Registry<StructurePieceFactory>> STRUCTURE_PIECE_FACTORY = create("structure_piece_factory");
        public static final ResourceKey<Registry<StructureGenerationPointProvider>> STRUCTURE_GENERATION_POINT_PROVIDER = create("structure_generation_point_provider");
        public static final ResourceKey<Registry<ProtectionPredicate>> PROTECTION_PREDICATE = create("protection_predicate");
        public static final ResourceKey<Registry<EntityDataType<?, ?>>> ENTITY_DATA_TYPE = create("entity_data_type");
        public static final ResourceKey<Registry<ReinforcementEffect>> REINFORCEMENT_EFFECT = create("reinforcement_effect");
        public static final ResourceKey<Registry<EquipmentSetEffect.Type<?>>> EQUIPMENT_SET_EFFECT_TYPE = create("equipment_set_effect_type");
        public static final ResourceKey<Registry<ProgressOverlayExtensionType<?>>> PROGRESS_OVERLAY_EXTENSION_TYPE = create("progress_overlay_extension_type");
        public static final ResourceKey<Registry<DynamicPostEffectType<?>>> DYNAMIC_POST_EFFECT_TYPE = create("dynamic_post_effect_type");
        public static final ResourceKey<Registry<EasingFunction>> EASING_FUNCTION = create("easing_function");

        private static <T> ResourceKey<Registry<T>> create(String name) {
            return ResourceKey.createRegistryKey(NarakaMod.location(name));
        }
    }
}
