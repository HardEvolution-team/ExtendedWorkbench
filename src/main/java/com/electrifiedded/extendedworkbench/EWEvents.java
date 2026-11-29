package com.electrifiedded.extendedworkbench;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.NonNullList;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class EWEvents {

    /**
     * 1.7 replaced the vanilla crafting table: two tables side by side opened the 3x6 grid. Here the vanilla table
     * stays and a right click on a table with a neighbouring table opens the extended grid instead.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onRightClick(PlayerInteractEvent.RightClickBlock e) {
        EntityPlayer p = e.getEntityPlayer();
        if (e.getWorld().getBlockState(e.getPos()).getBlock() != Blocks.CRAFTING_TABLE) return;
        if (p.isSneaking() && (!p.getHeldItemMainhand().isEmpty() || !p.getHeldItemOffhand().isEmpty())) return;
        if (ContainerExtended.partner(e.getWorld(), e.getPos()) == null) return;
        e.setCanceled(true);
        e.setCancellationResult(EnumActionResult.SUCCESS);
        if (!e.getWorld().isRemote)
            p.openGui(ExtendedWorkbench.instance, CommonProxy.GUI_EXTENDED, e.getWorld(), e.getPos().getX(), e.getPos().getY(), e.getPos().getZ());
    }

    /** Extended fishing rod: chance to catch the fish already cooked. */
    @SubscribeEvent
    public void onFished(ItemFishedEvent e) {
        EntityPlayer p = e.getHookEntity().getAngler();
        if (p == null) return;
        if (p.getHeldItemMainhand().getItem() != EWContent.fishingRod && p.getHeldItemOffhand().getItem() != EWContent.fishingRod) return;
        NonNullList<ItemStack> drops = e.getDrops();
        for (int i = 0; i < drops.size(); i++) {
            ItemStack s = drops.get(i);
            if (s.getItem() != Items.FISH || p.getRNG().nextFloat() >= EWConfig.chanceToCatchCookedFish) continue;
            int meta = s.getMetadata();
            if (meta == ItemFishFood.FishType.COD.getMetadata() || meta == ItemFishFood.FishType.SALMON.getMetadata())
                drops.set(i, new ItemStack(Items.COOKED_FISH, s.getCount(), meta));
        }
    }
}
