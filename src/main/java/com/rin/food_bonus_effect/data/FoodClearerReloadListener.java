package com.rin.food_bonus_effect.data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;

public class FoodClearerReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    public static final Map<Item, List<Holder<MobEffect>>> CLEARERS = new HashMap<>();

    public FoodClearerReloadListener() {
        super(GSON, "food_clearers");
    }

    @Override
    protected void apply(
        Map<ResourceLocation, JsonElement> object,
        ResourceManager resourceManager,
        ProfilerFiller profiler
    ) {
        CLEARERS.clear();
        object.forEach(
            (id, json) -> FoodClearerData.CODEC.parse(JsonOps.INSTANCE, json).result().ifPresent(
                data -> {
                    ResourceLocation targetLoc = ResourceLocation.tryParse(data.target());
                    if (targetLoc == null) {
                        return;
                    }

                    if (!BuiltInRegistries.ITEM.containsKey(targetLoc)) {
                        return;
                    }

                    Item item = BuiltInRegistries.ITEM.get(targetLoc);
                    List<Holder<MobEffect>> effects = new ArrayList<>();
                    for (String effectStr : data.clears()) {
                        ResourceLocation effectLoc = ResourceLocation.tryParse(effectStr);
                        if (effectLoc == null) {
                            return;
                        }
                        BuiltInRegistries.MOB_EFFECT.getHolder(effectLoc).ifPresent(effects::add);
                    }
                    CLEARERS.put(item, effects);
                }
            )
        );
    }
}
