package com.yummy.naraka.fabric.data.lang;

import com.yummy.naraka.config.NarakaConfig;
import com.yummy.naraka.data.lang.AdvancementExtraComponents;
import com.yummy.naraka.data.lang.AdvancementNarakaComponents;
import com.yummy.naraka.data.lang.LanguageKey;
import com.yummy.naraka.data.lang.NarakaJadeProviderComponents;
import com.yummy.naraka.world.block.NarakaBlocks;
import com.yummy.naraka.world.damagesource.NarakaDamageTypes;
import com.yummy.naraka.world.effect.NarakaMobEffects;
import com.yummy.naraka.world.entity.NarakaEntityTypes;
import com.yummy.naraka.world.entity.ai.skill.herobrine.*;
import com.yummy.naraka.world.entity.ai.skill.origin_herobrine.ChargingSkill;
import com.yummy.naraka.world.entity.ai.skill.origin_herobrine.SwordSwingSkill;
import com.yummy.naraka.world.entity.animation.HerobrineAnimationIdentifiers;
import com.yummy.naraka.world.item.NarakaItems;
import com.yummy.naraka.world.item.NarakaJukeboxSongs;
import com.yummy.naraka.world.item.SoulType;
import com.yummy.naraka.world.item.alchemy.NarakaPotions;
import com.yummy.naraka.world.item.equipment.trim.NarakaTrimMaterials;
import com.yummy.naraka.world.item.equipmentset.EquipmentSetHelper;
import com.yummy.naraka.world.item.reinforcement.NarakaReinforcementEffects;
import com.yummy.naraka.world.item.tooltip.NarakaItemTooltip;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.world.item.Items;

import java.util.List;

public class DefaultLanguageProvider extends NarakaLanguageProviders {
    public DefaultLanguageProvider() {
        super("en_us", "ko_kr");
    }

    public static void add(FabricDataGenerator.Pack pack) {
        new DefaultLanguageProvider().addProvidersTo(pack::addProvider);
    }

