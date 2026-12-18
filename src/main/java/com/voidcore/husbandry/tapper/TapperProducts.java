package com.voidcore.husbandry.tapper;

import com.voidcore.husbandry.registry.ModFluids;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

public final class TapperProducts {
    public record Entry(String logId, int days, Supplier<? extends Fluid> fluid) {
        public ResourceLocation logKey() {
            return ResourceLocation.parse(logId);
        }

        // Society's auto tapper runs every 200 ticks and rounds 10 / recipe days.
        public int amountPerOperation() {
            return (int) Math.round(10.0 / days);
        }
    }

    public static final List<Entry> ENTRIES = List.of(
            new Entry("minecraft:spruce_log", 5, ModFluids.PINE_TAR),
            new Entry("meadow:pine_log", 5, ModFluids.PINE_TAR),
            new Entry("windswept:pine_log", 5, ModFluids.PINE_TAR),
            new Entry("minecraft:oak_log", 5, ModFluids.OAK_RESIN),
            new Entry("minecraft:dark_oak_log", 5, ModFluids.OAK_RESIN),
            new Entry("autumnity:maple_log", 4, ModFluids.MAPLE_SYRUP),
            new Entry("minecraft:acacia_log", 1, ModFluids.SAP),
            new Entry("mysticaloaktree:wise_oak", 2, ModFluids.OAK_RESIN),
            new Entry("minecraft:pale_oak_log", 2, ModFluids.OAK_RESIN),
            new Entry("cluttered:willow_log", 7, ModFluids.MYSTIC_SYRUP)
    );

    private static final Map<ResourceLocation, Entry> BY_LOG = ENTRIES.stream()
            .collect(Collectors.toUnmodifiableMap(Entry::logKey, entry -> entry));

    public static Entry forLog(BlockState state) {
        return BY_LOG.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    private TapperProducts() {}
}
