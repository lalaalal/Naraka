package com.yummy.naraka.world.block.entity;

import com.yummy.naraka.core.component.NarakaDataComponentTypes;
import com.yummy.naraka.tags.NarakaItemTags;
import com.yummy.naraka.util.NarakaItemUtils;
import com.yummy.naraka.world.block.NarakaBlocks;
import com.yummy.naraka.world.item.NarakaItems;
import com.yummy.naraka.world.item.SoulType;
import com.yummy.naraka.world.item.equipment.trim.NarakaTrimPatterns;
import com.yummy.naraka.world.item.equipmentset.EquipmentSetHelper;
import com.yummy.naraka.world.item.reinforcement.NarakaReinforcementEffects;
import com.yummy.naraka.world.item.reinforcement.Reinforcement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Objects;
import java.util.Optional;

public class SoulSmithingBlockEntity extends ForgingBlockEntity {
    public static final int COOLDOWN = 40;

    private final SoulStabilizerBlockEntity soulStabilizer;
    private boolean isStabilizerAttached;
    private ItemStack templateItem = ItemStack.EMPTY;

    public SoulSmithingBlockEntity(BlockPos pos, BlockState state) {
        this(NarakaBlockEntityTypes.SOUL_SMITHING.get(), pos, state, 1);
    }

    protected SoulSmithingBlockEntity(BlockEntityType<? extends SoulSmithingBlockEntity> type, BlockPos pos, BlockState state, float successChance) {
        super(type, pos, state, successChance);
        soulStabilizer = new SoulStabilizerBlockEntity(pos, NarakaBlocks.SOUL_STABILIZER.get().defaultBlockState());
    }

    public boolean isStabilizerAttached() {
        return isStabilizerAttached;
    }

    public SoulType getSoulType() {
        if (isStabilizerAttached)
            return soulStabilizer.getSoulType();
        return SoulType.NONE;
    }

    public int getSouls() {
        if (isStabilizerAttached)
            return soulStabilizer.getSouls();
        return 0;
    }

    @Override
    public boolean canReinforce(ItemStack stack) {
        return stack.is(NarakaItemTags.SOUL_REINFORCEABLE) && !stack.isEmpty() && !stack.isStackable();
    }

    public boolean tryAttachSoulStabilizer(ItemStack stack) {
        if (level != null && !isStabilizerAttached && stack.is(NarakaBlocks.SOUL_STABILIZER.get().asItem())) {
            NarakaItemUtils.loadBlockEntity(stack, soulStabilizer, level.registryAccess());
            soulStabilizer.setLevel(level);
            isStabilizerAttached = true;
            setChanged();
            return true;
        }
        return false;
    }

    public void detachSoulStabilizer() {
        if (isStabilizerAttached && level != null) {
            ItemStack itemStack = new ItemStack(NarakaBlocks.SOUL_STABILIZER.get());
            NarakaItemUtils.saveBlockEntity(itemStack, soulStabilizer, level.registryAccess());
            NarakaItemUtils.summonItemEntity(level, itemStack, getBlockPos());
            soulStabilizer.clear();
            isStabilizerAttached = false;
            setChanged();
        }
    }

    public SoulStabilizerBlockEntity getSoulStabilizer() {
        return soulStabilizer;
    }

    private boolean isValidTemplate(ItemStack template) {
        return template.getItem() instanceof SmithingTemplateItem
                || template.is(NarakaItems.PURIFIED_SOUL_UPGRADE_SMITHING_TEMPLATE.get())
                || template.is(NarakaItems.HEROBRINE_SCARF.get());
    }

    public boolean tryAttachTemplate(ItemStack template) {
        if (templateItem.isEmpty() && isValidTemplate(template)) {
            this.templateItem = template.copyWithCount(1);
            setChanged();
            return true;
        }
        return false;
    }

    public void detachTemplateItem() {
        if (!templateItem.isEmpty() && level != null) {
            NarakaItemUtils.summonItemEntity(level, templateItem, getBlockPos());
            templateItem = ItemStack.EMPTY;
            setChanged();
        }
    }

    public ItemStack getTemplateItem() {
        return templateItem;
    }

    @Override
    public void dropItems() {
        super.dropItems();
        detachSoulStabilizer();
        detachTemplateItem();
    }

