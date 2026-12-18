package com.voidcore.husbandry.mayo;

import com.wdiscute.artisan.event.MachineEvent;
import com.wdiscute.artisan.machines.MayonnaiseMachineBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public final class MayonnaiseQualityHandler {
    private static final TagKey<Item> MAYONNAISES = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath("voidhusbandry", "mayonnaises"));

    private MayonnaiseQualityHandler() {}

    public static void onHarvest(MachineEvent.HarvestResults event) {
        if (!(event.machine instanceof MayonnaiseMachineBlockEntity machine)
                || machine.getLevel() == null || machine.getLevel().isClientSide
                || !ModList.get().isLoaded("quality_food")) return;

        ItemStack source = ItemStack.EMPTY;
        int lowestTier = Integer.MAX_VALUE;
        for (var stored : machine.getItems()) {
            ItemStack input = stored.toStack();
            if (!QualityFoodHelper.isValidEgg(input)) continue;
            int tier = QualityFoodHelper.getQualityTier(input);
            if (tier < lowestTier) {
                lowestTier = tier;
                source = input;
            }
        }
        if (source.isEmpty() || lowestTier <= QualityFoodHelper.QUALITY_NORMAL) return;

        for (ItemStack output : event.results) {
            if (output.is(MAYONNAISES)) QualityFoodHelper.copyQuality(source, output);
        }
    }
}
