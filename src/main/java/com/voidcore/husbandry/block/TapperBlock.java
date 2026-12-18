package com.voidcore.husbandry.block;

import com.voidcore.husbandry.block.entity.TapperBlockEntity;
import com.voidcore.husbandry.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class TapperBlock extends com.wdiscute.artisan.machines.TapperBlock {
    public TapperBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModRegistries.TAPPER_BLOCK_ENTITY.get().create(pos, state);
    }

    @Override
    public void setPlacedBy(net.minecraft.world.level.Level level, BlockPos pos, BlockState state,
                            net.minecraft.world.entity.LivingEntity placer, net.minecraft.world.item.ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TapperBlockEntity tapper) {
            tapper.startTapping();
        }
    }
}