    private boolean reinforceSword(Level level, SoulType soulType, int requiredSoul, Player player) {
        if (!forgingItem.is(NarakaItems.PURIFIED_SOUL_SWORD.get()))
            return false;
        Item swordItem = NarakaItems.getSoulSwordOf(soulType);
        if (swordItem == null)
            return false;
        forgingItem = new ItemStack(swordItem);
        forgingItem.set(NarakaDataComponentTypes.EQUIPMENT_SET_GROUP.get(), EquipmentSetHelper.createChallengerSet(soulType));
        if (!player.hasInfiniteMaterials())
            soulStabilizer.consumeSoul(requiredSoul);
        cooldownTick = COOLDOWN;
        level.playSound(null, getBlockPos(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS);

        setChanged();
        return true;
    }

    private boolean toggleScarf(Level level) {
        Equippable equippable = forgingItem.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.slot() == EquipmentSlot.CHEST) {
            if (forgingItem.has(NarakaDataComponentTypes.HEROBRINE_SCARF.get())) {
                forgingItem.remove(NarakaDataComponentTypes.HEROBRINE_SCARF.get());
                forgingItem.remove(DataComponents.GLIDER);
            } else {
                forgingItem.set(NarakaDataComponentTypes.HEROBRINE_SCARF.get(), Unit.INSTANCE);
                forgingItem.set(DataComponents.GLIDER, Unit.INSTANCE);
            }
            level.playSound(null, getBlockPos(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS);
            cooldownTick = COOLDOWN;
            setChanged();
            return true;
        }
        return false;
    }

    private boolean hasSameMaterialAndPattern(ArmorTrim compare) {
        ArmorTrim armorTrim = forgingItem.get(DataComponents.TRIM);
        return Objects.equals(armorTrim, compare);
    }

    private boolean reinforceArmor(Level level, SoulType soulType, int requiredSoul, Player player) {
        if (!forgingItem.is(NarakaItemTags.PURIFIED_SOUL_ARMOR))
            return false;

        Optional<Holder<TrimMaterial>> material = Optional.ofNullable(soulType.getItem().getDefaultInstance().get(DataComponents.PROVIDES_TRIM_MATERIAL));
        Optional<Holder.Reference<TrimPattern>> pattern = NarakaTrimPatterns.fromItem(level.registryAccess(), templateItem);
        if (material.isPresent() && pattern.isPresent()) {
            ArmorTrim armorTrim = new ArmorTrim(material.get(), pattern.get());
            if (hasSameMaterialAndPattern(armorTrim))
                return false;
            forgingItem.set(DataComponents.TRIM, armorTrim);
        }

        if (soulType == SoulType.GOD_BLOOD) {
            forgingItem.set(NarakaDataComponentTypes.BLESSED.get(), true);
            forgingItem.set(NarakaDataComponentTypes.EQUIPMENT_SET_GROUP.get(), EquipmentSetHelper.createBlessedSet());
            forgingItem.set(DataComponents.RARITY, Rarity.EPIC);
        } else if (forgingItem.getRarity() != Rarity.EPIC) {
            forgingItem.set(NarakaDataComponentTypes.EQUIPMENT_SET_GROUP.get(), EquipmentSetHelper.createChallengerSet(soulType));
            forgingItem.set(DataComponents.RARITY, Rarity.RARE);
        }
        forgingItem.set(NarakaDataComponentTypes.SOUL.get(), soulType);
        forgingItem.set(DataComponents.ENCHANTABLE, new Enchantable(9));

        if (!player.hasInfiniteMaterials())
            soulStabilizer.consumeSoul(requiredSoul);
        while (Reinforcement.canReinforce(forgingItem))
            Reinforcement.increase(forgingItem, NarakaReinforcementEffects.byItem(forgingItem));

        level.playSound(null, getBlockPos(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS);
        cooldownTick = COOLDOWN;

        setChanged();
        return true;
    }

    private int getRequiredSoul() {
        if (templateItem.is(NarakaItems.HEROBRINE_SCARF.get()))
            return 0;
        return SoulStabilizerBlockEntity.getConsume();
    }

    @Override
    public boolean tryReinforce(Player player) {
        if (level == null || level.isClientSide())
            return false;
        int requiredSoul = getRequiredSoul();
        if (forgingItem.is(NarakaItemTags.SOUL_REINFORCEABLE)
                && !templateItem.isEmpty()
                && cooldownTick <= 0
                && isStabilizerAttached && soulStabilizer.getSouls() >= requiredSoul) {
            SoulType soulType = soulStabilizer.getSoulType();

            if (templateItem.is(NarakaItems.PURIFIED_SOUL_UPGRADE_SMITHING_TEMPLATE.get()))
                return reinforceSword(level, soulType, requiredSoul, player);
            if (templateItem.is(NarakaItems.HEROBRINE_SCARF.get()))
                return toggleScarf(level);

            return reinforceArmor(level, soulType, requiredSoul, player);
        }
        return false;
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider provider) {
        CompoundTag tag = super.getUpdateTag(provider);
        tag.putBoolean("IsStabilizerAttached", isStabilizerAttached);
        if (isStabilizerAttached) {
            tag.merge(soulStabilizer.getUpdateTag(provider));
            if (level != null)
                soulStabilizer.setLevel(level);
        }
        if (!templateItem.isEmpty())
            tag.store("TemplateItem", ItemStack.CODEC, templateItem);
        return tag;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("IsStabilizerAttached", isStabilizerAttached);
        if (isStabilizerAttached)
            soulStabilizer.saveAdditional(output);
        if (!templateItem.isEmpty())
            output.store("TemplateItem", ItemStack.CODEC, templateItem);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        isStabilizerAttached = input.getBooleanOr("IsStabilizerAttached", false);
        if (isStabilizerAttached) {
            soulStabilizer.loadAdditional(input);
            if (level != null)
                soulStabilizer.setLevel(level);
        }
        input.read("TemplateItem", ItemStack.CODEC)
                .ifPresent(item -> templateItem = item);
    }
}
