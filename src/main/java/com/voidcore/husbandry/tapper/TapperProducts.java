package com.voidcore.husbandry.tapper;

import com.voidcore.husbandry.registry.ModFluids;
import com.voidcore.husbandry.registry.ModRegistries;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

public final class TapperProducts {
    public record Entry(String logId, int hours, int bottles,
                        Supplier<? extends Fluid> fluid, Supplier<? extends Item> item) {
        public ResourceLocation logKey() {
            return ResourceLocation.parse(logId);
        }
    }

    public static final List<Entry> ENTRIES = List.of(
            new Entry("minecraft:spruce_log", 120, 1, ModFluids.PINE_TAR, ModRegistries.PINE_TAR),
            new Entry("meadow:pine_log", 120, 1, ModFluids.PINE_TAR, ModRegistries.PINE_TAR),
            new Entry("windswept:pine_log", 120, 1, ModFluids.PINE_TAR, ModRegistries.PINE_TAR),
            new Entry("minecraft:oak_log", 120, 1, ModFluids.OAK_RESIN, ModRegistries.OAK_RESIN),
            new Entry("minecraft:dark_oak_log", 120, 1, ModFluids.OAK_RESIN, ModRegistries.OAK_RESIN),
            new Entry("autumnity:maple_log", 96, 1, ModFluids.MAPLE_SYRUP, ModRegistries.MAPLE_SYRUP),
            new Entry("minecraft:acacia_log", 24, 4, ModFluids.SAP, ModRegistries.SAP),
            new Entry("cluttered:willow_log", 168, 1, ModFluids.MYSTIC_SYRUP, ModRegistries.MYSTIC_SYRUP)
    );

    private static final Map<ResourceLocation, Entry> BY_LOG = ENTRIES.stream()
            .collect(Collectors.toUnmodifiableMap(Entry::logKey, entry -> entry));

    public static Entry forLog(BlockState state) {
        return BY_LOG.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    private TapperProducts() {}
}
