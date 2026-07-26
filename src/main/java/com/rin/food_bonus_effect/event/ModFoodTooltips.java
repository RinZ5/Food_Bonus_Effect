package com.rin.food_bonus_effect.event;

import java.util.ArrayList;
import java.util.List;

import com.rin.food_bonus_effect.data.FoodClearerReloadListener;
import com.rin.food_bonus_effect.data.FoodModifierData;
import com.rin.food_bonus_effect.data.FoodModifierReloadListener;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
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

        appendAddedEffectsTooltip(item, event);
        appendClearedEffectsTooltip(item, event);
    }

    private static void appendAddedEffectsTooltip(Item item, ItemTooltipEvent event) {
        if (!FoodModifierReloadListener.MODIFIERS.containsKey(item))
            return;

        FoodModifierData data = FoodModifierReloadListener.MODIFIERS.get(item);
        List<MobEffectInstance> effects = new ArrayList<>();

        for (FoodModifierData.AddedEffect added : data.addedEffects()) {
            ResourceLocation effectLoc = ResourceLocation.tryParse(added.effect());
            if (effectLoc == null)
                continue;

            BuiltInRegistries.MOB_EFFECT.getHolder(effectLoc).ifPresent(
                effectHolder -> effects.add(
                    new MobEffectInstance(
                        effectHolder, added.duration(), added.amplifier(), false,
                        added.showParticles()
                    )
                )
            );
        }

        if (!effects.isEmpty()) {
            PotionContents.addPotionTooltip(
                effects,
                event.getToolTip()::add,
                1.0F,
                event.getContext().tickRate()
            );
        }
    }

    private static void appendClearedEffectsTooltip(Item item, ItemTooltipEvent event) {
        if (!FoodClearerReloadListener.CLEARERS.containsKey(item))
            return;

        List<Holder<MobEffect>> effectToClear = FoodClearerReloadListener.CLEARERS.get(item);

        for (Holder<MobEffect> effect : effectToClear) {
            String localizedName = I18n.get(effect.value().getDescriptionId());
            MutableComponent effectName = Component.literal(localizedName.toLowerCase());

            MutableComponent tooltipText = Component.literal("Clears ").append(
                effectName
            ).withStyle(ChatFormatting.YELLOW);

            event.getToolTip().add(tooltipText);
        }
    }
}
