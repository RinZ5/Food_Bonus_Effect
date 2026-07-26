package com.rin.food_bonus_effect.data;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record FoodModifierData(String target, boolean keepDefaultEffects,
    List<AddedEffect> addedEffects) {
    public static final Codec<FoodModifierData> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            Codec.STRING.fieldOf("target").forGetter(FoodModifierData::target),
            Codec.BOOL.optionalFieldOf("keep_default_effects", true).forGetter(
                FoodModifierData::keepDefaultEffects
            ),
            AddedEffect.CODEC.listOf().fieldOf("added_effects").forGetter(
                FoodModifierData::addedEffects
            )
        ).apply(instance, FoodModifierData::new)
    );

    public record AddedEffect(String effect, int duration, int amplifier, float probability,
        boolean showParticles) {
        public static final Codec<AddedEffect> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                Codec.STRING.fieldOf("effect").forGetter(AddedEffect::effect),
                Codec.INT.optionalFieldOf("duration", 200).forGetter(AddedEffect::duration),
                Codec.INT.optionalFieldOf("amplifier", 0).forGetter(AddedEffect::amplifier),
                Codec.FLOAT.optionalFieldOf("probability", 1.0f).forGetter(
                    AddedEffect::probability
                ),
                Codec.BOOL.optionalFieldOf("show_particles", true).forGetter(
                    AddedEffect::showParticles
                )
            ).apply(instance, AddedEffect::new)
        );
    }
}
