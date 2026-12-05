package com.electrifiedded.extendedworkbench;

import com.electrifiedded.archaiclib.crafting.LegacyCraftingManager;
import com.electrifiedded.archaiclib.jei.ArchaicJei;
import com.electrifiedded.archaiclib.original.OriginalModAssets;
import com.electrifiedded.extendedworkbench.net.MsgCompassUpdate;
import com.electrifiedded.extendedworkbench.net.MsgMapSync;
import com.electrifiedded.extendedworkbench.net.MsgMapZoom;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.IShapedRecipe;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Mod(modid = Reference.MOD_ID, name = Reference.MOD_NAME, version = Reference.VERSION, dependencies = "required-after:archaiclib@[1.53.0,)")
public class ExtendedWorkbench {
    public static final String ORIGINAL_NAME = "extended_workbench_mod_1.7.10.jar - Extended Workbench 1.2.0.4 for 1.7.10 (by Naruto1310)";
    public static final String ORIGINAL_URL = "https://www.curseforge.com/minecraft/mc-mods/extended-workbench/download/4581114";
    public static final String DOMAIN = "extendedworkbench";

    @Mod.Instance(Reference.MOD_ID)
    public static ExtendedWorkbench instance;

    @SidedProxy(clientSide = "com.electrifiedded.extendedworkbench.client.ClientProxy", serverSide = "com.electrifiedded.extendedworkbench.CommonProxy")
    public static CommonProxy proxy;

    public static SimpleNetworkWrapper NET;

    /** 3x6 extended workbench recipes; vanilla recipes also work in the bigger grid. */
    public static final LegacyCraftingManager CRAFTING = new LegacyCraftingManager(Reference.MOD_ID + ":extended");

    public ExtendedWorkbench() {
        // textures of the original jar (ARR) - never shipped in our jar
        OriginalModAssets.require(Reference.MOD_ID, "extendedWorkbench", ORIGINAL_NAME, ORIGINAL_URL, DOMAIN);
        for (String a : new String[]{"extendedCloth_layer_1", "extendedCloth_layer_1_overlay", "extendedCloth_layer_2", "extendedCloth_layer_2_overlay",
                "extendedIron_layer_1", "extendedIron_layer_2", "extendedGold_layer_1", "extendedGold_layer_2",
                "extendedDiamond_layer_1", "extendedDiamond_layer_2"}) {
            OriginalModAssets.aliasFromDomain(DOMAIN, "textures/models/armor/" + a + ".png", "minecraft", "textures/models/armor/" + a + ".png");
        }
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        EWConfig.load(e.getSuggestedConfigurationFile());
        CRAFTING.vanillaFallback = true;
        CRAFTING.repair = false;
        EWContent.register();
        NET = NetworkRegistry.INSTANCE.newSimpleChannel(Reference.MOD_ID);
        NET.registerMessage(MsgMapZoom.Handler.class, MsgMapZoom.class, 0, Side.SERVER);
        NET.registerMessage(MsgCompassUpdate.Handler.class, MsgCompassUpdate.class, 1, Side.SERVER);
        NET.registerMessage(MsgMapSync.Handler.class, MsgMapSync.class, 2, Side.CLIENT);
        NetworkRegistry.INSTANCE.registerGuiHandler(this, proxy);
        MinecraftForge.EVENT_BUS.register(new EWEvents());
        proxy.preInit();
    }

    @EventHandler
    public void init(FMLInitializationEvent e) {
        EWContent.recipes();
        ArchaicJei.registerGridCategory(new ArchaicJei.GridCategory(Reference.MOD_ID + ".extended", Reference.MOD_NAME,
                "jei.extendedworkbench.extended", 3, 6, new ItemStack(Blocks.CRAFTING_TABLE, 2), ExtendedWorkbench::jeiRecipes)
                .transfer(ContainerExtended.class, 1, 19));
        proxy.init();
    }

    private static List<ArchaicJei.GridRecipe> jeiRecipes() {
        List<ArchaicJei.GridRecipe> out = new ArrayList<>();
        for (IRecipe r : CRAFTING.getRecipeList()) {
            List<List<ItemStack>> in = new ArrayList<>();
            r.getIngredients().forEach(ing -> in.add(ing.getMatchingStacks().length == 0 ? Collections.emptyList() : Arrays.asList(ing.getMatchingStacks())));
            if (r instanceof IShapedRecipe s) out.add(new ArchaicJei.GridRecipe(s.getRecipeWidth(), s.getRecipeHeight(), in, r.getRecipeOutput().copy(), false));
            else out.add(new ArchaicJei.GridRecipe(0, 0, in, r.getRecipeOutput().copy(), true));
        }
        return out;
    }
}
