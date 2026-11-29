package com.electrifiedded.extendedworkbench.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.storage.MapData;

import java.util.Map;
import java.util.WeakHashMap;

/** 1.7 ExtendedMapData: one colour layer per zoom level (0..4), all drawn around the same centre. */
public class ExtendedMapData extends MapData {
    public byte[][] colorsByScale = new byte[5][16384];
    public boolean squareUpdate = false;
    /** bumped whenever colours or the zoom change; sync sends the colours again when a player has an older one */
    public int version = 1;
    public final Map<EntityPlayer, Integer> sentVersion = new WeakHashMap<>();
    public final Map<EntityPlayer, Long> sentDecorations = new WeakHashMap<>();

    /** copy of MapData.dimension (its MCP name is lost in the Cleanroom mappings, so it is only set through NBT) */
    public int dim;

    public ExtendedMapData(String name) {
        super(name);
        this.trackingPosition = true;
        this.colors = colorsByScale[0];
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        NBTTagCompound v = new NBTTagCompound();
        v.setInteger("dimension", nbt.getInteger("dimension"));
        v.setInteger("xCenter", nbt.getInteger("xCenter"));
        v.setInteger("zCenter", nbt.getInteger("zCenter"));
        v.setByte("scale", nbt.getByte("scale"));
        v.setShort("width", (short) 128);
        v.setShort("height", (short) 128);
        v.setByteArray("colors", new byte[16384]);
        super.readFromNBT(v);
        this.dim = nbt.getInteger("dimension");
        this.trackingPosition = true;
        for (int i = 0; i < 5; i++) {
            byte[] b = nbt.getByteArray("colorsByScale_" + i);
            colorsByScale[i] = b.length == 16384 ? b : new byte[16384];
        }
        this.colors = colorsByScale[scale];
        this.squareUpdate = nbt.getBoolean("squareUpdate");
        version++;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        nbt.setInteger("dimension", dim);
        nbt.setInteger("xCenter", xCenter);
        nbt.setInteger("zCenter", zCenter);
        nbt.setByte("scale", scale);
        for (int i = 0; i < 5; i++) nbt.setByteArray("colorsByScale_" + i, colorsByScale[i]);
        nbt.setBoolean("squareUpdate", squareUpdate);
        return nbt;
    }

    public void setDimension(int d) {
        NBTTagCompound t = writeToNBT(new NBTTagCompound());
        t.setInteger("dimension", d);
        readFromNBT(t);
    }

    public void setScale(int s) {
        this.scale = (byte) Math.min(Math.max(0, s), 4);
        this.colors = colorsByScale[scale];
        version++;
        markDirty();
    }

    /** select a zoom layer temporarily (for scanning all layers) */
    void useLayer(int s) {
        this.scale = (byte) s;
        this.colors = colorsByScale[s];
    }

    @Override
    public void updateMapData(int x, int y) {
        super.updateMapData(x, y);
        version++;
    }
}
