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
    public static final int QUALITY_IRON = 1;
    public static final int QUALITY_GOLD = 2;
    public static final int QUALITY_DIAMOND = 3;

    private QualityFoodHelper() {}

    public static int tierFromHearts(int hearts) {
        if (hearts >= 9) return QUALITY_DIAMOND;
        if (hearts >= 6) return QUALITY_GOLD;
        if (hearts >= 3) return QUALITY_IRON;
        return QUALITY_NORMAL;
    }

    public static void applyQualityFromHearts(ItemStack stack, int hearts) {
        int tier = tierFromHearts(hearts);
        if (tier > QUALITY_NORMAL) {
            applyQualityTier(stack, tier);
        }
    }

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

        try {
            for (var typed : stack.getComponents()) {
                String compName = typed.type().toString().toLowerCase();
                if (compName.contains("quality")) {
                    Object val = typed.value();
                    int tier = extractTierFromObject(val);
                    if (tier > QUALITY_NORMAL) {
                        return tier;
                    }
                }
            }
        } catch (Exception ignored) {
        }

        return QUALITY_NORMAL;
    }

    private static int extractTierFromObject(Object obj) {
        if (obj == null) return QUALITY_NORMAL;
        if (obj instanceof Integer i) return i;
        if (obj instanceof Enum<?> e) {
            String name = e.name().toLowerCase();
            if (name.contains("diamond") || name.contains("iridium")) return QUALITY_DIAMOND;
            if (name.contains("gold")) return QUALITY_GOLD;
            if (name.contains("iron") || name.contains("silver")) return QUALITY_IRON;
            return QUALITY_NORMAL;
        }
        try {
            for (var method : obj.getClass().getMethods()) {
                if (method.getParameterCount() == 0) {
                    String mName = method.getName().toLowerCase();
                    if (mName.equals("quality") || mName.equals("getquality") || mName.equals("tier") || mName.equals("gettiertype") || mName.equals("type")) {
                        Object res = method.invoke(obj);
                        int tier = extractTierFromObject(res);
                        if (tier > QUALITY_NORMAL) return tier;
                    }
                }
            }
        } catch (Exception ignored) {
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

        try {
            for (var typed : stack.getComponents()) {
                String compName = typed.type().toString().toLowerCase();
                if (compName.contains("quality")) {
                    Object val = typed.value();
                    if (val != null) {
                        Class<?> cls = val.getClass();
                        if (cls.isRecord()) {
                            var components = cls.getRecordComponents();
                            Object[] args = new Object[components.length];
                            Class<?>[] argTypes = new Class<?>[components.length];
                            for (int i = 0; i < components.length; i++) {
                                argTypes[i] = components[i].getType();
                                Object curVal = components[i].getAccessor().invoke(val);
                                String cName = components[i].getName().toLowerCase();
                                if (cName.contains("quality") || cName.contains("tier")) {
                                    if (argTypes[i] == int.class || argTypes[i] == Integer.class) {
                                        args[i] = tier;
                                    } else if (argTypes[i].isEnum()) {
                                        args[i] = mapTierToEnum(argTypes[i], tier, curVal);
                                    } else {
                                        args[i] = curVal;
                                    }
                                } else {
                                    args[i] = curVal;
                                }
                            }
                            Object updated = cls.getConstructor(argTypes).newInstance(args);
                            @SuppressWarnings("unchecked")
                            net.minecraft.core.component.DataComponentType<Object> rawType =
                                    (net.minecraft.core.component.DataComponentType<Object>) typed.type();
                            stack.set(rawType, updated);
                            break;
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static Object mapTierToEnum(Class<?> enumClass, int tier, Object fallback) {
        Object[] constants = enumClass.getEnumConstants();
        if (constants == null || constants.length == 0) return fallback;
        String target = switch (tier) {
            case QUALITY_DIAMOND -> "diamond";
            case QUALITY_GOLD -> "gold";
            case QUALITY_IRON -> "iron";
            default -> "none";
        };
        for (Object c : constants) {
            String n = c.toString().toLowerCase();
            if (n.contains(target) || (tier == QUALITY_DIAMOND && n.contains("iridium"))) {
                return c;
            }
        }
        return fallback;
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
