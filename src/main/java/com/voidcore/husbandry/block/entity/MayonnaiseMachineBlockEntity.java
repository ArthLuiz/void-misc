package com.voidcore.husbandry.block.entity;

import com.voidcore.husbandry.block.MayonnaiseMachineBlock;
import com.voidcore.husbandry.config.ModConfig;
import com.voidcore.husbandry.mayo.QualityFoodHelper;
import com.voidcore.husbandry.registry.ModRegistries;
import com.voidcore.husbandry.season.SeasonDayTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MayonnaiseMachineBlockEntity extends BlockEntity {
    private ItemStack inputEgg = ItemStack.EMPTY;
    private ItemStack outputMayo = ItemStack.EMPTY;
    private int daysRemaining = 0;
    private long lastSeasonDay = -1L;

    public MayonnaiseMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.MAYONNAISE_MACHINE_BE.get(), pos, state);
    }

    public boolean isProcessing() {
        return !inputEgg.isEmpty() && outputMayo.isEmpty();
    }

    public boolean hasOutput() {
        return !outputMayo.isEmpty();
    }

    public int getDaysRemaining() {
        return daysRemaining;
    }

    public boolean insertEgg(ItemStack egg) {
        if (!inputEgg.isEmpty() || !outputMayo.isEmpty()) return false;
        this.inputEgg = egg.copyWithCount(1);
        this.daysRemaining = Math.max(0, ModConfig.MAYONNAISE_MACHINE_DAYS.get());
        if (level instanceof ServerLevel serverLevel) {
            this.lastSeasonDay = SeasonDayTracker.getCurrentSeasonDay(serverLevel);
        }
        syncStage(1);
        if (this.daysRemaining <= 0 && level instanceof ServerLevel) {
            this.outputMayo = QualityFoodHelper.resolveMayonnaiseOutput(this.inputEgg);
            this.inputEgg = ItemStack.EMPTY;
            syncStage(2);
        }
        setChanged();
        return true;
    }

    public ItemStack extractOutput() {
        ItemStack out = this.outputMayo.copy();
        this.outputMayo = ItemStack.EMPTY;
        this.daysRemaining = 0;
        this.lastSeasonDay = -1L;
        syncStage(0);
        setChanged();
        return out;
    }

    public NonNullList<ItemStack> getDrops() {
        NonNullList<ItemStack> list = NonNullList.create();
        if (!inputEgg.isEmpty()) list.add(inputEgg);
        if (!outputMayo.isEmpty()) list.add(outputMayo);
        return list;
    }

    private void syncStage(int stage) {
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            if (state.hasProperty(MayonnaiseMachineBlock.STAGE) && state.getValue(MayonnaiseMachineBlock.STAGE) != stage) {
                level.setBlock(worldPosition, state.setValue(MayonnaiseMachineBlock.STAGE, stage), 3);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MayonnaiseMachineBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!be.isProcessing()) return;

        long currentDay = SeasonDayTracker.getCurrentSeasonDay(serverLevel);
        if (be.lastSeasonDay < 0) {
            be.lastSeasonDay = currentDay;
            be.setChanged();
            return;
        }

        long elapsed = currentDay - be.lastSeasonDay;
        if (elapsed > 0) {
            be.daysRemaining = Math.max(0, be.daysRemaining - (int) elapsed);
            be.lastSeasonDay = currentDay;
            be.setChanged();

            if (be.daysRemaining <= 0) {
                be.outputMayo = QualityFoodHelper.resolveMayonnaiseOutput(be.inputEgg);
                be.inputEgg = ItemStack.EMPTY;
                be.syncStage(2);
                be.setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("DaysRemaining", daysRemaining);
        tag.putLong("LastSeasonDay", lastSeasonDay);
        if (!inputEgg.isEmpty()) tag.put("InputEgg", inputEgg.save(registries));
        if (!outputMayo.isEmpty()) tag.put("OutputMayo", outputMayo.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.daysRemaining = tag.getInt("DaysRemaining");
        this.lastSeasonDay = tag.contains("LastSeasonDay") ? tag.getLong("LastSeasonDay") : -1L;
        this.inputEgg = tag.contains("InputEgg") ? ItemStack.parseOptional(registries, tag.getCompound("InputEgg")) : ItemStack.EMPTY;
        this.outputMayo = tag.contains("OutputMayo") ? ItemStack.parseOptional(registries, tag.getCompound("OutputMayo")) : ItemStack.EMPTY;
    }
}
