package com.electrifiedded.extendedworkbench;

import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/**
 * 1.7 stored the joined half in the table's metadata (1 = partner at +x, 2 = +z, 3 = -x, 4 = -z) and drew
 * top0..top3 on it. 1.12 tables have no free metadata, so the pair is derived from the neighbours instead:
 * each table picks its first neighbouring table (-x, -z, +x, +z like 1.7), and two tables form a pair when they
 * picked each other. That is deterministic and only depends on the 4 neighbours, so it can live in actualState.
 */
public final class WorkbenchPair {
    public static final PropertyInteger EXT = PropertyInteger.create("ext", 0, 4);
    private static final EnumFacing[] ORDER = {EnumFacing.WEST, EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH};

    private WorkbenchPair() {}

    private static EnumFacing pick(IBlockAccess w, BlockPos pos) {
        for (EnumFacing f : ORDER) if (w.getBlockState(pos.offset(f)).getBlock() == Blocks.CRAFTING_TABLE) return f;
        return null;
    }

    /** Direction of the paired table, or null. */
    public static EnumFacing pairSide(IBlockAccess w, BlockPos pos) {
        EnumFacing f = pick(w, pos);
        if (f == null) return null;
        return pick(w, pos.offset(f)) == f.getOpposite() ? f : null;
    }

    /** 1.7 meta value: 0 none, 1 partner east, 2 south, 3 west, 4 north. */
    public static int ext(IBlockAccess w, BlockPos pos) {
        EnumFacing f = pairSide(w, pos);
        if (f == null) return 0;
        switch (f) {
            case EAST: return 1;
            case SOUTH: return 2;
            case WEST: return 3;
            default: return 4;
        }
    }
}
