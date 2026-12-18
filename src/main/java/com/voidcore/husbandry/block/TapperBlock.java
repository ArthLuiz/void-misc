package com.voidcore.husbandry.block;

import com.voidcore.husbandry.block.entity.TapperBlockEntity;
import com.voidcore.husbandry.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.LevelReader;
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
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!super.canSurvive(state, level, pos)) return false;
        BlockPos logPos = pos.relative(state.getValue(FACING).getOpposite());
        return !hasOtherTapper(level, logPos, pos);
    }

    public static boolean hasOtherTapper(LevelReader level, BlockPos logPos, BlockPos currentPos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos machinePos = logPos.relative(direction);
            if (machinePos.equals(currentPos)) continue;

            String id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(machinePos).getBlock()).toString();
            if (id.equals("society:tapper") || id.equals("society:auto_tapper")
                    || id.equals("voidhusbandry:tapper") || id.equals("voidhusbandry:auto_tapper")
                    || level.getBlockState(machinePos).getBlock() instanceof com.wdiscute.artisan.machines.TapperBlock) {
                return true;
            }
        }
        return false;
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
