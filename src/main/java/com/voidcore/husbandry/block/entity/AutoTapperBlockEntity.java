package com.voidcore.husbandry.block.entity;

import com.voidcore.husbandry.block.AutoTapperBlock;
import com.voidcore.husbandry.registry.ModRegistries;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.utils.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

public final class AutoTapperBlockEntity extends BlockEntity {
    private static final int TICKS_PER_GAME_HOUR = 1_000;
    private static final String INVENTORY_TAG = "Inventory";
    private static final String PROGRESS_TAG = "ProgressTicks";

    private final ItemStackHandler inventory = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    };
    private int progressTicks;

    public AutoTapperBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.AUTO_TAPPER_BLOCK_ENTITY.get(), pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                ModRegistries.AUTO_TAPPER_BLOCK_ENTITY.get(), (be, side) -> be.inventory);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutoTapperBlockEntity be) {
        if (level.isClientSide) return;

        BlockPos logPos = pos.relative(state.getValue(AutoTapperBlock.FACING).getOpposite());
        BlockState logState = level.getBlockState(logPos);
        Utils.Duo<Integer, ?> recipe = ArtisanDataMaps.getTapper(logState);
        boolean blocked = hasOtherTapper(level, logPos, pos);
        boolean invalid = recipe == null || blocked;

        if (invalid) {
            be.progressTicks = 0;
        } else if (be.hasOutputSpace()) {
            int duration = Math.max(1, recipe.first()) * TICKS_PER_GAME_HOUR;
            be.progressTicks++;
            if (be.progressTicks >= duration) {
                be.finishBatch(level, recipe);
            }
        }

        BlockState current = level.getBlockState(pos);
        boolean active = !invalid && be.progressTicks > 0;
        if (current.getValue(AutoTapperBlock.ERROR) != invalid || current.getValue(AutoTapperBlock.ACTIVE) != active) {
            level.setBlock(pos, current.setValue(AutoTapperBlock.ERROR, invalid).setValue(AutoTapperBlock.ACTIVE, active), 3);
        }
    }

    private boolean hasOutputSpace() {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) return true;
        }
        return false;
    }

    public void dropContents(Level level) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                net.minecraft.world.level.block.Block.popResource(level, worldPosition, stack);
                inventory.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
    }

    private void finishBatch(Level level, Utils.Duo<Integer, ?> recipe) {
        @SuppressWarnings("unchecked")
        List<ChancedStack> results = (List<ChancedStack>) recipe.second();
        List<ItemStack> output = ChancedStack.roll(results, level.getRandom());
        List<ItemStack> overflow = new ArrayList<>();
        for (ItemStack stack : output) {
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(inventory, stack.copy(), false);
            if (!remainder.isEmpty()) overflow.add(remainder);
        }
        for (ItemStack stack : overflow) {
            net.minecraft.world.level.block.Block.popResource(level, worldPosition, stack);
        }
        progressTicks = 0;
        setChanged();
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
        tag.put(INVENTORY_TAG, inventory.serializeNBT(registries));
        tag.putInt(PROGRESS_TAG, progressTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(INVENTORY_TAG)) inventory.deserializeNBT(registries, tag.getCompound(INVENTORY_TAG));
        progressTicks = Math.max(0, tag.getInt(PROGRESS_TAG));
    }
}
