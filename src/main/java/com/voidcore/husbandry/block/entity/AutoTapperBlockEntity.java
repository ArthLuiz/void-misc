package com.voidcore.husbandry.block.entity;

import com.voidcore.husbandry.block.AutoTapperBlock;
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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.minecraft.world.level.material.Fluids;

import java.util.Map;

public final class AutoTapperBlockEntity extends BlockEntity {
    public static final int CAPACITY = 10_000;
    private static final Map<String, String> FLUIDS = Map.ofEntries(
            Map.entry("minecraft:spruce_log", "society:pine_tar"),
            Map.entry("meadow:pine_log", "society:pine_tar"),
            Map.entry("windswept:pine_log", "society:pine_tar"),
            Map.entry("minecraft:oak_log", "society:oak_resin"),
            Map.entry("minecraft:dark_oak_log", "society:oak_resin"),
            Map.entry("mysticaloaktree:wise_oak", "society:oak_resin"),
            Map.entry("autumnity:maple_log", "society:maple_syrup"),
            Map.entry("minecraft:acacia_log", "create_central_kitchen:sap"),
            Map.entry("cluttered:willow_log", "society:mystic_syrup")
    );

    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    };

    public AutoTapperBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.AUTO_TAPPER_BLOCK_ENTITY.get(), pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                ModRegistries.AUTO_TAPPER_BLOCK_ENTITY.get(), (be, side) -> be.tank);
    }

    public FluidTank getFluidTank() {
        return tank;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutoTapperBlockEntity be) {
        if (level.isClientSide || level.getGameTime() % 200 != 0) return;

        BlockPos logPos = pos.relative(state.getValue(AutoTapperBlock.FACING).getOpposite());
        BlockState logState = level.getBlockState(logPos);
        Utils.Duo<Integer, ?> recipe = ArtisanDataMaps.getTapper(logState);
        String fluidId = FLUIDS.get(BuiltInRegistries.BLOCK.getKey(logState.getBlock()).toString());
        boolean blocked = hasOtherTapper(level, logPos, pos);
        var fluid = fluidId == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.get(ResourceLocation.parse(fluidId));
        boolean invalid = recipe == null || blocked || fluid == Fluids.EMPTY;

        if (!invalid) {
            int days = Math.max(1, (int) Math.ceil(recipe.first() / 24.0));
            int amount = Math.max(1, (int) Math.round(10.0 / days));
            be.tank.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE);
        }

        BlockState current = level.getBlockState(pos);
        boolean active = be.tank.getFluidAmount() > 0;
        if (current.getValue(AutoTapperBlock.ERROR) != invalid || current.getValue(AutoTapperBlock.ACTIVE) != active) {
            level.setBlock(pos, current.setValue(AutoTapperBlock.ERROR, invalid).setValue(AutoTapperBlock.ACTIVE, active), 3);
        }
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
        tag.put("FluidTank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("FluidTank")) tank.readFromNBT(registries, tag.getCompound("FluidTank"));
    }
}