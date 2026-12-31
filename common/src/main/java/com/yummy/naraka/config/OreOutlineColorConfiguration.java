package com.yummy.naraka.config;

import com.yummy.naraka.util.Color;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class OreOutlineColorConfiguration extends DynamicConfiguration<Color> {
    public static final Color DEFAULT_COLOR = Color.of(0xaaaaaaaa);

    private final Map<TagKey<Block>, Color> tagMappings = new HashMap<>();
    private final Map<ResourceKey<Block>, Color> blockMappings = new HashMap<>();
    private Color defaultColor = DEFAULT_COLOR;

    public OreOutlineColorConfiguration() {
        super("naraka-ore-outline-color", JsonConfigFile::new);
        addDefaultValue("default_color", DEFAULT_COLOR);
        addDefaultValue("#minecraft:redstone_ores", Color.of(0xffff0000));
        addDefaultValue("#minecraft:copper_ores", Color.of(0xffff8000));
        addDefaultValue("#minecraft:gold_ores", Color.of(0xffffff00));
        addDefaultValue("#minecraft:emerald_ores", Color.of(0xff00ff00));
        addDefaultValue("#minecraft:diamond_ores", Color.of(0xff00ffff));
        addDefaultValue("#minecraft:lapis_ores", Color.of(0xff0000ff));
        addDefaultValue("#naraka:amethyst_ores", Color.of(0xff8000ff));
        addDefaultValue("#naraka:nectarium_ores", Color.of(0xffff00ff));
        addDefaultValue("#minecraft:iron_ores", Color.of(0xffffffff));
        addDefaultValue("minecraft:ancient_debris", Color.of(0xff644740));
    }

    @Override
    protected ConfigValue<Color> createDefaultValue(String key) {
        return new ConfigValue<>(key, DEFAULT_COLOR);
    }

    @Override
    public void loadValues(Collection<ConfigValue<Color>> configValues) {
        super.loadValues(configValues);
        loadMappings();
    }

    @Override
    protected void internalLoadValues() throws IOException {
        super.internalLoadValues();
        loadMappings();
    }

    private void loadMappings() {
        tagMappings.clear();
        blockMappings.clear();
        for (ConfigValue<Color> configValue : configurations) {
            String key = configValue.getKey();
            if (key.equals("default_color")) {
                defaultColor = configValue.getValue();
            } else if (key.startsWith("#")) {
                TagKey<Block> tag = TagKey.create(Registries.BLOCK, Identifier.parse(key.substring(1)));
                tagMappings.put(tag, configValue.getValue());
            } else {
                ResourceKey<Block> block = ResourceKey.create(Registries.BLOCK, Identifier.parse(key));
                blockMappings.put(block, configValue.getValue());
            }
        }
    }

    public Color getColor(BlockState blockState) {
        for (ResourceKey<Block> blockKey : blockMappings.keySet()) {
            if (blockState.is(blockKey))
                return blockMappings.get(blockKey);
        }
        for (TagKey<Block> tagKey : tagMappings.keySet()) {
            if (blockState.is(tagKey))
                return tagMappings.get(tagKey);
        }
        return defaultColor;
    }
}
