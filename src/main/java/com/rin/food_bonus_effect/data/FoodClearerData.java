package com.rin.food_bonus_effect.data;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record FoodClearerData(String target, List<String> clears) {
    public static final Codec<FoodClearerData> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            Codec.STRING.fieldOf("target").forGetter(FoodClearerData::target),
            Codec.STRING.listOf().fieldOf("clears").forGetter(FoodClearerData::clears)
        ).apply(instance, FoodClearerData::new)
    );
}
