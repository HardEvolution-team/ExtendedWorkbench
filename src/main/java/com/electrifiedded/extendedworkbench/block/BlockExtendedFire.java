package com.electrifiedded.extendedworkbench.block;

import net.minecraft.block.BlockFire;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * 1.7 BlockExtendedFire (lit by the extended flint and steel): spreads like fire, but where vanilla fire would go out
 * (rain, nothing left to burn, burnt out) it turns into normal fire instead, so it always burns one stage longer.
 */
public class BlockExtendedFire extends BlockFire {
    public BlockExtendedFire() {
        setHardness(0.0F);
        setLightLevel(1.0F);
        setSoundType(SoundType.WOOD);
        disableStats();
    }

    private static IBlockState normalFire(int age) {
        return Blocks.FIRE.getDefaultState().withProperty(AGE, Math.min(15, Math.max(0, age)));
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        if (!world.getGameRules().getBoolean("doFireTick")) return;
        if (!world.isAreaLoaded(pos, 2)) return;
        boolean source = world.getBlockState(pos.down()).getBlock().isFireSource(world, pos.down(), EnumFacing.UP);
        if (!canPlaceBlockAt(world, pos)) {
            world.setBlockState(pos, normalFire(0), 3);
            return;
        }
        if (!source && canDie(world, pos)) {
            world.setBlockState(pos, normalFire(0), 3);
            return;
        }
        int age = state.getValue(AGE);
        if (age < 15) {
            state = state.withProperty(AGE, age + rand.nextInt(3) / 2);
            world.setBlockState(pos, state, 4);
        }
        world.scheduleUpdate(pos, this, tickRate(world) + rand.nextInt(10));
        if (!source && !canNeighborBurn(world, pos)) {
            if (!world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP) || age > 3)
                world.setBlockState(pos, normalFire(0), 3);
            return;
        }
        if (!source && !canCatchFire(world, pos.down(), EnumFacing.UP) && age == 15 && rand.nextInt(4) == 0) {
            world.setBlockState(pos, normalFire(0), 3);
            return;
        }
        boolean humid = world.isBlockinHighHumidity(pos);
        int j = humid ? -50 : 0;
        tryCatch(world, pos.east(), 300 + j, rand, age, EnumFacing.WEST);
        tryCatch(world, pos.west(), 300 + j, rand, age, EnumFacing.EAST);
        tryCatch(world, pos.down(), 250 + j, rand, age, EnumFacing.UP);
        tryCatch(world, pos.up(), 250 + j, rand, age, EnumFacing.DOWN);
        tryCatch(world, pos.north(), 300 + j, rand, age, EnumFacing.SOUTH);
        tryCatch(world, pos.south(), 300 + j, rand, age, EnumFacing.NORTH);
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++)
                for (int dy = -1; dy <= 4; dy++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    int chance = 100;
                    if (dy > 1) chance += (dy - 1) * 100;
                    BlockPos p = pos.add(dx, dy, dz);
                    int enc = encouragement(world, p);
                    if (enc <= 0) continue;
                    int k = (enc + 40 + world.getDifficulty().getId() * 7) / (age + 30);
                    if (humid) k /= 2;
                    if (k > 0 && rand.nextInt(chance) <= k && !canDie(world, p)) {
                        world.setBlockState(p, getDefaultState().withProperty(AGE, Math.min(15, age + rand.nextInt(5) / 4)), 3);
                    }
                }
    }

    private void tryCatch(World world, BlockPos pos, int chance, Random rand, int age, EnumFacing face) {
        IBlockState st = world.getBlockState(pos);
        if (rand.nextInt(chance) >= st.getBlock().getFlammability(world, pos, face)) return;
        if (rand.nextInt(age + 10) < 5 && !world.isRainingAt(pos)) {
            world.setBlockState(pos, getDefaultState().withProperty(AGE, Math.min(15, age + rand.nextInt(5) / 4)), 3);
        } else {
            world.setBlockToAir(pos);
        }
        if (st.getBlock() == Blocks.TNT) Blocks.TNT.onPlayerDestroy(world, pos, st.withProperty(net.minecraft.block.BlockTNT.EXPLODE, true));
    }

    private boolean canNeighborBurn(World world, BlockPos pos) {
        for (EnumFacing f : EnumFacing.values()) if (canCatchFire(world, pos.offset(f), f.getOpposite())) return true;
        return false;
    }

    private int encouragement(World world, BlockPos pos) {
        if (!world.isAirBlock(pos)) return 0;
        int max = 0;
        for (EnumFacing f : EnumFacing.values())
            max = Math.max(world.getBlockState(pos.offset(f)).getBlock().getFireSpreadSpeed(world, pos.offset(f), f.getOpposite()), max);
        return max;
    }

    @Override
    public boolean isBurning(IBlockAccess world, BlockPos pos) {
        return true;
    }
}
