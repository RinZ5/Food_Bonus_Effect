package com.rin.food_bonus_effect.event;

import com.rin.food_bonus_effect.data.FoodClearerReloadListener;
import com.rin.food_bonus_effect.data.FoodModifierData;
import com.rin.food_bonus_effect.data.FoodModifierReloadListener;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

import java.util.List;

@EventBusSubscriber
public class ModFoodEvents {

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new FoodModifierReloadListener());
        event.addListener(new FoodClearerReloadListener());
    }

    @SubscribeEvent
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide())
            return;

        Item item = event.getItem().getItem();
        LivingEntity entity = event.getEntity();

        applyCustomFoodEffects(item, entity);
        clearCustomFoodEffects(item, entity);
    }

    private static void applyCustomFoodEffects(Item item, LivingEntity entity) {
        if (!FoodModifierReloadListener.MODIFIERS.containsKey(item))
            return;

        FoodModifierData data = FoodModifierReloadListener.MODIFIERS.get(item);

        for (FoodModifierData.AddedEffect added : data.addedEffects()) {
            if (entity.getRandom().nextFloat() >= added.probability())
                continue;

            ResourceLocation effectLoc = ResourceLocation.tryParse(added.effect());
            if (effectLoc == null)
                continue;

            BuiltInRegistries.MOB_EFFECT.getHolder(effectLoc).ifPresent(
                effectHolder -> entity.addEffect(
                    new MobEffectInstance(
                        effectHolder, added.duration(), added.amplifier(), false,
                        added.showParticles()
                    )
                )
            );
        }
    }

    private static void clearCustomFoodEffects(Item item, LivingEntity entity) {
        if (!FoodClearerReloadListener.CLEARERS.containsKey(item))
            return;

        List<Holder<MobEffect>> effectsToClear = FoodClearerReloadListener.CLEARERS.get(item);
        for (Holder<MobEffect> effect : effectsToClear) {
            entity.removeEffect(effect);
        }
    }
}