    @Override
    protected void generate() {
        add(LanguageKey.ITEM_GROUP_NARAKA, "Naraka", "Naraka");
        add(LanguageKey.ITEM_GROUP_SOUL_MATERIALS, "Soul Materials", "영혼 재료");
        add(LanguageKey.ITEM_GROUP_TEST, "Naraka Test", "나락! 테스트");

        add(LanguageKey.KEY_CATEGORIES_NARAKA, "Naraka", "Naraka");
        add(LanguageKey.KEY_TOGGLE_ORE_SEE_THROUGH, "Toggle Ore See Through", "광물 투시 켜기/끄기");

        add(LanguageKey.toggleOreSeeThroughMessage(true), "Ore See Through is now enabled", "광물 투시 활성화됨");
        add(LanguageKey.toggleOreSeeThroughMessage(false), "Ore See Through is now disabled", "광물 투시 비활성화됨");

        add(LanguageKey.REINFORCEMENT_KEY, "Reinforcement: %d", "강화: %d");
        add(LanguageKey.BLESSED_KEY, "Blessed", "축복받음");
        add(LanguageKey.HEROBRINE_SCARF_KEY, "Scarf Attached", "스카프 장착됨");

        add(LanguageKey.CONFIG_TITLE, "Naraka Config");
        add(LanguageKey.CONFIG_CATEGORY_COMMON, "Naraka Common Config");
        addConfig(NarakaConfig.COMMON.showTestCreativeModeTab,
                List.of("Show Test Creative Mode Tab", "테스트 크리에이티브 모드 탭 표시"),
                List.of(
                        List.of("Restart required", "재시작 필요")
                )
        );
        addConfig(NarakaConfig.COMMON.enableStigma, "Enable Stigma", "낙인 활성화");
        addConfig(NarakaConfig.COMMON.stigmaStunDuration,
                List.of("Stigma Stun Duration", "낙인 스턴 지속시간"),
                List.of(
                        List.of("Stun duration in ticks", "낙인 스턴 지속 시간 (틱)")
                )
        );
        addConfig(NarakaConfig.COMMON.lockHealthRatio, "Lock Health Ratio", "체력 잠금 비율");

        add(LanguageKey.CONFIG_CATEGORY_CLIENT, "Naraka Client Config");
        addConfig(NarakaConfig.CLIENT.playHerobrineBossMusic, "Play Herobrine Boss Music", "히로빈 음악 재생");
        addConfig(NarakaConfig.CLIENT.displayGlidingBoostTip, "Display Gliding Boost Tip", "활공 부스트 팁 표시");
        addConfig(NarakaConfig.CLIENT.useVanillaCape, "Use Vanilla Cape", "바닐라 망토 사용");
        addConfig(NarakaConfig.CLIENT.enableOreSeeThrough,
                List.of("Enable Ore See Through", "광물 투시 활성화"),
                List.of(
                        List.of("Uses vanilla capes instead of Herobrine's cape.", "히로빈의 망토 대신 바닐라 망토를 사용합니다.")
                )
        );
        addConfig(NarakaConfig.CLIENT.oreSeeThroughRange, "Ore See Through Range", "광물 투시 거리");
        addConfig(NarakaConfig.CLIENT.cameraShakingSpeed, "Camera Shaking Speed", "카메라 흔들림 속도");
        addConfig(NarakaConfig.CLIENT.cameraShakingStrength, "Camera Shaking Strength", "카메라 흔들림 강도");
        addConfig(NarakaConfig.CLIENT.chromaticAberrationMultiplier, "Chromatic Aberration Intensity", "색수차 효과 강도");
        addConfig(NarakaConfig.CLIENT.bloomMultiplier, "Bloom Intensity", "빛번짐 효과 강도");
        addConfig(NarakaConfig.CLIENT.radialBlurMultiplier, "Radial Blur Intensity", "방사형 흐림 효과 강도");
        addConfig(NarakaConfig.CLIENT.glitchMultiplier, "Glitch Intensity", "글리치 효과 강도");
        add(LanguageKey.CONFIG_POSTEFFECT, "Post Effect Configurations", "포스트 이펙트 설정");
        add(LanguageKey.CONFIG_ORE_COLOR, "Ore Outline Color", "광물 외곽선 색");
        add(LanguageKey.CONFIG_ORE_COLOR_WRONG, "Wrong Format!", "잘못된 형식입니다!");

        add(NarakaJadeProviderComponents.SOUL_CRAFTING_BLOCK.translationKey, "Soul Crafting Block", "영혼 세공기");
        add(LanguageKey.JADE_SOUL_STABILIZER_KEY, "%d");
        add(NarakaJadeProviderComponents.SOUL_STABILIZER.translationKey, "Soul Stabilizer", "영혼 안정기");
        add(LanguageKey.JADE_STIGMA_KEY, ": %d", ": %d");
        add(LanguageKey.JADE_LOCKED_HEALTH_KEY, ": %d", ": %d");
        add(LanguageKey.JADE_DEATH_COUNT_KEY, "Death Count: %d", "데스카운트: %d");
        add(LanguageKey.JADE_NECTARIUM_CORE_ACTIVATED_KEY, "Activated", "활성화됨");
        add(LanguageKey.JADE_NECTARIUM_CORE_INACTIVATED_KEY, "Inactivated", "비활성화됨");
        add(LanguageKey.JADE_NECTARIUM_CORE_HONEY_KEY, "(%d left)", "(%d 남음)");
        add(NarakaJadeProviderComponents.SOUL_SMITHING_BLOCK.translationKey, "Soul Smithing Block", "영혼 대장장이 블록");
        add(NarakaJadeProviderComponents.NECTARIUM_CORE.translationKey, "Nectarium Core", "넥타륨 코어");
        add(NarakaJadeProviderComponents.ENTITY_DATA.translationKey, "Stigma", "낙인");

        add(LanguageKey.DISABLE_SKILL_USE_KEY, "Disable skill using", "스킬 사용 중지");

        add(LanguageKey.GLIDING_BOOST_TIP, "Press %s to boost", "%s키를 눌러 부스트 사용");
        add(LanguageKey.GLIDING_BOOST_ACCELERATION_TIP, "Press %s to accelerate", "%s키를 눌러 가속");

        add(SoulType.REDSTONE.translationKey(), "Redstone", "레드스톤");
        add(SoulType.COPPER.translationKey(), "Copper", "구리");
        add(SoulType.GOLD.translationKey(), "Gold", "금");
        add(SoulType.EMERALD.translationKey(), "Emerald", "에메랄드");
        add(SoulType.DIAMOND.translationKey(), "Diamond", "다이아몬드");
        add(SoulType.LAPIS.translationKey(), "Lapis", "청금석");
        add(SoulType.AMETHYST.translationKey(), "Amethyst", "자수정");
        add(SoulType.NECTARIUM.translationKey(), "Nectarium", "넥타륨");
        add(SoulType.GOD_BLOOD.translationKey(), "God Blood", "신의 피");

        add(LanguageKey.CHALLENGERS_BLESSING, "Challenger's Blessing", "도전자의 축복");

        addReinforcementEffect(NarakaReinforcementEffects.INCREASE_ATTACK_DAMAGE, "Increase attack damage", "공격력 증가");
        addReinforcementEffect(NarakaReinforcementEffects.INCREASE_ARMOR, "Increase armor", "방어력 증가");
        addReinforcementEffect(NarakaReinforcementEffects.INCREASE_ARMOR_TOUGHNESS, "Increase armor toughness", "방어 강도 증가");
        addReinforcementEffect(NarakaReinforcementEffects.KNOCKBACK_RESISTANCE, "Knockback resistance", "넉백 저항");
        addReinforcementEffect(NarakaReinforcementEffects.FASTER_LIQUID_SWIMMING, "Increase liquid swimming speed", "액체 수영 속도 증가");
        addReinforcementEffect(NarakaReinforcementEffects.IGNORE_LIQUID_PUSHING, "Ignore liquid pushing", "유체 흐름 무시");
        addReinforcementEffect(NarakaReinforcementEffects.FLYING, "Flying (Scroll!)", "비행 (스크롤!)");
        addReinforcementEffect(NarakaReinforcementEffects.ORE_SEE_THROUGH, "Ore see through", "광물 투시");
        addReinforcementEffect(NarakaReinforcementEffects.LAVA_VISION, "Lava vision", "용암 투시");
        addReinforcementEffect(NarakaReinforcementEffects.FIRE_RESISTANCE, "Fire Resistance", "화염 저항");
        addReinforcementEffect(NarakaReinforcementEffects.EFFICIENT_MINING_IN_WATER, "Efficient mining in water", "수중 채쿨 효율");
        addReinforcementEffect(NarakaReinforcementEffects.EFFICIENT_MINING_IN_AIR, "Efficient mining in air", "공중 채굴 효율");
        addReinforcementEffect(NarakaReinforcementEffects.WATER_BREATHING, "Water breathing", "수중 호흡");

        add(LanguageKey.equipmentSet(EquipmentSetHelper.ID_BLESSED), "Blessed Set", "축복 세트");
        add(LanguageKey.equipmentSet(EquipmentSetHelper.ID_CHALLENGER), "Challenger Set", "도전자 세트");

        addTrimMaterial(NarakaTrimMaterials.SOUL_INFUSED_REDSTONE, "Soul Infused Redstone Material", "영혼이 주입된 레드스톤 소재");
        addTrimMaterial(NarakaTrimMaterials.SOUL_INFUSED_COPPER, "Soul Infused Copper Material", "영혼이 주입된 구리 소재");
        addTrimMaterial(NarakaTrimMaterials.SOUL_INFUSED_GOLD, "Soul Infused Gold Material", "영혼이 주입된 금 소재");
        addTrimMaterial(NarakaTrimMaterials.SOUL_INFUSED_EMERALD, "Soul Infused Emerald Material", "영혼이 주입된 에메랄드 소재");
        addTrimMaterial(NarakaTrimMaterials.SOUL_INFUSED_DIAMOND, "Soul Infused Diamond Material", "영혼이 주입된 다이아몬드 소재");
        addTrimMaterial(NarakaTrimMaterials.SOUL_INFUSED_LAPIS, "Soul Infused Lapis Material", "영혼이 주입된 청금석 소재");
        addTrimMaterial(NarakaTrimMaterials.SOUL_INFUSED_AMETHYST, "Soul Infused Amethyst Material", "영혼이 주입된 자수정 소재");
        addTrimMaterial(NarakaTrimMaterials.SOUL_INFUSED_NECTARIUM, "Soul Infused Nectarium Material", "영혼이 주입된 넥타륨 소재");
        addTrimMaterial(NarakaTrimMaterials.GOD_BLOOD, "God Blood Material", "신의 피 소재");

        addAdvancement(AdvancementNarakaComponents.ROOT,
                List.of("Naraka", "나라카"),
                List.of("Lasciate ogni speranza, voi ch'entrate", "여기 들어오는 자, 모든 희망을 버려라")
        );
        addAdvancement(AdvancementNarakaComponents.SANCTUARY_COMPASS,
                List.of("Way to him", "그에게로 가는 길"),
                List.of("Get Sanctuary Compass", "생츄어리 나침반을 얻으세요")
        );
        addAdvancement(AdvancementNarakaComponents.FIND_HEROBRINE_SANCTUARY,
                List.of("Herobrine Sanctuary", "폭군의 성역"),
                List.of("Too Big!", "뭐가 이렇게 커?")
        );
        addAdvancement(AdvancementNarakaComponents.SUMMON_HEROBRINE,
                List.of("Naraka Tyrant", "나락의 폭군"),
                List.of("Summon Herobrine", "나락의 군주를 목도하세요")
        );
        addAdvancement(AdvancementNarakaComponents.KILL_HEROBRINE,
                List.of("Purified Soul", "정화된 영혼"),
                List.of("Defeat the lord of Naraka", "나락의 군주를 쓰러트리세요")
        );
        addAdvancement(AdvancementNarakaComponents.KILL_ORIGIN_HEROBRINE,
                List.of("Naraka Conqueror", "나락의 정복자"),
                List.of("Defeat the origin of Naraka", "나락의 근원을 쓰러트리세요")
        );
        addAdvancement(AdvancementNarakaComponents.PURIFIED_SOUL_METAL,
                List.of("Soap...?", "비누...?"),
                List.of("Get purified soul metal", "정화된 영혼 금속을 얻으세요")
        );
        addAdvancement(AdvancementNarakaComponents.PURIFIED_SOUL_SWORD,
                List.of("Pure vessel", "순수한 그릇"),
                List.of("It can be anything!", "무엇이든 될 수 있어!")
        );
        addAdvancement(AdvancementNarakaComponents.GOD_BLOOD,
                List.of("God's blood", "신의 피"),
                List.of("Amazing!", "굉장해 엄청나!")
        );
        addAdvancement(AdvancementNarakaComponents.SOUL_INFUSED_MATERIALS,
                List.of("Soul infused Minerals", "영혼이 깃든 광물"),
                List.of("Craft any type of soul-infused mineral", "아무 종류의 영혼이 깃든 광물을 만드세요")
        );
        addAdvancement(AdvancementNarakaComponents.STABILIZER,
                List.of("Stabilizer", "안정기"),
                List.of("Craft a soul stabilizer that can store a large amount of soul minerals", "대량의 영혼이 깃든 광물을 저장할 수 있는 영혼 안정기를 만드세요"))
        ;
        addAdvancement(AdvancementNarakaComponents.FILL_SOUL_STABILIZER,
                List.of("Fully charged", "충전 완료"),
                List.of("Completely fill a soul stabilizer with one type of soul-infused mineral", "영혼 안정기를 아무 종류의 영혼이 깃든 광물로 가득 채우세요")
        );
        addAdvancement(AdvancementNarakaComponents.CHALLENGERS_BLESSING,
                List.of("Challenger", "도전자"),
                List.of("Receive the Challenger's Blessing while wearing a full set of Soul Armor and holding its matching sword", "아무 종류의 영혼이 깃든 갑옷과 검을 가지고 도전자의 축복을 받으세요")
        );
        addAdvancement(AdvancementNarakaComponents.SOUL_SWORDS,
                List.of("Rainbow!", "무지개!"),
                List.of("Collect every color variant of the blessed soul swords", "모든 색의 축복받은 검을 수집하세요")
        );
        addAdvancement(AdvancementNarakaComponents.ULTIMATE_SPEAR,
                List.of("Long live the new Naraka tyrant", "새 나락의 폭군"),
                List.of("Get Ultimate soul spear", "궁극의 창을 얻으세요")
        );

        addAdvancement(AdvancementExtraComponents.BUY_NECTARIUM_CORE,
                List.of("What is this?", "이게 뭐지?"),
                List.of("Purchase a Nectarium Core from a Wandering Trader", "떠돌이 상인으로부터 넥타륨 코어를 구입하세요")
        );
        addAdvancement(AdvancementExtraComponents.ACTIVATE_NECTARIUM_CORE,
                List.of("A block flowing with tears and honey", "눈물과 꿀이 흐르는 블록"),
                List.of("Activate nectarium core", "넥타륨 코어에 꿀을 부어 활성화하세요")
        );
        addAdvancement(AdvancementExtraComponents.EAT_NECTARIUM,
                List.of("Yummy", "냠냠"),
                List.of("Mine and eat Nectarium", "자라는 넥타륨을 채굴해서 먹어보세요")
        );
        addAdvancement(AdvancementExtraComponents.CRAFT_SOUL_INFUSED_NECTARIUM,
                List.of("Inedible!", "먹을 수 없잖아?!"),
                List.of("Don't eat, give it to your soul", "먹지 마세요, 영혼에 양보하세요")
        );

        addJukeboxSound(NarakaJukeboxSongs.HEROBRINE_PHASE_1, "Herobrine Phase 1", "히로빈 1 페이즈");
        addJukeboxSound(NarakaJukeboxSongs.HEROBRINE_PHASE_2, "Herobrine Phase 2", "히로빈 2 페이즈");
        addJukeboxSound(NarakaJukeboxSongs.HEROBRINE_PHASE_3, "Herobrine Phase 3", "히로빈 3 페이즈");
        addJukeboxSound(NarakaJukeboxSongs.HEROBRINE_PHASE_4, "Herobrine Phase 4", "히로빈 4 페이즈");

        addEffectItem(Items.POTION, NarakaPotions.CHALLENGER, "Challenger's Potion", "도전자의 물약");
        addEffectItem(Items.SPLASH_POTION, NarakaPotions.CHALLENGER, "Challenger's Splash Potion", "도전자의 물약");
        addEffectItem(Items.LINGERING_POTION, NarakaPotions.CHALLENGER, "Challenger's Lingering Potion", "도전자의 물약");
        addEffectItem(Items.TIPPED_ARROW, NarakaPotions.CHALLENGER, "Challenger's Arrow", "도전자의 화살");
        addEffectItem(Items.POTION, NarakaPotions.BLESS, "Potion of Bless", "축복의 물약");
        addEffectItem(Items.SPLASH_POTION, NarakaPotions.BLESS, "Splash Potion of Bless", "투척용 축복의 물약");
        addEffectItem(Items.LINGERING_POTION, NarakaPotions.BLESS, "Lingering Potion of Bless", "잔류형 축복의 물약");
        addEffectItem(Items.TIPPED_ARROW, NarakaPotions.BLESS, "Arrow of Bless", "축복의 화살");

        addItem(NarakaItems.STIGMA_ROD, "Stigma Rod", "낙인 막대기");
        addItem(NarakaItems.NARAKA_FIREBALL_STAFF, "Naraka Fireball Staff");
        addItem(NarakaItems.RAINBOW_SWORD, "Rainbow Sword", "무지개 검");
        addItem(NarakaItems.PURIFIED_SOUL_SHARD, "Purified Soul Shard", "정화된 영혼 조각");
        addItem(NarakaItems.NECTARIUM, "Nectarium", "넥타륨");
        addItem(NarakaItems.GOD_BLOOD, "§lGod Blood", "§l신의 피");
        addItem(NarakaItems.PURIFIED_SOUL_UPGRADE_SMITHING_TEMPLATE, "Soul Smithing Template", "영혼 대장장이 형판");

        addItem(NarakaItems.SPEAR_ITEM, "Spear", "창");
        addItem(NarakaItems.MIGHTY_HOLY_SPEAR_ITEM, "Mighty Holy Spear", "강력한 성스러운 창");
        addItem(NarakaItems.SPEAR_OF_LONGINUS_ITEM, "Spear of Longinus", "롱기누스의 창");

        addItem(NarakaItems.PURIFIED_SOUL_HELMET, "Purified Soul Helmet", "정화된 영혼 투구");
        addItem(NarakaItems.PURIFIED_SOUL_CHESTPLATE, "Purified Soul Chestplate", "정화된 영혼 흉갑");
        addItem(NarakaItems.PURIFIED_SOUL_LEGGINGS, "Purified Soul Leggings", "정화된 영혼 레깅스");
        addItem(NarakaItems.PURIFIED_SOUL_BOOTS, "Purified Soul Boots", "정화된 영혼 부츠");

        addItem(NarakaItems.SOUL_INFUSED_REDSTONE, "Soul Infused Redstone", "영혼이 주입된 레드스톤");
        addItem(NarakaItems.SOUL_INFUSED_COPPER, "Soul Infused Copper", "영혼이 주입된 구리");
        addItem(NarakaItems.SOUL_INFUSED_GOLD, "Soul Infused Gold", "영혼이 주입된 금");
        addItem(NarakaItems.SOUL_INFUSED_EMERALD, "Soul Infused Emerald", "영혼이 주입된 에메랄드");
        addItem(NarakaItems.SOUL_INFUSED_DIAMOND, "Soul Infused Diamond", "영혼이 주입된 다이아몬드");
        addItem(NarakaItems.SOUL_INFUSED_LAPIS, "Soul Infused Lapis", "영혼이 주입된 청금석");
        addItem(NarakaItems.SOUL_INFUSED_AMETHYST, "Soul Infused Amethyst", "영혼이 주입된 자수정");
        addItem(NarakaItems.SOUL_INFUSED_NECTARIUM, "Soul Infused Nectarium", "영혼이 주입된 넥타륨");
        addItem(NarakaItems.PURIFIED_SOUL_METAL, "Purified Soul Metal", "정화된 영혼 금속");

        addItem(NarakaItems.SOUL_INFUSED_REDSTONE_SWORD, "Soul Infused Redstone Sword", "영혼이 주입된 레드스톤 검");
        addItem(NarakaItems.SOUL_INFUSED_COPPER_SWORD, "Soul Infused Copper Sword", "영혼이 주입된 구리 검");
        addItem(NarakaItems.SOUL_INFUSED_GOLD_SWORD, "Soul Infused Gold Sword", "영혼이 주입된 금 검");
        addItem(NarakaItems.SOUL_INFUSED_EMERALD_SWORD, "Soul Infused Emerald Sword", "영혼이 주입된 에메랄드 검");
        addItem(NarakaItems.SOUL_INFUSED_DIAMOND_SWORD, "Soul Infused Diamond Sword", "영혼이 주입된 다이아몬드 검");
        addItem(NarakaItems.SOUL_INFUSED_LAPIS_SWORD, "Soul Infused Lapis Sword", "영혼이 주입된 청금석 검");
        addItem(NarakaItems.SOUL_INFUSED_AMETHYST_SWORD, "Soul Infused Amethyst Sword", "영혼이 주입된 자수정 검");
        addItem(NarakaItems.SOUL_INFUSED_NECTARIUM_SWORD, "Soul Infused Nectarium Sword", "영혼이 주입된 넥타륨 검");
        addItem(NarakaItems.PURIFIED_SOUL_SWORD, "Purified Soul Sword", "정화된 영혼 검");

        addItem(NarakaItems.SANCTUARY_COMPASS, "Sanctuary Compass", "생츄어리 나침반");

        addItem(NarakaItems.HEROBRINE_PHASE_1_DISC, "Herobrine Phase 1 Disc", "히로빈 1 페이즈 음반");
        addItem(NarakaItems.HEROBRINE_PHASE_2_DISC, "Herobrine Phase 2 Disc", "히로빈 2 페이즈 음반");
        addItem(NarakaItems.HEROBRINE_PHASE_3_DISC, "Herobrine Phase 3 Disc", "히로빈 3 페이즈 음반");
        addItem(NarakaItems.HEROBRINE_PHASE_4_DISC, "Herobrine Phase 4 Disc", "히로빈 4 페이즈 음반");
        addItem(NarakaItems.HEROBRINE_SPAWN_EGG, "Herobrine Spawn Egg", "히로빈 생성 알");
        addItem(NarakaItems.DIAMOND_GOLEM_SPAWN_EGG, "Diamond Golem Spawn Egg", "다이아몬드 골렘 생성 알");
        addItem(NarakaItems.SKILL_CONTROLLER, "Skill Controller", "스킬 컨트롤러");
        addItem(NarakaItems.ANIMATION_CONTROLLER, "Animation Controller", "애니메이션 컨트롤러");
        addItem(NarakaItems.HEROBRINE_SCARF, "Herobrine Scarf", "히로빈 스카프");
        addItem(NarakaItems.NARAKA_PICKAXE, "Scythe of Ruin", "파멸의 낫");

        addItem(NarakaItems.LOCKED_HEALTH, "Locked Health");

        addBlock(NarakaBlocks.AMETHYST_ORE, "Amethyst Ore", "자수정 광석");
        addBlock(NarakaBlocks.DEEPSLATE_AMETHYST_ORE, "Deepslate Amethyst Ore", "심층암 자수정 광석");
        addBlock(NarakaBlocks.NECTARIUM_ORE, "Nectarium Ore", "넥타륨 광석");
        addBlock(NarakaBlocks.DEEPSLATE_NECTARIUM_ORE, "Deepslate Nectarium Ore", "심층암 넥타륨 광석");
        addBlock(NarakaBlocks.NECTARIUM_BLOCK, "Block of Nectarium", "넥타륨 블록");
        addBlock(NarakaBlocks.TRANSPARENT_BLOCK, "Block of Transparent", "투명 블록");
        addBlock(NarakaBlocks.IMITATION_GOLD_BLOCK, "Block of Imitation Gold", "거짓된 금 블록");
        addBlock(NarakaBlocks.AMETHYST_SHARD_BLOCK, "Block of Amethyst Shard", "자수정 조각 블록");

        addBlock(NarakaBlocks.SOUL_INFUSED_REDSTONE_BLOCK, "Block of Soul Infused Redstone", "영혼이 주입된 레드스톤 블록");
        addBlock(NarakaBlocks.SOUL_INFUSED_COPPER_BLOCK, "Block of Soul Infused Copper", "영혼이 주입된 구리 블록");
        addBlock(NarakaBlocks.SOUL_INFUSED_GOLD_BLOCK, "Block of Soul Infused Gold", "영혼이 주입된 금 블록");
        addBlock(NarakaBlocks.SOUL_INFUSED_EMERALD_BLOCK, "Block of Soul Infused Emerald", "영혼이 주입된 에메랄드 블록");
        addBlock(NarakaBlocks.SOUL_INFUSED_DIAMOND_BLOCK, "Block of Soul Infused Diamond", "영혼이 주입된 다이아몬드 블록");
        addBlock(NarakaBlocks.SOUL_INFUSED_LAPIS_BLOCK, "Block of Soul Infused Lapis", "영혼이 주입된 청금석 블록");
        addBlock(NarakaBlocks.SOUL_INFUSED_AMETHYST_BLOCK, "Block of Soul Infused Amethyst", "영혼이 주입된 자수정 블록");
        addBlock(NarakaBlocks.SOUL_INFUSED_NECTARIUM_BLOCK, "Block of Soul Infused Nectarium", "영혼이 주입된 넥타륨 블록");

        addBlock(NarakaBlocks.HEROBRINE_TOTEM, "Herobrine Totem", "히로빈 토템");
        addBlock(NarakaBlocks.PURIFIED_SOUL_LANTERN, "Purified Soul Lantern", "정화된 영혼 랜턴");
        addBlock(NarakaBlocks.PURIFIED_SOUL_CHAIN, "Purified Soul Chain", "정화된 영혼 사슬");
        addBlock(NarakaBlocks.PURIFIED_SOUL_LAMP, "Purified Soul Lamp", "정화된 영혼 조명");
        addBlock(NarakaBlocks.PURIFIED_SOUL_FIRE_BLOCK, "Purified Soul Fire", "정화된 영혼 불");
        addBlock(NarakaBlocks.PURIFIED_SOUL_METAL_BLOCK, "Block of Purified Soul Metal", "정화된 영혼 금속 블록");
        addBlock(NarakaBlocks.NECTARIUM_CORE_BLOCK, "Nectarium Core", "넥타륨 코어");
        addBlock(NarakaBlocks.NECTARIUM_CRYSTAL_BLOCK, "Nectarium Crystal", "넥타륨 결정");
        addBlock(NarakaBlocks.SOUL_STABILIZER, "Soul Stabilizer", "영혼 안정기");
        addBlock(NarakaBlocks.SOUL_SMITHING_BLOCK, "Soul Smithing Block", "영혼 대장장이 블록");
        addBlock(NarakaBlocks.NARAKA_PORTAL, "Naraka Portal", "나락 포탈");

        add(LanguageKey.HIDDEN_TOOLTIP, "Hold SHIFT for details", "쉬프트를 눌러 툴팁 표시");

        addTooltip(NarakaItemTooltip.HEROBRINE_SCARF, List.of(
                List.of("Can be worn in the chestplate slot, or combined with armor using a 'Soul Smithing Block'.", "흉갑 슬롯에 착용하거나, '영혼 대장장이 블록'를 통해 갑옷에 합성할 수 있다."),
                List.of("Along the inner lining of the cape, the image of 'Naraka' where it once existed flickers.", "망토의 내면을 따라, 그것이 존재했던 「나락」의 형상이 일렁거린다."),
                List.of("However, this merely reflects it; one cannot enter or leave 'Naraka' through this.", "다만 이것은 그저 비출 뿐, 이것을 통해 「나락」을 드나들 수는 없다.")
        ));
        addTooltip(NarakaItemTooltip.NARAKA_PICKAXE, List.of(
                List.of("Can be used as a pickaxe or an axe.", "곡괭이나 도끼로 사용할 수 있다."),
                List.of("Wandering through otherworldly realms in search of 'Color', it trampled and absorbed everything in its path.", "「색채」를 찾아 이계를 떠돌며, 발길이 닿는 대로 짓밟아 흡수했다."),
                List.of("An entity that always appears through Naraka, leaving only void in the worlds it invades before vanishing.", "항상 나락을 통해 나타나, 침입한 세계에 공허만을 남기고 사라지는 존재."),
                List.of("Thus, in some worlds it is called the 'God of Void', and in others, the 'Tyrant of Naraka'.", "그렇기에 어느 세계에서는 '공허의 신', 어느 세계에서는 '나락의 폭군'이라고 불린다.")
        ));
        addTooltip(NarakaItemTooltip.GOD_BLOOD, List.of(
                List.of("Used as a crafting material for powerful equipment.", "강력한 장비의 재료로 사용된다."),
                List.of("It can also be charged into a 'Soul Stabilizer' to forge powerful gear.", "또한, '영혼 안정기'에 충전하여 강력한 장비 단조에 사용할 수도 있다."),
                List.of("The essence behind a name shrouded in fear and awe is a gluttony to fill a void.", "온갖 공포와 경외를 담은 이름의 본질은 결핍을 채우기 위한 탐식."),
                List.of("Unable to gain color, yearning for color, it sought to strip away colors and add them to itself.", "색을 얻지 못하고, 색을 갈망하며, 색을 빼앗아 자신에게 더하려 했다."),
                List.of("Yet no matter what is added, black remains black. Even its remaining ashes are merely pitch-black emptiness.", "하나 무엇을 더한들 검은색은 그저 검은색. 남은 유해마저도 새까만 허무일 뿐.")
        ));
        addTooltip(NarakaItemTooltip.SPEAR, List.of(
                List.of("Can be forged at the Smithing Table using Divine Blood and the Soul Smithing Template.", "대장장이 작업대에서 신의 피와 영혼 대장장이 형판을 사용해 제련할 수 있다."),
                List.of("A weapon fashioned with its very soul as the blade.", "그것의 영혼을 창날 삼아 가공한 무기."),
                List.of("Having merely given physical shape to the blade, its power is pitiful;", "물리적으로 창날의 형태를 만드는 것에 그쳤기에 위력은 형편없으나,"),
                List.of("Yet as an offering for a far greater weapon, it could not be more fitting.", "더 강력한 무기를 위한 제물로서는 더할 나위 없이 적합하다.")
        ));
        addTooltip(NarakaItemTooltip.MIGHTY_HOLY_SPEAR, List.of(
                List.of("Bless the mineral swords infused with eight distinct souls, and use them together as materials to craft the ultimate weapon.", "서로 다른 여덟 종류의 영혼이 주입된 광물 검에 축복을 내려, 함께 재료로 사용해 궁극의 무기를 제작할 수 있다."),
                List.of("The Tyrant has fallen, yet the 'Naraka' still demands one to reign.", "군주는 죽었으나, 「나락」은 군림하는 자를 필요로 하니."),
                List.of("Regicide, prove thy worthiness to claim the throne through eight trials of tribulation.", "시해자여, 여덟 번의 고행으로서 스스로가 군주의 자리에 걸맞음을 증명하라.")
        ));
        addTooltip(NarakaItemTooltip.SPEAR_OF_LONGINUS, List.of(
                List.of("Can be thrown, automatically returning to its owner.", "투척할 수 있으며, 주인에게 자동으로 되돌아온다."),
                List.of("Instantly kills hit enemies, regardless of the attack method.", "공격 방식에 관계 없이 적중한 적을 즉사시킨다."),
                List.of("Eight rests, eight proofs.", "여덟 번의 안식, 여덟 번의 증명."),
                List.of("Your worth is proven, Regicide; the throne of 'Naraka' is now yours.", "자격은 증명되었으니, 시해자여, 「나락」의 옥좌는 이제 그대의 것."),
                List.of("This weapon is the purest power obtained at the end of that journey, and proof that you have been reborn as the sovereign of 'Naraka'.", "이 무구는 옥좌가 그대에게 바치는 가장 순수한 힘이자, 새로운 「나락」의 군주로서의 증명이다.")
        ));
        addTooltip(NarakaItemTooltip.SANCTUARY_COMPASS, List.of(
                List.of("Points toward the nearest 'Herobrine Sanctuary' structure in the current world.", "현재 월드에 있는 가장 가까운 '히로빈 성역' 건축물이 있는 방향을 가리킨다."),
                List.of("The world tends to adjust causality for the sake of its own survival.", "세계는 그 자신의 존속을 위해 인과를 조정하는 경향을 보인다."),
                List.of("As part of this, it will always point toward the sanctuary of that which invaded the world.", "이것은 그 일환으로서, 언제나 세계를 침범한 그것의 성역을 가리킬 것이다."),
                List.of("Awaiting the arrival of a hero who can defeat it and ensure the continuation of the world.", "그것을 쓰러뜨리고 세계의 존속을 이어나갈 수 있는, 영웅이 나타나기를 기다리며.")
        ));
        addTooltip(NarakaItemTooltip.IMITATION_GOLD, List.of(
                List.of("When placed, it turns adjacent Iron Blocks into Blocks of Imitation Gold.", "설치되어 있으면, 인접한 철 블록을 거짓된 금 블럭으로 변화시킨다."),
                List.of("Also used to duplicate 'Herobrine Totems'.", "또한 '히로빈 토템'을 복사하는 데에도 사용된다."),
                List.of("Gold holds brilliance, and brilliance summons it.", "금은 광채를 품고, 광채는 그것을 불러낸다."),
                List.of("This gold is a false creation, holding a fainter brilliance than genuine gold.", "이 금은 원래의 금보다 미약한 광채를 품은, 거짓된 것."),
                List.of("Yet precisely because it is a false brilliance, it is all the more effective in guiding its steps.", "하나 거짓된 광채이기에, 그것의 발을 이끄는 데에는 더없이 효과적이다.")
        ));
        addTooltip(NarakaItemTooltip.HEROBRINE_TOTEM, List.of(
                List.of("Can summon Herobrine by stacking 2 Blocks of Imitation Gold, a Herobrine Totem, and 1 Netherrack from bottom to top, then setting it on fire.", "거짓된 금 블록 2개, 히로빈 토템, 네더랙 1개를 아래에서부터 순서대로 쌓아 올리고 불을 붙여 히로빈을 불러낼 수 있다."),
                List.of("Herobrine can only be summoned within a 'Herobrine Sanctuary' structure.", "히로빈은 '히로빈 생츄어리' 건축물 내에서만 소환할 수 있다."),
                List.of("A monument engraved with its face.", "그것의 얼굴이 새겨진 비석."),
                List.of("When the false gold catches its eyes and guides its footsteps, this vessel summons and binds its physical body to this world.", "거짓된 금이 그것의 눈길을 사로잡고 발걸음을 이끌면, 이것이 그것의 육신을 이 세계에 불러들이고, 고정시킨다.")
        ));
        addTooltip(NarakaItemTooltip.SOUL_INFUSED_MATERIALS, List.of(
                List.of("Used to charge the 'Soul Stabilizer'.", "'영혼 안정기'를 충전하는 데 사용한다."),
                List.of("An item created by infusing its soul fragments—desperate for color—into minerals that radiate the most vibrant hues.", "색을 갈망하는 그것의 영혼 조각을, 가장 강렬한 색채를 발하는 광물에 스미게 한 물건."),
                List.of("The yearning of a soul that craved color has been fulfilled by becoming one with the most vivid radiance.", "색을 갈망하던 영혼의 갈망이, 가장 강렬한 색채와 직접 하나가 됨으로서 충족되어 있다.")
        ));
        addTooltip(NarakaItemTooltip.SOUL_STABILIZER, List.of(
                List.of("After placing, right-click with soul-infused minerals or God Blood to charge it.", "설치 후, 영혼이 주입된 광물이나 신의 피를 우클릭하여 충전할 수 있다."),
                List.of("Charging must be done using only one type of item.", "충전은 한 종류의 아이템으로만 이루어져야 한다.")
        ));
        addTooltip(NarakaItemTooltip.SOUL_SMITHING_BLOCK, List.of(
                List.of("After placing, equip a charged Soul Stabilizer and a Smithing Template to forge specific equipment.", "설치 후, 충전된 영혼 안정기와 대장장이 형판을 장착해 특정 장비를 단조할 수 있다."),
                List.of("Forging consumes a certain amount of minerals or God Blood charged in the Soul Stabilizer.", "단조 시, 영혼 안정기에 충전된 광물이나 신의 피를 일정량 소모한다.")
        ));
        addTooltip(NarakaItemTooltip.PURIFIED_SOUL_METAL, List.of(
                List.of("Used as a material for rare equipment.", "희귀한 장비의 재료로 사용된다."),
                List.of("Though called a metal, it is closer to its scattered soul taking form and solidifying.", "금속이라고 칭하지만, 흩어진 그것의 영혼이 형체를 이루어 굳은 것에 가깝다.")
        ));
        addTooltip(NarakaItemTooltip.PURIFIED_SOUL_SWORD, List.of(
                List.of("Right-click to ignite black fire. The black fire can only be extinguished by left-clicking with this item.", "우클릭으로 검은 불을 붙일 수 있다. 검은 불은 해당 아이템의 좌클릭으로만 제거할 수 있다."),
                List.of("Can be forged at a Soul Smithing Block using minerals or God Blood.", "영혼 대장장이 작업대에서 광물이나 신의 피를 사용해 단조할 수 있다."),
                List.of("The purest vessel.", "가장 순수한 그릇."),
                List.of("To use it in a ritual, it must first be attuned using soul-infused minerals.", "의식에 사용하기 위해선 먼저 영혼이 주입된 광물을 통해 조율할 필요가 있다.")
        ));
        addTooltip(NarakaItemTooltip.SOUL_INFUSED_SWORDS_DEFAULT, List.of(
                List.of("Holding this sword while wearing all 4 pieces of Purified Soul Armor forged from the same mineral activates the 'Challenger' buff.", "이 검을 들고, 이 검의 광물과 동일한 광물로 단조된 영혼 갑옷 4개를 착용할 시, '도전자' 버프가 활성화된다."),
                List.of("Defeating Herobrine with the 'Challenger' buff active bestows a blessing upon the sword and destroys all equipped armor.", "'도전자' 버프를 가진 상태로 히로빈을 처치할 경우, 검에 축복이 내려지며 갑옷이 전부 파괴된다."),
                List.of("The challenger must wear the soul stabilized through satisfied craving, wield it as a weapon, and lay to rest to rest the entity that failed to shed its yearning.", "도전자는 갈망의 충족으로서 안정화된 영혼을 두르고, 무기로서 쥔 채, 갈망을 벗지 못한 그것을 다시 잠재워야 한다."),
                List.of("By doing so, its soul will resonate with the stabilized soul to find peace, and its blessing shall be bestowed upon the weapon held by the challenger.", "그럼으로서, 그것의 영혼은 안정화된 영혼과 공명하여 안식을 찾고, 도전자가 쥔 무기에는 그것의 축복이 내려질 것이다.")
        ));
        addTooltip(NarakaItemTooltip.SOUL_INFUSED_SWORDS_BLESSED, List.of(
                List.of("Used as a crafting material for the ", ""),
                List.of("「Spear of Longinus」", "「롱기누스의 창」"),
                List.of(".", "의 재료로 사용된다."),
                List.of("Blessed equipment resonates, drawing one another in,", "축복이 내려진 무구는 서로 공명하여 끌어당기고,"),
                List.of("and when connected through its blood, it will reveal its purest power.", "그것의 피를 매개로 연결될 때, 가장 순수한 힘을 드러낼 것이다.")
        ));
        addTooltip(NarakaItemTooltip.PURIFIED_SOUL_ARMORS_DEFAULT, List.of(
                List.of("Can be forged at a Soul Smithing Block using minerals or God Blood.", "영혼 대장장이 작업대에서 광물이나 신의 피를 사용해 단조할 수 있다."),
                List.of("The purest vessel.", "가장 순수한 그릇."),
                List.of("To use it in a ritual, it must first be attuned using soul-infused minerals.", "의식에 사용하기 위해선 먼저 영혼이 주입된 광물을 통해 조율할 필요가 있다."),
                List.of("Or, by using its blood—", "혹은, 그것의 피를 사용하여―")
        ));
        addTooltip(NarakaItemTooltip.PURIFIED_SOUL_ARMORS_SOUL, List.of(
                List.of("Wearing all 4 pieces of Purified Soul Armor forged from the same mineral and holding a sword forged from that same mineral activates the 'Challenger' buff.", "이 갑옷의 광물과 동일한 광물로 단조된 영혼 갑옷 4개를 착용하고, 이 갑옷의 광물과 동일한 광물로 단조된 검을 들 시, '도전자' 버프가 활성화된다."),
                List.of("Defeating Herobrine with the 'Challenger' buff active bestows a blessing upon the sword and destroys all equipped armor.", "'도전자' 버프를 가진 상태로 히로빈을 처치할 경우, 검에 축복이 내려지며 갑옷이 전부 파괴된다."),
                List.of("The challenger must wear the soul stabilized through satisfied craving, wield it as a weapon, and lay back to rest the entity that failed to shed its yearning.", "도전자는 갈망의 충족으로서 안정화된 영혼을 두르고, 무기로서 쥔 채, 갈망을 벗지 못한 그것을 다시 잠재워야 한다."),
                List.of("By doing so, its soul will resonate with the stabilized soul to find peace, and its blessing shall be bestowed upon the weapon held by the challenger.", "그럼으로서, 그것의 영혼은 안정화된 영혼과 공명하여 안식을 찾고, 도전자가 쥔 무기에는 그것의 축복이 내려질 것이다.")
        ));
        addTooltip(NarakaItemTooltip.PURIFIED_SOUL_ARMOR_BLESSED, List.of(
                List.of("Armor that yields supreme power through the resonance of mutual gluttony.", "탐식과 탐식이 공명하여, 가장 강력한 힘을 자아내는 갑주."),
                List.of("Two souls—yet one—touching without satisfaction, devour each other and wail in endless agony.", "만족되지 못한 채 맞닿은 둘이자 하나의 영혼은 서로를 탐식하고, 끊임없는 고통 속에서 울부짖는다.")
        ));
        addTooltip(NarakaItemTooltip.NECTARIUM, List.of(
                List.of("Edible. Consuming it fully restores Saturation, Hunger, and Health.", "먹을 수 있으며, 먹을 시 포만도와 허기, 체력이 최대치로 회복된다."),
                List.of("In a certain alternate dimension, it is said that those who break their contracts shall suffer the 'Wrath of the Rock'.", "어떤 이차원에서는 계약을 지키지 못한 이에게 「돌을 먹는 형벌」을 내린다고 한다.")
        ));
        addTooltip(NarakaItemTooltip.NECTARIUM_CORE, List.of(
                List.of("Can be activated using a Honey Bottle, generating Nectarium Crystals upon activation.", "꿀병을 사용해 활성화시킬 수 있으며, 활성화시킬 경우 넥타륨 결정을 만들어낸다."),
                List.of("Plants, ores... they're both just things you 'extract' from the earth, right?", "광물이나 작물이나, 둘 다 '물'이기에 거기서 거기."),
                List.of("Therefore, this is a revolutionary crop designed to save 22nd-century humanity.", "그러므로 이것은 22세기의 인류를 구원할 신개념 작물이다.")
        ));

        addEntityType(NarakaEntityTypes.HEROBRINE, "Naraka Tyrant: Herobrine", "나락의 폭군: 히로빈");
        addEntityType(NarakaEntityTypes.ORIGIN_HEROBRINE, "The Origin of Naraka: Herobrine", "나락의 근원: 히로빈");
        addEntityType(NarakaEntityTypes.SHADOW_HEROBRINE, "Shadow Herobrine", "그림자 히로빈");
        addEntityType(NarakaEntityTypes.THROWN_SPEAR, "Spear", "창");
        addEntityType(NarakaEntityTypes.THROWN_MIGHTY_HOLY_SPEAR, "Mighty Holy Spear", "강력한 성스러운 창");
        addEntityType(NarakaEntityTypes.THROWN_SPEAR_OF_LONGINUS, "Spear of Longinus", "롱기누스의 창");
        addEntityType(NarakaEntityTypes.NARAKA_FIREBALL, "Naraka Fireball", "나락 화염구");
        addEntityType(NarakaEntityTypes.PICKAXE_SLASH, "Pickaxe Slash");
        addEntityType(NarakaEntityTypes.DIAMOND_GOLEM, "Diamond Golem", "다이아몬드 골렘");
        addEntityType(NarakaEntityTypes.MAGIC_CIRCLE, "Magic Circle", "마법진");
        addEntityType(NarakaEntityTypes.NARAKA_PICKAXE, "Naraka Pickaxe", "파멸의 낫");
        addEntityType(NarakaEntityTypes.COLORED_LIGHTNING_BOLT, "Colored Lightning Bolt");
        addEntityType(NarakaEntityTypes.MASSIVE_LIGHTNING, "Massive Lightning");
        addEntityType(NarakaEntityTypes.CORRUPTED_STAR, "Corrupted Star", "부패의 별");
        addEntityType(NarakaEntityTypes.SHINY_EFFECT, "Shiny Effect");
        addEntityType(NarakaEntityTypes.AREA_EFFECT, "Area Effect");
        addEntityType(NarakaEntityTypes.NARAKA_PORTAL, "Naraka Portal");
        addEntityType(NarakaEntityTypes.LIGHTNING_CIRCLE, "Lightning Circle");

        addDamageType(NarakaDamageTypes.SPEAR_OF_LONGINUS, "%1$s had their color and existence completely devoured", "군주가 %1$s의 죽음을 명했습니다");
        addDamageType(NarakaDamageTypes.STIGMA, "%1$s was deprived of life by %2$s's stacked stigma", "%1$s이(가) %2$s의 낙인이 중첩돼 생명을 빼앗겼습니다");
        addDamageType(NarakaDamageTypes.STIGMA_CONSUME, "%2$s consumed the stigma on %1$s to take their life", "%2$s이(가) %1$s의 낙인을 소모해 생명을 앗아갔습니다");
        addDamageType(NarakaDamageTypes.PICKAXE_SLASH, "%1$s was slain by %2$s", "%1$s이(가) %2$s에 썰렸습니다");
        addDamageType(NarakaDamageTypes.NARAKA_FIREBALL, "%1$s was blown up by %2$s's Naraka Fireball", "%1$s이(가) %2$s이(가) 던진 나락 화염구에 폭발했습니다");
        addDamageType(NarakaDamageTypes.PURIFIED_SOUL_FIRE, "%1$s was consumed by black flames", "%1$s이(가) 검은 불 속에서 타 죽었습니다");
        addDamageType(NarakaDamageTypes.SOUL_ATTACK, "%2$s executed %1$s", "%2$s이(가) %1$s을(를) 처형했습니다");
        addDamageType(NarakaDamageTypes.EARTH_SHOCK, "%1$s was crushed to pieces by %2$s's Earth Shock attack", "%2$s의 강력한 지면 파쇄 공격에 맞아 %1$s의 온몸이 으스러졌습니다");
        addDamageType(NarakaDamageTypes.PARRYING, "%1$s took the full brunt of their own attack from %2$s", "%1$s이(가) %2$s에게 자신의 공격을 그대로 돌려받았습니다");

        add(LanguageKey.mobEffect(NarakaMobEffects.CHALLENGERS_BLESSING_AMETHYST), "Challenger's Blessing", "도전자의 축복");
        add(LanguageKey.mobEffect(NarakaMobEffects.CHALLENGERS_BLESSING_COPPER), "Challenger's Blessing", "도전자의 축복");
        add(LanguageKey.mobEffect(NarakaMobEffects.CHALLENGERS_BLESSING_DIAMOND), "Challenger's Blessing", "도전자의 축복");
        add(LanguageKey.mobEffect(NarakaMobEffects.CHALLENGERS_BLESSING_EMERALD), "Challenger's Blessing", "도전자의 축복");
        add(LanguageKey.mobEffect(NarakaMobEffects.CHALLENGERS_BLESSING_GOLD), "Challenger's Blessing", "도전자의 축복");
        add(LanguageKey.mobEffect(NarakaMobEffects.CHALLENGERS_BLESSING_LAPIS), "Challenger's Blessing", "도전자의 축복");
        add(LanguageKey.mobEffect(NarakaMobEffects.CHALLENGERS_BLESSING_NECTARIUM), "Challenger's Blessing", "도전자의 축복");
        add(LanguageKey.mobEffect(NarakaMobEffects.CHALLENGERS_BLESSING_REDSTONE), "Challenger's Blessing", "도전자의 축복");
        add(LanguageKey.mobEffect(NarakaMobEffects.GOD_BLESS), "God Bless", "신의 축복");

        add(LanguageKey.animation(HerobrineAnimationIdentifiers.COMBO_ATTACK_1), "P1 Combo Attack 1", "연계 공격 1");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.COMBO_ATTACK_2), "P1Combo Attack 2", "연계 공격 2");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.COMBO_ATTACK_3), "P1 Combo Attack 3", "연계 공격 3");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.COMBO_ATTACK_4), "P1 Combo Attack 4", "연계 공격 4");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.COMBO_ATTACK_5), "P1 Combo Attack 5", "연계 공격 5");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.IDLE), "P1 Idle", "대기");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.WALKING), "P1 Walking", "걷기");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.PHASE_3_IDLE), "P3 Idle", "3페 걷기");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.ENTER_PHASE_2), "P1 Enter Phase 2", "2페 진입");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.PREPARE_PHASE_3), "P2 Prepare Phase 3", "3페 준비");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.ENTER_PHASE_3), "P3 Enter Phase 3", "3페 진입");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.STAGGERING), "P1 Staggering", "허약");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.STAGGERING_PHASE_2), "P1 Staggering Enter Phase 2", "허약 2페 진입");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.BLOCKING), "P1 Blocking");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.RUSH), "P1 Rush", "돌진");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.RUSH_SUCCEED), "P1 Rush Succeed", "돌진 성공");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.RUSH_FAILED), "P1 Rush Failed", "돌진 실패");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.STIGMATIZE_ENTITIES), "P2 Gimmick", "2 페이즈 기믹");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.STIGMATIZE_ENTITIES_START), "P2 Gimmick Start", "2 페이즈 기믹 시작");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.STIGMATIZE_ENTITIES_END), "P2 Gimmick End", "2 페이즈 기믹 종료");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.THROW_NARAKA_FIREBALL), "P1 Throw Naraka Fireball", "화염구 투척");

        add(LanguageKey.animation(HerobrineAnimationIdentifiers.FINAL_COMBO_ATTACK_1), "P3 Combo Attack 1");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.FINAL_COMBO_ATTACK_2), "P3 Combo Attack 2");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.FINAL_COMBO_ATTACK_3), "P3 Combo Attack 3");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.FINAL_COMBO_ATTACK_1_RETURN), "P3 Combo Attack 1 Return");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.FINAL_COMBO_ATTACK_2_RETURN), "P3 Combo Attack 2 Return");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.CHZZK), "Chzzk");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.HIDDEN_CHZZK), "Hidden Chzzk");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.CARPET_BOMBING), "P3 Carpet Bombing");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.STAR_SHOOTING_1), "P3 Star Shooting 1");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.STAR_SHOOTING_2), "P3 Star Shooting 2");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.STAR_SHOOTING_3), "P3 Star Shooting 3");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.EXPLOSION), "P3 Explosion");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.DYING), "Dying");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.PARRYING), "P3 Parrying", "패링");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.PARRYING_SUCCEED), "P3 Parrying Succeed", "패링 성공");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.PARRYING_FAILED), "P3 Parrying Failed", "패링 실패");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.RYOIKI_TENKAI), "P3 Ryoiki Tenkai", "영역 전개");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.PICKAXE_SLASH_TRIPLE), "P3 Triple Pickaxe Slash");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.PICKAXE_SLASH_SINGLE), "P3 Single Pickaxe Slash");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.STORM), "P3 Storm", "폭풍");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.EARTH_SHOCK), "P3 Earth Shock");

        add(LanguageKey.animation(HerobrineAnimationIdentifiers.CHARGING), "Charging", "충전");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.SWORD_ATTACK), "Sword Attack");
        add(LanguageKey.animation(HerobrineAnimationIdentifiers.SWORD_ATTACK_SPIN), "Sword Attack Spin");

        add(LanguageKey.skill(RushSkill.LOCATION), "P1 Rush");
        add(LanguageKey.skill(DashSkill.LOCATION), "P1 Dash");
        add(LanguageKey.skill(DashAroundSkill.LOCATION), "P1 Dash Around");
        add(LanguageKey.skill(PunchSkill.LOCATION), "P1 Combo Attack 1");
        add(LanguageKey.skill(UppercutSkill.LOCATION), "P1 Combo Attack 2");
        add(LanguageKey.skill(SpinningSkill.LOCATION), "P1 Combo Attack 3");
        add(LanguageKey.skill(SuperHitSkill.LOCATION), "P1 Combo Attack 4");
        add(LanguageKey.skill(LandingSkill.LOCATION), "P1 Combo Attack 5");
        add(LanguageKey.skill(ThrowFireballSkill.LOCATION), "P1 Throw Fireball");
        add(LanguageKey.skill(StigmatizeEntitiesSkill.LOCATION), "P2 Gimmick");
        add(LanguageKey.skill(WalkAroundTargetSkill.LOCATION), "P1 Walk Around");
        add(LanguageKey.skill(FlickerSkill.LOCATION), "P1 Flicker");
        add(LanguageKey.skill(StormSkill.LOCATION), "P3 #1 REDSTONE [Storm]");
        add(LanguageKey.skill(StarShootingSkill.IDENTIFIER), "P3 #2 COPPER [Star Shooting]");
        add(LanguageKey.skill(ExplosionSkill.LOCATION), "P3 #3 GOLD [Explosion]");
        add(LanguageKey.skill(RyoikiTenkaiSkill.IDENTIFIER), "P3 #4 EMERALD [Ryoiki Tenkai]");
        add(LanguageKey.skill(SplitAttackSkill.LOCATION), "P3 #5 DIAMOND [Combo Attack 1]");
        add(LanguageKey.skill(SpinUpSkill.LOCATION), "P3 #5 DIAMOND [Combo Attack 2]");
        add(LanguageKey.skill(StrikeDownSkill.LOCATION), "P3 #5 DIAMOND [Combo Attack 3]");
        add(LanguageKey.skill(PickaxeSlashSkill.SINGLE), "P3 #6 LAPIS [Pickaxe Slash Single]");
        add(LanguageKey.skill(PickaxeSlashSkill.TRIPLE), "P3 #6 LAPIS [Pickaxe Slash Triple]");
        add(LanguageKey.skill(EarthShockSkill.LOCATION), "P3 #7 AMETHYST [Earth Shock]");
        add(LanguageKey.skill(ParryingSkill.LOCATION), "P3 #8 NECTARIUM [Parrying]");
        add(LanguageKey.skill(DestroyStructureSkill.LOCATION), "P3 Destroy Structure (Enter Phase 3)");
        add(LanguageKey.skill(SummonShadowSkill.LOCATION), "P1 Summon Shadow");
        add(LanguageKey.skill(SpawnPickaxeSkill.LOCATION), "P3 Pickaxe Strike");
        add(LanguageKey.skill(BlockingSkill.LOCATION), "P1 Blocking");
        add(LanguageKey.skill(ChargingSkill.IDENTIFIER), "Charging");
        add(LanguageKey.skill(SwordSwingSkill.IDENTIFIER), "Sword Swing");

        add(LanguageKey.STIGMA_GET.successKey(), "Stigma for %s is %d", "%s의 낙인은 %d입니다");
        add(LanguageKey.STIGMA_GET.failedKey(), "Failed to get stigma", "낙인 수치를 가져오지 못했습니다");
        add(LanguageKey.STIGMA_SET.successKey("single"), "Set stigma for %s to %d", "%s의 낙인을 %d(으)로 설정했습니다");
        add(LanguageKey.STIGMA_SET.successKey("multiple"), "Set stigma for %d entities to %d", "%d개의 엔티티의 낙인을 %d(으)로 설정했습니다");
        add(LanguageKey.STIGMA_SET.failedKey(), "Failed to set stigma", "낙인을 설정하지 못했습니다");
        add(LanguageKey.STIGMA_INCREASE.successKey("single"), "Increased stigma for %s", "%s의 낙인을 증가시켰습니다");
        add(LanguageKey.STIGMA_INCREASE.successKey("multiple"), "Increased stigma for %d entities", "%d개의 엔티티의 낙인을 증가시켰습니다");
        add(LanguageKey.STIGMA_INCREASE.failedKey(), "Failed to increase stigma", "낙인을 증가시키지 못했습니다");
        add(LanguageKey.STIGMA_REMOVE.successKey("single"), "Removed stigma from %s", "%s의 낙인을 제거했습니다");
        add(LanguageKey.STIGMA_REMOVE.successKey("multiple"), "Removed stigma from %d entities", "%d개의 엔티티의 낙인을 제거했습니다");
        add(LanguageKey.STIGMA_REMOVE.failedKey(), "Failed to remove stigma", "낙인을 제거하지 못했습니다");
        add(LanguageKey.STIGMA_CONSUME.successKey("single"), "%s consumed %s's stigma", "%s(이)가 %s의 낙인을 소모했습니다");
        add(LanguageKey.STIGMA_CONSUME.successKey("multiple"), "%s consumed stigma from %d entities", "%s(이)가 %d개의 엔티티의 낙인을 소모했습니다");
        add(LanguageKey.STIGMA_CONSUME.failedKey(), "Failed to consume stigma", "낙인을 소모하지 못했습니다");
        add(LanguageKey.STIGMA_DISABLE.successKey(), "Disabled stigma", "낙인을 비활성화했습니다");
        add(LanguageKey.STIGMA_ENABLE.successKey(), "Enabled stigma", "낙인을 활성화했습니다");

        add(LanguageKey.LOCK_HEALTH_LOCK.successKey("single"), "Locked %s's health by %d", "%s의 체력을 %d만큼 잠갔습니다");
        add(LanguageKey.LOCK_HEALTH_LOCK.successKey("multiple"), "Locked health for %d entities by %d", "%d개의 엔티티의 체력을 %d만큼 잠갔습니다");
        add(LanguageKey.LOCK_HEALTH_LOCK.failedKey(), "Failed to lock health", "체력을 잠그지 못했습니다");
        add(LanguageKey.LOCK_HEALTH_REMOVE.successKey("single"), "Unlocked %s's health", "%s의 체력 잠금을 해제했습니다");
        add(LanguageKey.LOCK_HEALTH_REMOVE.successKey("multiple"), "Unlocked health for %d entities", "%d개의 엔티티의 체력 잠금을 해제했습니다");
        add(LanguageKey.LOCK_HEALTH_REMOVE.failedKey(), "Failed to unlock health", "체력 잠금을 해제하지 못했습니다");

        add(LanguageKey.DYNAMIC_POST_EFFECT_ADD.successKey("single"), "Applied post effect %s to %s", "%2$s에게 포스트 이펙트 %1$s(을)를 적용했습니다");
        add(LanguageKey.DYNAMIC_POST_EFFECT_ADD.successKey("multiple"), "Applied post effect %s to %d entities", "%2$d개의 엔티티에게 포스트 이펙트 %1$s(을)를 적용했습니다");
        add(LanguageKey.DYNAMIC_POST_EFFECT_ADD.failedKey(), "Failed to apply post effect", "포스트 이펙트를 적용하지 못했습니다");
        add(LanguageKey.DYNAMIC_POST_EFFECT_CLEAR.successKey("single"), "Cleared all post effects from %s", "%s의 모든 포스트 이펙트를 제거했습니다");
        add(LanguageKey.DYNAMIC_POST_EFFECT_CLEAR.successKey("multiple"), "Cleared all post effects from %d entities", "%d개의 엔티티의 모든 포스트 이펙트를 제거했습니다");
        add(LanguageKey.DYNAMIC_POST_EFFECT_CLEAR.failedKey(), "Failed to clear post effects", "포스트 이펙트를 모두 제거하지 못했습니다");
        add(LanguageKey.DYNAMIC_POST_EFFECT_REMOVE.successKey("single"), "Removed post effect %s from %s", "%2$s의 포스트 이펙트 %1$s(을)를 제거했습니다");
        add(LanguageKey.DYNAMIC_POST_EFFECT_REMOVE.successKey("multiple"), "Removed post effect %s from %d entities", "%2$d개의 엔티티의 포스트 이펙트 %1$s(을)를 제거했습니다");
        add(LanguageKey.DYNAMIC_POST_EFFECT_REMOVE.failedKey(), "Failed to remove post effect", "포스트 이펙트를 제거하지 못했습니다");
        add(LanguageKey.DYNAMIC_POST_EFFECT_LIST.successKey(), "Active post effects for %s: %s", "%s에게 적용된 포스트 이펙트: %s");
        add(LanguageKey.DYNAMIC_POST_EFFECT_LIST.key("empty"), "%s has no active post effects", "%s에게 적용된 포스트 이펙트가 없습니다");

        add(LanguageKey.DYNAMIC_POST_EFFECT_ERROR_UNKNOWN_TYPE, "Unknown Dynamic Post Effect Type : %s");
        add(LanguageKey.DYNAMIC_POST_EFFECT_ERROR_MALFORMED_CONFIG, "Malformed Post Effect config : %s");
        add(LanguageKey.DYNAMIC_POST_EFFECT_ERROR_REPEATED_KEYS, "Repeated config key : %s");
    }
}
