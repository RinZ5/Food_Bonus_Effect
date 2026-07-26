package com.rin.food_bonus_effect.data;

import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;

public class FoodModifierReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    public static final Map<Item, FoodModifierData> MODIFIERS = new HashMap<>();

    public FoodModifierReloadListener() {
        super(GSON, "food_modifiers");
    }

    @Override
    protected void apply(
        Map<ResourceLocation, JsonElement> object,
        ResourceManager resourceManager,
        ProfilerFiller profiler
    ) {
        MODIFIERS.clear();
        object.forEach(
            (id, json) -> FoodModifierData.CODEC.parse(JsonOps.INSTANCE, json).result().ifPresent(
                data -> {
                    ResourceLocation targetLoc = ResourceLocation.tryParse(data.target());
                    if (targetLoc == null) {
                        return;
                    }

                    if (!BuiltInRegistries.ITEM.containsKey(targetLoc)) {
                        return;
                    }

                    Item item = BuiltInRegistries.ITEM.get(targetLoc);
                    MODIFIERS.put(item, data);
                }
            )
        );
    }
}
