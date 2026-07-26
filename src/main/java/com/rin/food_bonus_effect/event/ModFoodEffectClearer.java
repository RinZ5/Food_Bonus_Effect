package com.rin.food_bonus_effect.event;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

@EventBusSubscriber
public class ModFoodEffectClearer {

    public static final Map<Item, List<Holder<MobEffect>>> EFFECT_CLEARERS = new HashMap<>();

    static {
        EFFECT_CLEARERS.put(Items.APPLE, List.of(MobEffects.HUNGER));
    }

    @SubscribeEvent
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
        Item item = event.getItem().getItem();

        if (EFFECT_CLEARERS.containsKey(item)) {
            LivingEntity entity = event.getEntity();

            if (entity.level().isClientSide()) {
                return;
            }

            for (Holder<MobEffect> effect : EFFECT_CLEARERS.get(item)) {
                entity.removeEffect(effect);
            }
        }
    }
}
