package com.voidcore.husbandry.block.entity;

import com.voidcore.husbandry.block.MayonnaiseMachineBlock;
import com.voidcore.husbandry.mayo.QualityFoodHelper;
import com.voidcore.husbandry.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MayonnaiseMachineBlockEntity extends BlockEntity {
    public static final int PROCESS_TICKS = 600;
    private ItemStack inputEgg = ItemStack.EMPTY;
    private ItemStack outputMayo = ItemStack.EMPTY;
    private int progress = 0;

    public MayonnaiseMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.MAYONNAISE_MACHINE_BE.get(), pos, state);
    }

    public boolean isProcessing() {
        return !inputEgg.isEmpty() && outputMayo.isEmpty();
    }

    public boolean hasOutput() {
        return !outputMayo.isEmpty();
    }

    public boolean insertEgg(ItemStack egg) {
        if (!inputEgg.isEmpty() || !outputMayo.isEmpty()) return false;
        this.inputEgg = egg.copyWithCount(1);
        this.progress = 0;
        syncStage(1);
        setChanged();
        return true;
    }

    public ItemStack extractOutput() {
        ItemStack out = this.outputMayo.copy();
        this.outputMayo = ItemStack.EMPTY;
        this.progress = 0;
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
        if (be.isProcessing()) {
            be.progress++;
            if (be.progress >= PROCESS_TICKS) {
                be.outputMayo = QualityFoodHelper.resolveMayonnaiseOutput(be.inputEgg);
                be.inputEgg = ItemStack.EMPTY;
                be.progress = 0;
                be.syncStage(2);
                be.setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        if (!inputEgg.isEmpty()) tag.put("InputEgg", inputEgg.save(registries));
        if (!outputMayo.isEmpty()) tag.put("OutputMayo", outputMayo.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.progress = tag.getInt("Progress");
        this.inputEgg = tag.contains("InputEgg") ? ItemStack.parseOptional(registries, tag.getCompound("InputEgg")) : ItemStack.EMPTY;
        this.outputMayo = tag.contains("OutputMayo") ? ItemStack.parseOptional(registries, tag.getCompound("OutputMayo")) : ItemStack.EMPTY;
    }
}
