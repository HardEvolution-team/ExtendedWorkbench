package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.ExtendedWorkbench;
import com.electrifiedded.extendedworkbench.net.MsgMapSync;
import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 1.7 ItemExtendedMap: a map with five zoom levels switched by key (all levels are drawn at once while held),
 * synced with its own packet (vanilla map packets would land in the vanilla "map_N" data), and a "square update"
 * mode (map + diamond) where a right click draws a whole quarter/the whole map at once.
 */
public class ItemExtendedMap extends ItemMap {
    public static final String PREFIX = "extendedMap_";

    public ItemExtendedMap() {
        setHasSubtypes(true);
        setCreativeTab(null);
        addPropertyOverride(new ResourceLocation("extendedworkbench", "zoom"), (stack, world, entity) -> {
            World w = world != null ? world : entity != null ? entity.world : null;
            if (w == null || entity == null || entity.getHeldItemMainhand() != stack) return 0;
            ExtendedMapData d = (ExtendedMapData) w.loadData(ExtendedMapData.class, PREFIX + stack.getMetadata());
            return d == null ? 0 : d.scale + 1;
        });
    }

    public static ExtendedMapData getOrCreate(int id, World world) {
        String name = PREFIX + id;
        ExtendedMapData d = (ExtendedMapData) world.loadData(ExtendedMapData.class, name);
        if (d == null) {
            d = new ExtendedMapData(name);
            world.setData(name, d);
        }
        return d;
    }

    @Override
    @Nullable
    public ExtendedMapData getMapData(ItemStack stack, World world) {
        String name = PREFIX + stack.getMetadata();
        ExtendedMapData d = (ExtendedMapData) world.loadData(ExtendedMapData.class, name);
        if (d == null && !world.isRemote) {
            stack.setItemDamage(world.getUniqueDataId("extendedMap"));
            name = PREFIX + stack.getMetadata();
            d = new ExtendedMapData(name);
            d.setScale(3);
            d.xCenter = world.getWorldInfo().getSpawnX();
            d.zCenter = world.getWorldInfo().getSpawnZ();
            d.setDimension(world.provider.getDimension());
            d.markDirty();
            world.setData(name, d);
        }
        return d;
    }

