package com.electrifiedded.extendedworkbench.net;

import com.electrifiedded.extendedworkbench.EWContent;
import com.electrifiedded.extendedworkbench.item.ItemExtendedCompass;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** client -> server: compass settings screen changes (delete / show / hide needles, spawn needle). */
public class MsgCompassUpdate implements IMessage {
    public NBTTagCompound nbt;

    public MsgCompassUpdate() {}

    public MsgCompassUpdate(NBTTagCompound nbt) {
        this.nbt = nbt;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        nbt = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, nbt);
    }

    public static class Handler implements IMessageHandler<MsgCompassUpdate, IMessage> {
        @Override
        public IMessage onMessage(MsgCompassUpdate msg, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            if (msg.nbt == null) return null;
            p.getServerWorld().addScheduledTask(() -> {
                ItemStack s = p.getHeldItemMainhand();
                if (s.getItem() != EWContent.compass) s = p.getHeldItemOffhand();
                if (s.getItem() != EWContent.compass) return;
                // only accept the compass keys, and only needles the item already had (no free-form NBT from clients)
                ItemExtendedCompass.setupNBT(s);
                NBTTagCompound cur = s.getTagCompound();
                cur.setBoolean("drawSpawnNeedle", msg.nbt.getBoolean("drawSpawnNeedle"));
                java.util.Set<String> known = new java.util.HashSet<>();
                for (int k = 0; k < 4; k++) if (cur.hasKey("needle" + k)) known.add(cur.getString("needle" + k).substring(1));
                for (int k = 0; k < 4; k++) cur.removeTag("needle" + k);
                int n = 0;
                for (int k = 0; k < 4; k++) {
                    String v = msg.nbt.getString("needle" + k);
                    if (v.length() > 1 && v.length() < 256 && (v.charAt(0) == '0' || v.charAt(0) == '1') && known.contains(v.substring(1)))
                        cur.setString("needle" + n++, v);
                }
            });
            return null;
        }
    }
}
