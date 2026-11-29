package com.electrifiedded.extendedworkbench;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class CommonProxy implements IGuiHandler {
    public static final int GUI_EXTENDED = 0;

    public void preInit() {}

    public void init() {}

    /** client only: opens the extended compass settings screen */
    public void openCompassGui(EntityPlayer player, EnumHand hand) {}

    /** client only: applies an extended map sync packet */
    public void handleMapSync(com.electrifiedded.extendedworkbench.net.MsgMapSync msg) {}

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return id == GUI_EXTENDED ? new ContainerExtended(player.inventory, world, new BlockPos(x, y, z)) : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
