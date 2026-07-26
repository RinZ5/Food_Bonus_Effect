package com.rin.food_bonus_effect.event;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = "food_bonus_effect", value = Dist.CLIENT)
public class ModFoodTooltips {

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack itemStack = event.getItemStack();
        Item item = itemStack.getItem();

        FoodProperties food = itemStack.get(DataComponents.FOOD);

        if (food == null) {
            return;
        }

        if (food.effects().isEmpty()) {
            return;
        }

        List<MobEffectInstance> effects = food.effects().stream().map(
            FoodProperties.PossibleEffect::effect
        ).toList();

        PotionContents.addPotionTooltip(
            effects,
            event.getToolTip()::add,
            1.0F,
            event.getContext().tickRate()
        );

        if (!ModFoodEffectClearer.EFFECT_CLEARERS.containsKey(item)) {
            return;
        }

        List<Holder<MobEffect>> effectToClear = ModFoodEffectClearer.EFFECT_CLEARERS.get(item);

        for (Holder<MobEffect> effect : effectToClear) {
            String localizedName = I18n.get(effect.value().getDescriptionId());
            MutableComponent effectName = Component.literal(localizedName.toLowerCase());

            MutableComponent tooltipText = Component.literal("Clears ").append(
                effectName
            ).withStyle(ChatFormatting.YELLOW);

            event.getToolTip().add(1, tooltipText);
        }
    }

}
