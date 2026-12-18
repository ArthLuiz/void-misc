package com.voidcore.husbandry.block.entity;

import com.voidcore.husbandry.registry.ModRegistries;
import com.wdiscute.artisan.ChancedStack;
import com.wdiscute.artisan.machines.AbstractMachineBlock;
import com.wdiscute.artisan.machines.AbstractMachineBlockEntity;
import com.wdiscute.artisan.recipe.AbstractArtisanRecipe;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import com.wdiscute.artisan.upgrades.AbstractUpgrade;
import com.wdiscute.utils.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class TapperBlockEntity extends AbstractMachineBlockEntity {
    public TapperBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.TAPPER_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public boolean shouldTickNonWorking() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide
                && getBlockState().getValue(AbstractMachineBlock.STATE) == AbstractMachineBlock.State.IDLE) {
            startTapping();
        }
    }

    public void startTapping() {
        if (level == null || level.isClientSide) return;

        BlockPos logPos = worldPosition.relative(getBlockState().getValue(AbstractMachineBlock.FACING).getOpposite());
        Utils.Duo<Integer, List<ChancedStack>> recipe =
                ArtisanDataMaps.getTapper(level.getBlockState(logPos));
        if (recipe == null) return;

        recipeResult = recipe.second();
        hoursRemaining = recipe.first() + 1;
        lastTickHour = -1L;
        level.setBlockAndUpdate(worldPosition,
                getBlockState().setValue(AbstractMachineBlock.STATE, AbstractMachineBlock.State.WORKING));
        for (AbstractUpgrade upgrade : getUpgrades()) {
            upgrade.onRecipeStarted(null, this);
        }
        sync();
    }

    @Override
    public List<ItemStack> harvest(List<AbstractUpgrade> upgrades, List<ItemStack> results) {
        List<ItemStack> harvested = super.harvest(upgrades, results);
        startTapping();
        return harvested;
    }

    @Override
    public boolean tryStartRecipe(ItemStack item, List<ItemStack> items, boolean simulate) {
        return false;
    }

    @Override
    public RecipeType<? extends AbstractArtisanRecipe> getRecipeType() {
        return null;
    }
}
