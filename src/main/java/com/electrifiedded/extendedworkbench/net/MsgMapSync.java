package com.electrifiedded.extendedworkbench.net;

import com.electrifiedded.extendedworkbench.ExtendedWorkbench;
import com.electrifiedded.extendedworkbench.item.ExtendedMapData;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.storage.MapDecoration;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.ArrayList;
import java.util.List;

/** server -> client: extended map zoom level, colours (when changed) and markers. */
public class MsgMapSync implements IMessage {
    public int id;
    public byte scale;
    public byte[] colors;
    public final List<MapDecoration> decorations = new ArrayList<>();

    public MsgMapSync() {}

    public MsgMapSync(int id, ExtendedMapData d, boolean withColors) {
        this.id = id;
        this.scale = d.scale;
        this.colors = withColors ? d.colors.clone() : null;
        decorations.addAll(d.mapDecorations.values());
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        id = buf.readInt();
        scale = buf.readByte();
        if (buf.readBoolean()) {
            colors = new byte[16384];
            buf.readBytes(colors);
        }
        int n = buf.readUnsignedByte();
        for (int i = 0; i < n; i++) {
            byte type = buf.readByte();
            byte x = buf.readByte(), y = buf.readByte(), rot = buf.readByte();
            decorations.add(new MapDecoration(MapDecoration.Type.byIcon(type), x, y, rot));
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(id);
        buf.writeByte(scale);
        buf.writeBoolean(colors != null);
        if (colors != null) buf.writeBytes(colors);
        int n = Math.min(255, decorations.size());
        buf.writeByte(n);
        for (int i = 0; i < n; i++) {
            MapDecoration m = decorations.get(i);
            buf.writeByte(m.getImage());
            buf.writeByte(m.getX());
            buf.writeByte(m.getY());
            buf.writeByte(m.getRotation());
        }
    }

    public static class Handler implements IMessageHandler<MsgMapSync, IMessage> {
        @Override
        public IMessage onMessage(MsgMapSync msg, MessageContext ctx) {
            ExtendedWorkbench.proxy.handleMapSync(msg);
            return null;
        }
    }
}
