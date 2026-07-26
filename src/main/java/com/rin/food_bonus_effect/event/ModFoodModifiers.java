package com.rin.food_bonus_effect.event;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

@EventBusSubscriber
public class ModFoodModifiers {

    private static final Map<Item, Consumer<FoodProperties.Builder>> FOOD_MODIFIERS = new HashMap<>();

    static {
        FOOD_MODIFIERS.put(
            Items.APPLE,
            builder -> builder.effect(
                () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0),
                1.0f
            )
        );
    }

    @SubscribeEvent
    public static void modifyComponents(ModifyDefaultComponentsEvent event) {
        FOOD_MODIFIERS.forEach((item, modifier) -> {
            FoodProperties originalFood = item.components().get(DataComponents.FOOD);

            if (originalFood == null) {
                return;
            }

            FoodProperties.Builder newFoodBuilder = new FoodProperties.Builder().nutrition(
                originalFood.nutrition()
            ).saturationModifier(originalFood.saturation());

            if (originalFood.canAlwaysEat()) {
                newFoodBuilder.alwaysEdible();
            }

            if (originalFood.eatSeconds() <= 0.8F) {
                newFoodBuilder.fast();
            }

            originalFood.usingConvertsTo().ifPresent(
                stack -> newFoodBuilder.usingConvertsTo(stack.getItem())
            );

            originalFood.effects().forEach(
                effect -> newFoodBuilder.effect(() -> effect.effect(), effect.probability())
            );

            modifier.accept(newFoodBuilder);

            event.modify(item, patch -> patch.set(DataComponents.FOOD, newFoodBuilder.build()));
        });
    }
}
