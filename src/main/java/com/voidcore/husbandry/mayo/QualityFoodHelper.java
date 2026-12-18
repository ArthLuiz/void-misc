package com.voidcore.husbandry.mayo;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;

public final class QualityFoodHelper {
    public static final int QUALITY_NORMAL = 0;
    public static final int QUALITY_IRON = 1;
    public static final int QUALITY_GOLD = 2;
    public static final int QUALITY_DIAMOND = 3;
    private static final ResourceLocation QUALITY_ID = ResourceLocation.parse("quality_food:quality");
    private static final TagKey<Item> EGGS = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:eggs"));

    private QualityFoodHelper() {}

    public static int tierFromHearts(int hearts) {
        if (hearts >= 9) return QUALITY_DIAMOND;
        if (hearts >= 6) return QUALITY_GOLD;
        if (hearts >= 3) return QUALITY_IRON;
        return QUALITY_NORMAL;
    }

    public static void applyQualityFromHearts(ItemStack stack, int hearts) {
        applyQualityTier(stack, tierFromHearts(hearts));
    }

    public static boolean isValidEgg(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(Items.EGG) || stack.is(EGGS)) return true;
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.endsWith("_egg");
    }

    private static DataComponentType<?> qualityComponent() {
        return BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(QUALITY_ID).orElse(null);
    }

    public static int getQualityTier(ItemStack stack) {
        if (stack.isEmpty() || !ModList.get().isLoaded("quality_food")) return QUALITY_NORMAL;
        DataComponentType<?> type = qualityComponent();
        Object quality = type == null ? null : stack.get(type);
        if (quality == null) {
            var custom = stack.get(DataComponents.CUSTOM_DATA);
            if (custom == null) return QUALITY_NORMAL;
            CompoundTag tag = custom.copyTag();
            if (tag.contains("quality_food", CompoundTag.TAG_COMPOUND)) {
                CompoundTag legacy = tag.getCompound("quality_food");
                return Math.max(0, Math.min(QUALITY_DIAMOND, legacy.getInt("quality")));
            }
            return QUALITY_NORMAL;
        }
        try {
            return (int) quality.getClass().getMethod("level").invoke(quality);
        } catch (ReflectiveOperationException ignored) {
            return QUALITY_NORMAL;
        }
    }

    public static void copyQuality(ItemStack input, ItemStack output) {
        if (input.isEmpty() || output.isEmpty() || !ModList.get().isLoaded("quality_food")) return;
        DataComponentType<?> type = qualityComponent();
        if (type == null) return;
        if (input.get(type) != null) {
            copyComponent(type, input, output);
        } else {
            applyQualityTier(output, getQualityTier(input));
        }
    }

    private static <T> void copyComponent(DataComponentType<T> type, ItemStack input, ItemStack output) {
        T quality = input.get(type);
        if (quality != null) output.set(type, quality);
    }

    public static void applyQualityTier(ItemStack stack, int tier) {
        if (stack.isEmpty() || tier <= QUALITY_NORMAL || !ModList.get().isLoaded("quality_food")) return;
        DataComponentType<?> type = qualityComponent();
        if (type == null) return;
        try {
            Class<?> qualityClass = Class.forName("de.cadentem.quality_food.core.codecs.Quality");
            Object quality = qualityClass.getMethod("getRandom", ItemStack.class, int.class)
                    .invoke(null, stack, Math.min(tier, QUALITY_DIAMOND));
            setComponent(type, stack, quality);
        } catch (ReflectiveOperationException ignored) {
            // Quality Food is optional.
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> void setComponent(DataComponentType<T> type, ItemStack stack, Object value) {
        stack.set(type, (T) value);
    }
}
