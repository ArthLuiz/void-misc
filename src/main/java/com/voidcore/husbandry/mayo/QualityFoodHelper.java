package com.voidcore.husbandry.mayo;

import com.voidcore.husbandry.registry.ModRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public final class QualityFoodHelper {

    public static final int QUALITY_NORMAL = 0;
    public static final int QUALITY_SILVER = 1;
    public static final int QUALITY_GOLD = 2;
    public static final int QUALITY_DIAMOND = 3;

    private QualityFoodHelper() {}

    public static boolean isValidEgg(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(Items.EGG) || stack.is(ModRegistries.LARGE_EGG.get())
                || stack.getDescriptionId().toLowerCase().contains("egg");
    }

    public static int getQualityTier(ItemStack stack) {
        if (stack.isEmpty()) return QUALITY_NORMAL;

        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTag();
            if (tag.contains("quality_food", CompoundTag.TAG_COMPOUND)) {
                CompoundTag qf = tag.getCompound("quality_food");
                if (qf.contains("quality")) return qf.getInt("quality");
                if (qf.contains("tier")) return qf.getInt("tier");
            }
            if (tag.contains("Quality")) return tag.getInt("Quality");
            if (tag.contains("quality")) return tag.getInt("quality");
        }
        return QUALITY_NORMAL;
    }

    public static void applyQualityTier(ItemStack stack, int tier) {
        if (stack.isEmpty() || tier <= QUALITY_NORMAL) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            CompoundTag qf = tag.getCompound("quality_food");
            qf.putInt("quality", tier);
            tag.put("quality_food", qf);
        });
    }

    public static ItemStack resolveMayonnaiseOutput(ItemStack eggInput) {
        int quality = getQualityTier(eggInput);
        boolean isLarge = eggInput.is(ModRegistries.LARGE_EGG.get());

        Item outItem;
        if (quality >= QUALITY_GOLD) {
            outItem = ModRegistries.GOLDEN_MAYONNAISE.get();
        } else if (isLarge) {
            outItem = ModRegistries.LARGE_MAYONNAISE.get();
        } else {
            outItem = ModRegistries.MAYONNAISE.get();
        }

        ItemStack result = new ItemStack(outItem, 1);
        if (quality > QUALITY_NORMAL) {
            applyQualityTier(result, quality);
        }
        return result;
    }
}
