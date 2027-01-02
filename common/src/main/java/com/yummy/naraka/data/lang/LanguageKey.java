package com.yummy.naraka.data.lang;

import com.yummy.naraka.NarakaMod;
import com.yummy.naraka.world.item.reinforcement.ReinforcementEffect;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;

import java.util.Optional;

public final class LanguageKey {
    public static final String ITEM_GROUP_NARAKA = itemGroup("naraka");
    public static final String ITEM_GROUP_TEST = itemGroup("naraka.test");
    public static final String ITEM_GROUP_SOUL_MATERIALS = itemGroup("naraka.soul_materials");

    public static final String KEY_CATEGORIES_NARAKA = keyMappingCategory(NarakaMod.identifier("naraka"));
    public static final String KEY_TOGGLE_ORE_SEE_THROUGH = keyMapping("naraka.toggle_ore_see_through");

    public static final String JADE_STIGMA_KEY = "jade.naraka.stigma";
    public static final String JADE_LOCKED_HEALTH_KEY = "jade.naraka.locked_health";
    public static final String JADE_DEATH_COUNT_KEY = "jade.naraka.death_count";
    public static final String JADE_SOUL_STABILIZER_KEY = "jade.naraka.soul_stabilizer";
    public static final String JADE_NECTARIUM_CORE_ACTIVATED_KEY = "jade.naraka.nectarium_core.activated";
    public static final String JADE_NECTARIUM_CORE_INACTIVATED_KEY = "jade.naraka.nectarium_core.deactivated";
    public static final String JADE_NECTARIUM_CORE_HONEY_KEY = "jade.naraka.nectarium_core.honey";

    public static final String REINFORCEMENT_KEY = "item.reinforcement";
    public static final String BLESSED_KEY = "item.blessed";
    public static final String HEROBRINE_SCARF_KEY = "item.herobrine_scarf";

    public static final CommandComponent STIGMA = CommandComponent.command("stigma");
    public static final CommandComponent STIGMA_GET = STIGMA.sub("get");
    public static final CommandComponent STIGMA_SET = STIGMA.sub("set");
    public static final CommandComponent STIGMA_CONSUME = STIGMA.sub("consume");
    public static final CommandComponent STIGMA_INCREASE = STIGMA.sub("increase");
    public static final CommandComponent STIGMA_REMOVE = STIGMA.sub("remove");
    public static final CommandComponent STIGMA_DISABLE = STIGMA.sub("disable");
    public static final CommandComponent STIGMA_ENABLE = STIGMA.sub("enable");

    public static final CommandComponent LOCK_HEALTH = CommandComponent.command("lockhealth");
    public static final CommandComponent LOCK_HEALTH_LOCK = LOCK_HEALTH.sub("lock");
    public static final CommandComponent LOCK_HEALTH_REMOVE = LOCK_HEALTH.sub("remove");

    public static final CommandComponent DYNAMIC_POST_EFFECT_COMMAND = CommandComponent.command("dynamic_posteffect");
    public static final CommandComponent DYNAMIC_POST_EFFECT_ADD = DYNAMIC_POST_EFFECT_COMMAND.sub("add");
    public static final CommandComponent DYNAMIC_POST_EFFECT_CLEAR = DYNAMIC_POST_EFFECT_COMMAND.sub("clear");
    public static final CommandComponent DYNAMIC_POST_EFFECT_REMOVE = DYNAMIC_POST_EFFECT_COMMAND.sub("remove");
    public static final CommandComponent DYNAMIC_POST_EFFECT_LIST = DYNAMIC_POST_EFFECT_COMMAND.sub("list");

    public static final String DYNAMIC_POST_EFFECT_ERROR_UNKNOWN_TYPE = "argument.dynamic_posteffect.type.unknown";
    public static final String DYNAMIC_POST_EFFECT_ERROR_MALFORMED_CONFIG = "argument.dynamic_posteffect.config.malformed";
    public static final String DYNAMIC_POST_EFFECT_ERROR_REPEATED_KEYS = "argument.dynamic_posteffect.config.reapeted";


    public static final String DISABLE_SKILL_USE_KEY = "skill_controller.disable_skill_use";

    public static final String CHALLENGERS_BLESSING = Util.makeDescriptionId("effect", NarakaMod.identifier("challengers_blessing"));

    public static final String CONFIG_TITLE = "config.naraka.title";
    public static final String CONFIG_CATEGORY_CLIENT = "config.naraka.category.client";
    public static final String CONFIG_CATEGORY_COMMON = "config.naraka.category.common";
    public static final String CONFIG_POSTEFFECT = "config.naraka.posteffect";
    public static final String CONFIG_ORE_COLOR = "config.naraka.ore_color";
    public static final String CONFIG_ORE_COLOR_WRONG = "config.naraka.ore_color.error";

    public static final String HIDDEN_TOOLTIP = "item.tooltip.hidden";

    public static final String GLIDING_BOOST_TIP = "hud.gliding_boost";
    public static final String GLIDING_BOOST_ACCELERATION_TIP = "hud.gliding_boost.acceleration";

    public static String reinforcementEffect(Holder<ReinforcementEffect> reinforcementEffect) {
        Optional<ResourceKey<ReinforcementEffect>> key = reinforcementEffect.unwrapKey();
        if (key.isEmpty())
            throw new IllegalStateException("Resource key doesn't exists : " + reinforcementEffect);
        Identifier id = key.get().identifier();
        return Util.makeDescriptionId("reinforcement_effect", id);
    }

    public static String mobEffect(Holder<MobEffect> mobEffect) {
        return Util.makeDescriptionId("effect", mobEffect.unwrapKey().orElseThrow().identifier());
    }

    public static String equipmentSet(Identifier id) {
        return Util.makeDescriptionId("equipment_effect", id);
    }

    public static String tooltip(ResourceKey<Item> key) {
        return Util.makeDescriptionId(key.registry().getPath(), key.identifier()) + ".tooltip";
    }

    public static String tooltip(Identifier id, String suffix) {
        return Util.makeDescriptionId("item", id) + ".tooltip." + suffix;
    }

    public static String itemGroup(String path) {
        return "itemGroup." + path;
    }

    public static String keyMapping(String path) {
        return "key." + path;
    }

    public static String keyMappingCategory(Identifier id) {
        return id.toLanguageKey("key.category");
    }

    public static String toggleOreSeeThroughMessage(boolean enabled) {
        String state = enabled ? "enable" : "disable";
        return "message.naraka.ore_see_through." + state;
    }

    public static String animation(Identifier animationLocation) {
        return "animation." + animationLocation.getNamespace() + "." + animationLocation.getPath()
                .replace("animation/", "")
                .replace("/", ".");
    }

    public static String skill(Identifier skillLocation) {
        return "skill." + skillLocation.getNamespace() + "." + skillLocation.getPath().replace("skill/", "");
    }
}