    /** Sends our own sync packet; vanilla packets would be applied to the vanilla map with the same number. */
    @Override
    @Nullable
    public Packet<?> createMapDataPacket(ItemStack stack, World world, EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP mp)) return null;
        ExtendedMapData d = getMapData(stack, world);
        if (d == null) return null;
        Integer sent = d.sentVersion.get(player);
        boolean colors = sent == null || sent != d.version;
        long now = world.getTotalWorldTime();
        Long lastDeco = d.sentDecorations.get(player);
        if (!colors && lastDeco != null && now - lastDeco < 4) return null;
        if (colors) d.sentVersion.put(player, d.version);
        d.sentDecorations.put(player, now);
        ExtendedWorkbench.NET.sendTo(new MsgMapSync(stack.getMetadata(), d, colors), mp);
        return null;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (world.isRemote) return;
        ExtendedMapData d = getMapData(stack, world);
        if (d == null) return;
        if (autoUpdate(stack, d)) {
            if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().setBoolean("autoUpdate", true);
        }
        if (entity instanceof EntityPlayer p) {
            d.updateVisiblePlayers(p, stack);
            boolean held = selected || p.getHeldItemOffhand() == stack;
            if (held && world.provider.getDimension() == d.dim) {
                int cur = d.scale;
                for (int s = 0; s < 5; s++) {
                    d.useLayer(s);
                    updateMapData(world, p, d);
                }
                d.useLayer(cur);
            }
        }
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            ExtendedMapData d = getMapData(stack, world);
            if (d != null && autoUpdate(stack, d)) updateSquare(world, player, d, d.scale);
        }
        return super.onItemRightClick(world, player, hand);
    }

    @Override
    public void onCreated(ItemStack stack, World world, EntityPlayer player) {
        // no vanilla map scaling/locking
    }

    private static boolean autoUpdate(ItemStack stack, @Nullable ExtendedMapData d) {
        if (d != null && d.squareUpdate) return true;
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null || !nbt.getBoolean("autoUpdate")) return false;
        if (d != null) d.squareUpdate = true;
        return true;
    }

    /** 1.7 updateSquare: redraw a 32 px (zoom 4), 64 px quarter (zoom 3) or the whole map (zoom 0-2) around the player. */
    public void updateSquare(World world, EntityPlayer player, ExtendedMapData d, int scale) {
        if (world.provider.getDimension() != d.dim) return;
        int mapScale = 1 << scale;
        int xPos = MathHelper.floor(player.posX - d.xCenter) / mapScale + 64;
        int zPos = MathHelper.floor(player.posZ - d.zCenter) / mapScale + 64;
        int radius;
        if (scale == 4) {
            radius = 16;
            xPos = (xPos < 32 ? 0 : xPos < 64 ? 32 : xPos < 96 ? 64 : 96) + radius;
            zPos = (zPos < 32 ? 0 : zPos < 64 ? 32 : zPos < 96 ? 64 : 96) + radius;
        } else if (scale == 3) {
            radius = 32;
            xPos = (xPos < 64 ? 0 : 64) + radius;
            zPos = (zPos < 64 ? 0 : 64) + radius;
        } else {
            radius = 64;
            xPos = 64;
            zPos = 64;
        }
        radius++;
        byte[] colors = d.colorsByScale[scale];
        for (int px = xPos - radius + 1; px < xPos + radius; px++) {
            if (px < 0 || px >= 128) continue;
            double prevHeight = 0.0;
            for (int pz = zPos - radius - 1; pz < zPos + radius; pz++) {
                if (pz >= 128) break;
                double[] h = new double[1];
                int c = pixel(world, d, mapScale, px, pz, prevHeight, h);
                if (c < 0) continue;
                prevHeight = h[0];
                if (pz >= 0 && colors[px + pz * 128] != (byte) c) {
                    colors[px + pz * 128] = (byte) c;
                    d.version++;
                }
            }
        }
        d.markDirty();
    }

    /** Colour byte of one map pixel (vanilla 1.12 algorithm), -1 for an empty chunk; height[0] receives the pixel's height. */
    private static int pixel(World world, MapData d, int mapScale, int px, int pz, double prevHeight, double[] height) {
        int bx = (d.xCenter / mapScale + px - 64) * mapScale;
        int bz = (d.zCenter / mapScale + pz - 64) * mapScale;
        Multiset<MapColor> set = HashMultiset.create();
        Chunk chunk = world.getChunk(new BlockPos(bx, 0, bz));
        if (chunk.isEmpty()) return -1;
        int cx = bx & 15, cz = bz & 15, liquid = 0;
        double h = 0.0;
        if (world.provider.isNether()) {
            int r = bx + bz * 231871;
            r = r * r * 31287121 + r * 11;
            if ((r >> 20 & 1) == 0) set.add(Blocks.DIRT.getDefaultState().getMapColor(world, BlockPos.ORIGIN), 10);
            else set.add(Blocks.STONE.getDefaultState().getMapColor(world, BlockPos.ORIGIN), 100);
            h = 100.0;
        } else {
            BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
            for (int i = 0; i < mapScale; i++)
                for (int j = 0; j < mapScale; j++) {
                    int y = chunk.getHeightValue((i + cx) & 15, (j + cz) & 15) + 1;
                    IBlockState st;
                    if (y <= 1) st = Blocks.BEDROCK.getDefaultState();
                    else {
                        do {
                            st = chunk.getBlockState((i + cx) & 15, --y, (j + cz) & 15);
                            mp.setPos((chunk.x << 4) + ((i + cx) & 15), y, (chunk.z << 4) + ((j + cz) & 15));
                        } while (st.getMapColor(world, mp) == MapColor.AIR && y > 0);
                        if (y > 0 && st.getMaterial().isLiquid()) {
                            int y2 = y - 1;
                            IBlockState st2;
                            do {
                                st2 = chunk.getBlockState((i + cx) & 15, y2--, (j + cz) & 15);
                                liquid++;
                            } while (y2 > 0 && st2.getMaterial().isLiquid());
                        }
                    }
                    h += (double) y / (mapScale * mapScale);
                    set.add(st.getMapColor(world, mp));
                }
        }
        liquid /= mapScale * mapScale;
        double d2 = (h - prevHeight) * 4.0 / (mapScale + 4) + ((px + pz & 1) - 0.5) * 0.4;
        int shade = d2 > 0.6 ? 2 : d2 < -0.6 ? 0 : 1;
        MapColor mc = Iterables.getFirst(Multisets.copyHighestCountFirst(set), MapColor.AIR);
        if (mc == MapColor.WATER) {
            d2 = liquid * 0.1 + (px + pz & 1) * 0.2;
            shade = d2 < 0.5 ? 2 : d2 > 0.9 ? 0 : 1;
        }
        height[0] = h;
        return mc.colorIndex * 4 + shade;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return net.minecraft.util.text.translation.I18n.translateToLocalFormatted("item.extendedWorkbench.map.name") + " #" + stack.getMetadata();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        if (autoUpdate(stack, null)) tooltip.add(net.minecraft.client.resources.I18n.format("item.extendedWorkbench.map.square"));
        tooltip.add(net.minecraft.client.resources.I18n.format("item.extendedWorkbench.map.zoomhint"));
    }
}
