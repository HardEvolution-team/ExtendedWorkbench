package com.electrifiedded.extendedworkbench;

import com.electrifiedded.archaiclib.crafting.LegacyCraftingContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 1.7 ContainerExtended: 3 wide x 6 high grid, result at (124,63), inventory at y 138, hotbar at y 196. */
public class ContainerExtended extends LegacyCraftingContainer {
    public ContainerExtended(InventoryPlayer inv, World world, BlockPos pos) {
        super(inv, world, pos, Blocks.CRAFTING_TABLE, ExtendedWorkbench.CRAFTING, 3, 6, 124, 63, 30, 17, 8, 138, 196);
    }

    @Override
    protected boolean isBenchValid(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock() == Blocks.CRAFTING_TABLE && partner(world, pos) != null;
    }

    /** The crafting table next to {@code pos} that makes it an extended workbench (1.7 checked -x, -z, +x, +z). */
    public static BlockPos partner(World world, BlockPos pos) {
        for (EnumFacing f : new EnumFacing[]{EnumFacing.WEST, EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH}) {
            BlockPos p = pos.offset(f);
            if (world.getBlockState(p).getBlock() == Blocks.CRAFTING_TABLE) return p;
        }
        return null;
    }
}
