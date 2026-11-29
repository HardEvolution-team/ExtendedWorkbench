package com.electrifiedded.extendedworkbench;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

/** 1.7 EWRecipes: extended map + diamond = square update mode; extended map + empty extended maps = copies. */
public final class EWRecipes {
    private EWRecipes() {}

    public static class MapUpdate extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
        private ItemStack find(InventoryCrafting inv) {
            ItemStack map = ItemStack.EMPTY;
            boolean diamond = false;
            for (int i = 0; i < inv.getSizeInventory(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (s.isEmpty()) continue;
                if (s.getItem() == EWContent.map) {
                    if (!map.isEmpty()) return ItemStack.EMPTY;
                    map = s;
                } else if (s.getItem() == Items.DIAMOND && !diamond) diamond = true;
                else return ItemStack.EMPTY;
            }
            return diamond ? map : ItemStack.EMPTY;
        }

        @Override
        public boolean matches(InventoryCrafting inv, World world) {
            return !find(inv).isEmpty();
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inv) {
            ItemStack map = find(inv);
            if (map.isEmpty()) return ItemStack.EMPTY;
            ItemStack out = map.copy();
            out.setCount(1);
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setBoolean("autoUpdate", true);
            out.setTagCompound(nbt);
            return out;
        }

        @Override
        public boolean canFit(int w, int h) {
            return w * h >= 2;
        }

        @Override
        public ItemStack getRecipeOutput() {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean isDynamic() {
            return true;
        }
    }

    public static class MapCloning extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
        @Override
        public boolean matches(InventoryCrafting inv, World world) {
            return !getCraftingResult(inv).isEmpty();
        }

        @Override
        public ItemStack getCraftingResult(InventoryCrafting inv) {
            int clones = 0;
            ItemStack map = ItemStack.EMPTY;
            for (int i = 0; i < inv.getSizeInventory(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (s.isEmpty()) continue;
                if (s.getItem() == EWContent.map) {
                    if (!map.isEmpty()) return ItemStack.EMPTY;
                    map = s;
                } else if (s.getItem() == EWContent.mapEmpty) clones++;
                else return ItemStack.EMPTY;
            }
            if (map.isEmpty() || clones < 1) return ItemStack.EMPTY;
            ItemStack out = new ItemStack(EWContent.map, clones + 1, map.getMetadata());
            if (map.hasTagCompound()) out.setTagCompound(map.getTagCompound().copy());
            return out;
        }

        @Override
        public boolean canFit(int w, int h) {
            return w * h >= 2;
        }

        @Override
        public ItemStack getRecipeOutput() {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean isDynamic() {
            return true;
        }
    }
}
