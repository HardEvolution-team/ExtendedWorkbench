package com.electrifiedded.extendedworkbench.client;

import com.electrifiedded.extendedworkbench.item.ItemExtendedCompass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.ModelLoader;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The 1.7 IItemRenderer drew up to five coloured needles pixel by pixel over the compass icon. Here the item model
 * gets one tinted 1x1-pixel quad pair per needle pixel; tint 1-4 = custom needles, 5 = spawn needle, 6 = grey parts.
 */
public class CompassModel extends BakedModelWrapper<IBakedModel> {
    private static final int SPAWN_COLOR = 16716820, GREY = 0x646464;

    public CompassModel(IBakedModel base) {
        super(base);
    }

    public static int tintColor(ItemStack stack, int tint) {
        if (tint <= 0) return -1;
        if (tint == 5) return SPAWN_COLOR;
        if (tint == 6) return GREY;
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null) return -1;
        ItemExtendedCompass.Needle n = ItemExtendedCompass.Needle.parse(nbt.getString("needle" + (tint - 1)));
        return n == null ? -1 : n.color();
    }

    @Override
    public ItemOverrideList getOverrides() {
        return new ItemOverrideList(Collections.emptyList()) {
            @Override
            public IBakedModel handleItemState(IBakedModel model, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity) {
                int[] px = pixels(stack, entity != null ? entity : Minecraft.getMinecraft().player);
                List<BakedQuad> quads = new ArrayList<>(originalModel.getQuads(null, null, 0));
                TextureAtlasSprite white = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(ModelLoader.White.LOCATION.toString());
                for (int i = 0; i < 256; i++) {
                    if (px[i] == 0) continue;
                    float x0 = (i % 16) / 16F, x1 = x0 + 1 / 16F, y1 = 1F - (i / 16) / 16F, y0 = y1 - 1 / 16F;
                    quads.add(quad(white, px[i], EnumFacing.SOUTH, x0, y0, x1, y1, 8.5F / 16F + 0.001F));
                    quads.add(quad(white, px[i], EnumFacing.NORTH, x0, y0, x1, y1, 7.5F / 16F - 0.001F));
                }
                return new Baked(originalModel, quads);
            }
        };
    }

    private static final class Baked extends BakedModelWrapper<IBakedModel> {
        private final List<BakedQuad> quads;

        Baked(IBakedModel base, List<BakedQuad> quads) {
            super(base);
            this.quads = quads;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
            return side == null ? quads : originalModel.getQuads(state, side, rand);
        }
    }

    // ------------------------------------------------------------------------------------------------ needles

    private static int[] pixels(ItemStack stack, @Nullable Entity viewer) {
        int[] px = new int[256];
        if (viewer == null || viewer.world == null) return px;
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt != null) {
            for (int k = 0; k < 4; k++) {
                ItemExtendedCompass.Needle n = ItemExtendedCompass.Needle.parse(nbt.getString("needle" + k));
                if (n != null && n.shown()) needle(px, viewer, n.x() + 0.5, n.z() + 0.5, k + 1);
            }
        }
        if (nbt == null || !nbt.hasKey("drawSpawnNeedle") || nbt.getBoolean("drawSpawnNeedle")) {
            BlockPos sp = viewer.world.getSpawnPoint();
            needle(px, viewer, sp.getX() + 0.5, sp.getZ() + 0.5, 5);
        }
        return px;
    }

    /** Draws a needle pointing at (tx, tz) seen from the viewer: up on the icon = the way the viewer faces. */
    private static void needle(int[] px, Entity viewer, double tx, double tz, int tint) {
        double ux, uy;
        if (!viewer.world.provider.isSurfaceWorld()) {
            double a = Math.random() * Math.PI * 2;
            ux = Math.cos(a);
            uy = Math.sin(a);
        } else {
            double dx = tx - viewer.posX, dz = tz - viewer.posZ;
            double yaw = Math.toRadians(viewer.rotationYaw);
            double fwd = dx * -Math.sin(yaw) + dz * Math.cos(yaw);
            double right = dx * -Math.cos(yaw) + dz * -Math.sin(yaw);
            double len = Math.sqrt(fwd * fwd + right * right);
            if (len < 1.0E-4) {
                ux = 0;
                uy = 1;
            } else {
                ux = right / len;
                uy = fwd / len;
            }
        }
        // cross bar (1.7: 9 steps of 0.3 px, flattened), grey
        for (int f = -4; f <= 4; f++) set(px, 8 + 0.5 - uy * f * 0.3, 8 - 0.5 - ux * f * 0.3 * 0.5, 6);
        // needle: grey tail, coloured tip
        for (int f = -4; f <= 16; f++) set(px, 8 + 0.5 + ux * f * 0.3, 8 - 0.5 - uy * f * 0.3, f >= 0 ? tint : 6);
    }

    private static void set(int[] px, double x, double y, int tint) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
        if (ix < 0 || iy < 0 || ix > 15 || iy > 15) return;
        px[iy * 16 + ix] = tint;
    }

    private static BakedQuad quad(TextureAtlasSprite s, int tint, EnumFacing face, float x0, float y0, float x1, float y1, float z) {
        float[][] v = face == EnumFacing.SOUTH
                ? new float[][]{{x0, y1}, {x0, y0}, {x1, y0}, {x1, y1}}
                : new float[][]{{x1, y1}, {x1, y0}, {x0, y0}, {x0, y1}};
        int[] data = new int[28];
        int normal = face == EnumFacing.SOUTH ? (127 << 16) : ((-127 & 0xFF) << 16);
        for (int i = 0; i < 4; i++) {
            int o = i * 7;
            data[o] = Float.floatToRawIntBits(v[i][0]);
            data[o + 1] = Float.floatToRawIntBits(v[i][1]);
            data[o + 2] = Float.floatToRawIntBits(z);
            data[o + 3] = -1;
            data[o + 4] = Float.floatToRawIntBits(s.getInterpolatedU(8));
            data[o + 5] = Float.floatToRawIntBits(s.getInterpolatedV(8));
            data[o + 6] = normal;
        }
        return new BakedQuad(data, tint, face, s, false, DefaultVertexFormats.ITEM);
    }
}
