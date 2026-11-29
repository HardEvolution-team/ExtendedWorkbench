package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.EWContent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemEmptyMap;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class ItemExtendedMapEmpty extends ItemEmptyMap {
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (world.isRemote) return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        int id = world.getUniqueDataId("extendedMap");
        ItemStack map = new ItemStack(EWContent.map, 1, id);
        String name = ItemExtendedMap.PREFIX + id;
        ExtendedMapData d = new ExtendedMapData(name);
        world.setData(name, d);
        d.setScale(3);
        d.xCenter = (int) player.posX;
        d.zCenter = (int) player.posZ;
        d.setDimension(world.provider.getDimension());
        d.markDirty();
        player.addStat(StatList.getObjectUseStats(this));
        if (!player.capabilities.isCreativeMode) stack.shrink(1);
        if (stack.isEmpty()) return new ActionResult<>(EnumActionResult.SUCCESS, map);
        if (!player.inventory.addItemStackToInventory(map.copy())) player.dropItem(map, false);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
