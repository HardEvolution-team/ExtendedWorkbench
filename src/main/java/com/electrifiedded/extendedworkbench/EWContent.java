package com.electrifiedded.extendedworkbench;

import com.electrifiedded.archaiclib.legacy.registry.LegacyGameRegistry;
import com.electrifiedded.extendedworkbench.block.BlockExtendedFire;
import com.electrifiedded.extendedworkbench.item.*;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

public final class EWContent {
    private EWContent() {}

    /** [kind 0 sword,1 shovel,2 pickaxe,3 axe,4 hoe][material 0 wood,1 stone,2 iron,3 diamond,4 gold] */
    public static final Item[][] TOOLS = new Item[5][5];
    /** [material 0 leather, 2 iron, 3 gold, 4 diamond][0 helmet .. 3 boots]; index 1 (chain) unused like in 1.7 */
    public static final ItemArmor[][] ARMOR = new ItemArmor[5][4];
    public static final List<Item> ALL = new ArrayList<>();
    public static Item bow, fishingRod, flintAndSteel, shears, map, mapEmpty, compass;
    public static Block fire;

    static void register() {
        for (int m = 0; m < 5; m++) {
            Item.ToolMaterial mat = Item.ToolMaterial.values()[m];
            TOOLS[0][m] = new ItemExtendedSword(mat);
            TOOLS[1][m] = new ItemExtendedShovel(mat);
            TOOLS[2][m] = new ItemExtendedPickaxe(mat);
            TOOLS[3][m] = new ItemExtendedAxe(mat);
            TOOLS[4][m] = new ItemExtendedHoe(mat);
            for (int k = 0; k < 5; k++) item(TOOLS[k][m].setTranslationKey("extendedWorkbench.tool" + k + m), "tool" + k + m);
        }
        bow = item(new ItemExtendedBow().setTranslationKey("extendedWorkbench.bow"), "bow");
        fishingRod = item(new ItemExtendedFishingRod().setTranslationKey("extendedWorkbench.fishingRod"), "fishingrod");
        flintAndSteel = item(new ItemExtendedFlintAndSteel().setTranslationKey("extendedWorkbench.flintAndSteel"), "flintandsteel");
        fire = new BlockExtendedFire().setTranslationKey("fire");
        LegacyGameRegistry.registerBlock(fire, (Item) null, "extendedfire");
        shears = item(new ItemExtendedShears().setTranslationKey("extendedWorkbench.shears"), "shears");
        mapEmpty = item(new ItemExtendedMapEmpty().setTranslationKey("extendedWorkbench.map.empty"), "map_empty");
        map = item(new ItemExtendedMap().setTranslationKey("extendedWorkbench.map"), "map");
        compass = item(new ItemExtendedCompass().setTranslationKey("extendedWorkbench.compass"), "compass");
        ItemArmor.ArmorMaterial[] mats = ItemArmor.ArmorMaterial.values();
        EntityEquipmentSlot[] slots = {EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET};
        for (int m = 0; m < 5; m++) {
            if (m == 1) continue;
            for (int j = 0; j < 4; j++) {
                ARMOR[m][j] = new ItemExtendedArmor(mats[m], slots[j]);
                item(ARMOR[m][j].setTranslationKey("extendedWorkbench.armor" + m + j), "armor" + m + j);
            }
        }
        ForgeRegistries.RECIPES.register(new EWRecipes.MapUpdate().setRegistryName(Reference.MOD_ID, "map_update"));
        ForgeRegistries.RECIPES.register(new EWRecipes.MapCloning().setRegistryName(Reference.MOD_ID, "map_cloning"));
    }

    private static Item item(Item i, String name) {
        LegacyGameRegistry.registerItem(i, name);
        ALL.add(i);
        return i;
    }

    /** 1.7 recipes used Item/Block = any metadata. */
    private static Object w(Object o) {
        if (o instanceof Item i) return new ItemStack(i, 1, OreDictionary.WILDCARD_VALUE);
        if (o instanceof Block b) return new ItemStack(b, 1, OreDictionary.WILDCARD_VALUE);
        return o;
    }

    private static void add(Item out, Object... params) {
        for (int i = 0; i < params.length; i++) params[i] = w(params[i]);
        ExtendedWorkbench.CRAFTING.addRecipe(new ItemStack(out), params);
    }

    static void recipes() {
        Object[] material = {Blocks.PLANKS, Blocks.COBBLESTONE, Items.IRON_INGOT, Items.DIAMOND, Items.GOLD_INGOT};
        Object[] handle = {Items.STICK, Blocks.PLANKS, Blocks.COBBLESTONE, Items.IRON_INGOT, Items.IRON_INGOT};
        for (int i = 0; i < 5; i++) {
            add(TOOLS[0][i], " X ", " X ", " X ", " X ", "YXY", " Y ", 'X', material[i], 'Y', handle[i]);
            add(TOOLS[1][i], " X ", " X ", " Y ", " Y ", " Y ", " Y ", 'X', material[i], 'Y', handle[i]);
            add(TOOLS[2][i], "XX ", " XX", " YX", " Y ", " Y ", " Y ", 'X', material[i], 'Y', handle[i]);
            add(TOOLS[3][i], "X  ", "XXX", "XY ", " Y ", " Y ", " Y ", 'X', material[i], 'Y', handle[i]);
            add(TOOLS[4][i], " X ", " XX", " Y ", " Y ", " Y ", " Y ", 'X', material[i], 'Y', handle[i]);
        }
        add(bow, " YX", "Y X", "Y X", "Y X", "Y X", " YX", 'X', Items.STRING, 'Y', Items.STICK);
        add(fishingRod, "  X", " XY", "X Y", "X Y", "X Y", 'X', Items.STICK, 'Y', Items.STRING);
        add(flintAndSteel, "X ", "X ", " Y", " Y", 'X', Items.FLINT, 'Y', Items.IRON_INGOT);
        add(shears, "X ", " X", "X ", " X", "X ", 'X', Items.IRON_INGOT);
        add(mapEmpty, "XXX", "XYX", "XZX", "XYX", "XXX", 'X', Items.PAPER, 'Y', Items.REDSTONE, 'Z', Items.COMPASS);
        add(compass, " X ", "XYX", " X ", "XYX", " X ", 'X', Items.IRON_INGOT, 'Y', Items.REDSTONE);
        Object[] armorMat = {Items.LEATHER, null, Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND};
        for (int i = 0; i < 5; i++) {
            if (i == 1) continue;
            add(ARMOR[i][3], "X X", "X X", "X X", 'X', armorMat[i]);
            add(ARMOR[i][2], "XXX", "XXX", "X X", "X X", 'X', armorMat[i]);
            add(ARMOR[i][1], "X X", "XXX", "XXX", "XXX", 'X', armorMat[i]);
            add(ARMOR[i][0], "XXX", "XXX", "X X", 'X', armorMat[i]);
        }
    }
}
