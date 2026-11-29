package com.electrifiedded.extendedworkbench.net;

import com.electrifiedded.extendedworkbench.EWContent;
import com.electrifiedded.extendedworkbench.item.ExtendedMapData;
import com.electrifiedded.extendedworkbench.item.ItemExtendedMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** client -> server: zoom the held extended map in or out. */
public class MsgMapZoom implements IMessage {
    public boolean in;

    public MsgMapZoom() {}

    public MsgMapZoom(boolean in) {
        this.in = in;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        in = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(in);
    }

    public static class Handler implements IMessageHandler<MsgMapZoom, IMessage> {
        @Override
        public IMessage onMessage(MsgMapZoom msg, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> {
                ItemStack s = p.getHeldItemMainhand();
                if (s.getItem() != EWContent.map) s = p.getHeldItemOffhand();
                if (s.getItem() != EWContent.map) return;
                ExtendedMapData d = ((ItemExtendedMap) EWContent.map).getMapData(s, p.world);
                if (d != null) d.setScale(d.scale + (msg.in ? -1 : 1));
            });
            return null;
        }
    }
}
