package com.voidcore.husbandry.block.entity;

import com.voidcore.husbandry.block.AutoTapperBlock;
import com.voidcore.husbandry.registry.ModRegistries;
import com.voidcore.husbandry.tapper.TapperProducts;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.utils.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class AutoTapperBlockEntity extends BlockEntity {
    private static final int UPDATE_INTERVAL = 20;
    private static final int CAPACITY = 10_000;
    private static final int BOTTLE_AMOUNT = 250;
    private static final String TANK_TAG = "Tank";

    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            syncPending = true;
        }
    };
    private int ticksUntilUpdate;
    private long productionRemainder;
    private boolean syncPending;

    public AutoTapperBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.AUTO_TAPPER_BLOCK_ENTITY.get(), pos, state);
        ticksUntilUpdate = 1 + Math.floorMod(pos.hashCode(), UPDATE_INTERVAL);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                ModRegistries.AUTO_TAPPER_BLOCK_ENTITY.get(), (be, side) -> be.tank);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutoTapperBlockEntity be) {
        if (level.isClientSide || --be.ticksUntilUpdate > 0) return;
        be.ticksUntilUpdate = UPDATE_INTERVAL;

        BlockPos logPos = pos.relative(state.getValue(AutoTapperBlock.FACING).getOpposite());
        BlockState logState = level.getBlockState(logPos);
        TapperProducts.Entry product = TapperProducts.forLog(logState);
        Utils.Duo<Integer, ?> recipe = product == null ? null : ArtisanDataMaps.getTapper(logState);
        boolean invalid = recipe == null || hasOtherTapper(level, logPos, pos);

        if (!invalid && be.tank.getFluidAmount() < CAPACITY) {
            var fluid = product.fluid().get();
            FluidStack stored = be.tank.getFluid();
            if (stored.isEmpty() || stored.is(fluid)) {
                long duration = Math.max(1, recipe.first()) * 1000L;
                be.productionRemainder += (long) UPDATE_INTERVAL * BOTTLE_AMOUNT * product.bottles();
                int amount = (int) (be.productionRemainder / duration);
                be.productionRemainder %= duration;
                if (amount > 0) {
                    be.tank.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE);
                }
            } else {
                be.productionRemainder = 0;
            }
        } else {
            be.productionRemainder = 0;
        }

        if (state.getValue(AutoTapperBlock.ERROR) != invalid || state.getValue(AutoTapperBlock.ACTIVE)) {
            level.setBlock(pos, state.setValue(AutoTapperBlock.ERROR, invalid)
                    .setValue(AutoTapperBlock.ACTIVE, false), 3);
        }
        if (be.syncPending) {
            be.syncPending = false;
            level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 2);
        }
    }

    private static boolean hasOtherTapper(Level level, BlockPos logPos, BlockPos ownPos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = logPos.relative(direction);
            if (neighbor.equals(ownPos)) continue;
            String id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(neighbor).getBlock()).toString();
            if (id.equals("artisan_machines:tapper") || id.equals("society:tapper")
                    || id.equals("society:auto_tapper") || id.equals("voidhusbandry:auto_tapper")) return true;
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(TANK_TAG, tank.writeToNBT(registries, new CompoundTag()));
        tag.putLong("ProductionRemainder", productionRemainder);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TANK_TAG)) tank.readFromNBT(registries, tag.getCompound(TANK_TAG));
        productionRemainder = Math.max(0, tag.getLong("ProductionRemainder"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put(TANK_TAG, tank.writeToNBT(registries, new CompoundTag()));
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
