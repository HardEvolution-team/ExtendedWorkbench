package com.electrifiedded.extendedworkbench.mixin;

import com.electrifiedded.extendedworkbench.WorkbenchPair;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;

/** Render-only "ext" property on the vanilla crafting table (never saved: meta stays 0). */
@Mixin(BlockWorkbench.class)
public abstract class BlockWorkbenchMixin extends Block {
    protected BlockWorkbenchMixin(Material m) { super(m); }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, WorkbenchPair.EXT);
    }

    @Override
    public int getMetaFromState(IBlockState state) { return 0; }

    @Override
    public IBlockState getStateFromMeta(int meta) { return getDefaultState(); }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state.withProperty(WorkbenchPair.EXT, WorkbenchPair.ext(world, pos));
    }
}
