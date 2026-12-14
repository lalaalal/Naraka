package com.yummy.naraka.util;

import com.mojang.serialization.Codec;
import net.minecraft.Util;
import org.joml.Vector2f;
import org.joml.Vector2fc;

import java.util.List;

public class NarakaExtraCodecs {
    public static final Codec<Vector2fc> VECTOR2F = Codec.FLOAT
            .listOf()
            .comapFlatMap(
                    list -> Util.fixedSize(list, 3).map(listx -> new Vector2f(listx.getFirst(), listx.get(1))),
                    vector2f -> List.of(vector2f.x(), vector2f.y())
            );
}
