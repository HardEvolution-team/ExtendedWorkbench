package com.electrifiedded.extendedworkbench.client;

import com.electrifiedded.extendedworkbench.CommonProxy;
import com.electrifiedded.extendedworkbench.EWConfig;
import com.electrifiedded.extendedworkbench.EWContent;
import com.electrifiedded.extendedworkbench.ExtendedWorkbench;
import com.electrifiedded.extendedworkbench.Reference;
import com.electrifiedded.extendedworkbench.item.ExtendedMapData;
import com.electrifiedded.extendedworkbench.item.ItemExtendedArmor;
import com.electrifiedded.extendedworkbench.item.ItemExtendedMap;
import com.electrifiedded.extendedworkbench.net.MsgMapSync;
import com.electrifiedded.extendedworkbench.net.MsgMapZoom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public class ClientProxy extends CommonProxy {
    public static KeyBinding zoomIn, zoomOut;

    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void init() {
        zoomIn = new KeyBinding("key.extendedWorkbench.zoomIn", Keyboard.KEY_ADD, "key.categories.extendedWorkbench");
        zoomOut = new KeyBinding("key.extendedWorkbench.zoomOut", Keyboard.KEY_SUBTRACT, "key.categories.extendedWorkbench");
        ClientRegistry.registerKeyBinding(zoomIn);
        ClientRegistry.registerKeyBinding(zoomOut);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return id == GUI_EXTENDED ? new GuiExtended(new com.electrifiedded.extendedworkbench.ContainerExtended(player.inventory, world, new BlockPos(x, y, z))) : null;
    }

    @Override
    public void openCompassGui(EntityPlayer player, EnumHand hand) {
        Minecraft.getMinecraft().displayGuiScreen(new GuiExtendedCompass(player, hand));
    }

    @Override
    public void handleMapSync(MsgMapSync msg) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world == null) return;
            ExtendedMapData d = ItemExtendedMap.getOrCreate(msg.id, mc.world);
            if (d.scale != msg.scale) d.setScale(msg.scale);
            if (msg.colors != null) System.arraycopy(msg.colors, 0, d.colors, 0, 16384);
            d.mapDecorations.clear();
            for (int i = 0; i < msg.decorations.size(); i++) d.mapDecorations.put("icon-" + i, msg.decorations.get(i));
            if (msg.colors != null) mc.entityRenderer.getMapItemRenderer().updateMapTexture(d);
        });
    }

    // ---------------------------------------------------------------------------------------------- models

    @SubscribeEvent
    public void onModels(ModelRegistryEvent e) {
        // joined tables: 1.7 top0..top3 on the paired halves, vanilla model otherwise
        ModelLoader.setCustomStateMapper(net.minecraft.init.Blocks.CRAFTING_TABLE, b -> {
            java.util.Map<net.minecraft.block.state.IBlockState, ModelResourceLocation> m = new java.util.LinkedHashMap<>();
            for (net.minecraft.block.state.IBlockState st : b.getBlockState().getValidStates()) {
                int x = st.getValue(com.electrifiedded.extendedworkbench.WorkbenchPair.EXT);
                m.put(st, x == 0 ? new ModelResourceLocation("minecraft:crafting_table", "normal")
                        : new ModelResourceLocation(Reference.MOD_ID + ":crafting_table_ext", "ext=" + x));
            }
            return m;
        });
        for (int k = 0; k < 5; k++)
            for (int m = 0; m < 5; m++) {
                boolean big = EWConfig.biggerTools == 2 || EWConfig.biggerTools == 1 && k == 0;
                model(EWContent.TOOLS[k][m], "tool" + k + m + (big ? "_big" : ""));
            }
        for (int m = 0; m < 5; m++)
            if (m != 1) for (int j = 0; j < 4; j++) model(EWContent.ARMOR[m][j], "armor" + m + j);
        model(EWContent.bow, "bow");
        model(EWContent.fishingRod, "fishingrod");
        model(EWContent.flintAndSteel, "flintandsteel");
        model(EWContent.shears, "shears");
        model(EWContent.mapEmpty, "map_empty");
        model(EWContent.compass, "compass");
        ModelResourceLocation map = new ModelResourceLocation(Reference.MOD_ID + ":map", "inventory");
        ModelLoader.registerItemVariants(EWContent.map, map);
        ModelLoader.setCustomMeshDefinition(EWContent.map, s -> map);
    }

    private static void model(Item item, String name) {
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(Reference.MOD_ID + ":" + name, "inventory"));
    }

    @SubscribeEvent
    public void onBake(ModelBakeEvent e) {
        ModelResourceLocation loc = new ModelResourceLocation(Reference.MOD_ID + ":compass", "inventory");
        IBakedModel base = e.getModelRegistry().getObject(loc);
        if (base != null) e.getModelRegistry().putObject(loc, new CompassModel(base));
    }

    @SubscribeEvent
    public void onItemColors(ColorHandlerEvent.Item e) {
        e.getItemColors().registerItemColorHandler((stack, tint) -> tint > 0 ? -1 : ((ItemArmor) stack.getItem()).getColor(stack),
                EWContent.ARMOR[0]);
        e.getItemColors().registerItemColorHandler(CompassModel::tintColor, EWContent.compass);
    }

    // ---------------------------------------------------------------------------------------------- bow zoom + map keys

    @SubscribeEvent
    public void onFov(FOVUpdateEvent e) {
        EntityPlayer p = e.getEntity();
        if (!p.isHandActive() || p.getActiveItemStack().getItem() != EWContent.bow) return;
        float f = p.getItemInUseMaxCount() / 20.0F;
        f = f > 1.0F ? 1.0F : f * f;
        // 1.7 Extended Workbench zoomed 0.25 instead of the vanilla bow's 0.15
        e.setNewfov(e.getFov() * (1.0F - f * 0.25F));
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || zoomIn == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.currentScreen != null) return;
        boolean in = zoomIn.isPressed(), out = zoomOut.isPressed();
        ItemStack s = mc.player.getHeldItemMainhand();
        if (s.getItem() != EWContent.map) s = mc.player.getHeldItemOffhand();
        if ((in || out) && s.getItem() == EWContent.map) ExtendedWorkbench.NET.sendToServer(new MsgMapZoom(in));
    }
}
