package com.voidcore.husbandry.block.entity;

import com.voidcore.husbandry.block.AutoTapperBlock;
import com.voidcore.husbandry.registry.ModFluids;
import com.voidcore.husbandry.registry.ModRegistries;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.utils.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class AutoTapperBlockEntity extends BlockEntity {
    private static final int TICKS_PER_PRODUCTION_STEP = 200;
    private static final int CAPACITY = 10_000;
    private static final String TANK_TAG = "Tank";

    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    };
    private int productionTicks;

    public AutoTapperBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.AUTO_TAPPER_BLOCK_ENTITY.get(), pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                ModRegistries.AUTO_TAPPER_BLOCK_ENTITY.get(), (be, side) -> be.tank);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutoTapperBlockEntity be) {
        if (level.isClientSide) return;

        BlockPos logPos = pos.relative(state.getValue(AutoTapperBlock.FACING).getOpposite());
        BlockState logState = level.getBlockState(logPos);
        Utils.Duo<Integer, ?> recipe = ArtisanDataMaps.getTapper(logState);
        var outputFluid = getOutputFluid(BuiltInRegistries.BLOCK.getKey(logState.getBlock()));
        boolean invalid = recipe == null || outputFluid == null || hasOtherTapper(level, logPos, pos);

        if (!invalid && be.tank.getFluidAmount() < CAPACITY) {
            FluidStack stored = be.tank.getFluid();
            if (stored.isEmpty() || stored.is(outputFluid)) {
                be.productionTicks++;
                if (be.productionTicks >= TICKS_PER_PRODUCTION_STEP) {
                    int hours = Math.max(1, recipe.first());
                    int productionPerStep = Math.max(1, Math.round(10.0f / (hours / 24.0f)));
                    be.tank.fill(new FluidStack(outputFluid, productionPerStep), IFluidHandler.FluidAction.EXECUTE);
                    be.productionTicks = 0;
                }
            } else {
                be.productionTicks = 0;
            }
        } else {
            be.productionTicks = 0;
        }

        BlockState current = level.getBlockState(pos);
        if (current.getValue(AutoTapperBlock.ERROR) != invalid || current.getValue(AutoTapperBlock.ACTIVE)) {
            level.setBlock(pos, current.setValue(AutoTapperBlock.ERROR, invalid)
                    .setValue(AutoTapperBlock.ACTIVE, false), 3);
        }
    }

    private static Fluid getOutputFluid(ResourceLocation logId) {
        String id = logId.toString();
        if (id.equals("minecraft:spruce_log") || id.equals("meadow:pine_log") || id.equals("windswept:pine_log")) {
            return ModFluids.PINE_TAR.get();
        }
        if (id.equals("minecraft:oak_log") || id.equals("minecraft:dark_oak_log")
                || id.equals("mysticaloaktree:wise_oak")) {
            return ModFluids.OAK_RESIN.get();
        }
        if (id.equals("autumnity:maple_log")) return ModFluids.MAPLE_SYRUP.get();
        if (id.equals("minecraft:acacia_log")) return ModFluids.SAP.get();
        if (id.equals("cluttered:willow_log")) return ModFluids.MYSTIC_SYRUP.get();
        return null;
    }

    private static boolean hasOtherTapper(Level level, BlockPos logPos, BlockPos ownPos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = logPos.relative(direction);
            if (neighbor.equals(ownPos)) continue;
            String id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(neighbor).getBlock()).toString();
            if (id.equals("artisan_machines:tapper") || id.equals("society:tapper")
                    || id.equals("society:auto_tapper") || id.equals("voidhusbandry:auto_tapper")) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(TANK_TAG, tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("ProductionTicks", productionTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TANK_TAG)) tank.readFromNBT(registries, tag.getCompound(TANK_TAG));
        productionTicks = Math.max(0, tag.getInt("ProductionTicks"));
    }
}
