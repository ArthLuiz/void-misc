package com.voidcore.husbandry.client;

import com.voidcore.husbandry.VoidHusbandryMod;
import com.voidcore.husbandry.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

@EventBusSubscriber(modid = VoidHusbandryMod.MOD_ID, value = Dist.CLIENT)
public final class ClientTooltips {

    private ClientTooltips() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        Item item = stack.getItem();
        String tooltipKey = getUtilityTooltipKey(item);
        if (tooltipKey == null) return;

        List<Component> lines = event.getToolTip();
        lines.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
    }

    private static String getUtilityTooltipKey(Item item) {
        if (item == ModRegistries.ANIMAL_FEED.get()) return "tooltip.voidhusbandry.animal_feed";
        if (item == ModRegistries.CANDIED_ANIMAL_FEED.get()) return "tooltip.voidhusbandry.candied_animal_feed";
        if (item == ModRegistries.MANA_FEED.get()) return "tooltip.voidhusbandry.mana_feed";
        if (item == ModRegistries.MILK_PAIL.get()) return "tooltip.voidhusbandry.milk_pail";
        if (item == ModRegistries.MAGIC_SHEARS.get()) return "tooltip.voidhusbandry.magic_shears";
        if (item == ModRegistries.MOOD_SCANNER.get()) return "tooltip.voidhusbandry.mood_scanner";
        if (item == ModRegistries.FRIENDSHIP_NECKLACE.get()) return "tooltip.voidhusbandry.friendship_necklace";
        if (item == ModRegistries.ANIMAL_CRACKER.get()) return "tooltip.voidhusbandry.animal_cracker";
        if (item == ModRegistries.FEED_TROUGH_ITEM.get()) return "tooltip.voidhusbandry.feed_trough";
        if (item == ModRegistries.TAPPER_ITEM.get()) return "tooltip.voidhusbandry.tapper";
        if (item == ModRegistries.AUTO_TAPPER_ITEM.get()) return "tooltip.voidhusbandry.auto_tapper";
        return null;
    }
}
