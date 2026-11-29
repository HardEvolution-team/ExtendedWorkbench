package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.ExtendedWorkbench;
import com.google.common.collect.Multimap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.7 ItemExtendedCompass: up to four extra coloured needles. Right click a sign (line 1 = name, line 2 = colour:
 * dye name or hex) to add one; right click elsewhere for the settings screen. NBT format kept from 1.7:
 * {@code needleN = "<shown 0/1><i>a<j>b<x>c<z>d<rgb>e<name>"}, {@code drawSpawnNeedle}.
 */
public class ItemExtendedCompass extends Item {
    public ItemExtendedCompass() {
        setCreativeTab(CreativeTabs.TOOLS);
        setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof TileEntitySign sign)) return EnumActionResult.PASS;
        if (world.isRemote) return EnumActionResult.SUCCESS;
        ItemStack stack = player.getHeldItem(hand);
        setupNBT(stack);
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt.hasKey("needle3")) {
            player.sendMessage(new TextComponentTranslation("extendedworkbench.compass.full"));
            return EnumActionResult.SUCCESS;
        }
        String name = sign.signText[0] == null ? "" : sign.signText[0].getUnformattedText();
        if (name.startsWith("[") && name.endsWith("]")) name = name.substring(1, name.length() - 1);
        String colorText = sign.signText[1] == null ? "" : sign.signText[1].getUnformattedText().trim();
        int color = parseColor(colorText);
        if (color == -1) {
            player.sendMessage(new TextComponentTranslation("extendedworkbench.compass.badcolor", colorText));
            return EnumActionResult.SUCCESS;
        }
        for (int k = 0; k < 4; k++) {
            if (!nbt.hasKey("needle" + k)) {
                nbt.setString("needle" + k, "10a0b" + pos.getX() + "c" + pos.getZ() + "d" + color + "e" + name);
                break;
            }
        }
        return EnumActionResult.SUCCESS;
    }

    /** hex ("0x"/"#" prefix optional) or a dye colour name like 1.7 wool colours */
    public static int parseColor(String s) {
        String hex = s.startsWith("0x") ? s.substring(2) : s.startsWith("#") ? s.substring(1) : s;
        try {
            if (!hex.isEmpty() && hex.length() <= 6) return Integer.parseInt(hex, 16);
        } catch (NumberFormatException ignored) {
        }
        for (EnumDyeColor c : EnumDyeColor.values()) {
            if (c.getDyeColorName().equalsIgnoreCase(s) || c.getTranslationKey().equalsIgnoreCase(s) || c.getName().equalsIgnoreCase(s))
                return c.getColorValue();
        }
        return -1;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        setupNBT(stack);
        if (world.isRemote) ExtendedWorkbench.proxy.openCompassGui(player, hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    public static void shiftNeedles(NBTTagCompound nbt) {
        List<String> needles = new ArrayList<>();
        for (int k = 0; k < 4; k++) {
            if (nbt.hasKey("needle" + k)) {
                needles.add(nbt.getString("needle" + k));
                nbt.removeTag("needle" + k);
            }
        }
        for (int k = 0; k < needles.size(); k++) nbt.setString("needle" + k, needles.get(k));
    }

    public static void setupNBT(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        if (!stack.getTagCompound().hasKey("drawSpawnNeedle")) stack.getTagCompound().setBoolean("drawSpawnNeedle", true);
    }

    /** parsed needle: shown, x, z, rgb, name; null for an invalid string */
    public record Needle(boolean shown, int x, int z, int color, String name) {
        public static Needle parse(String s) {
            try {
                int b = s.indexOf('b'), c = s.indexOf('c', b), d = s.indexOf('d', c), e = s.indexOf('e', d);
                return new Needle(s.charAt(0) == '1', Integer.parseInt(s.substring(b + 1, c)), Integer.parseInt(s.substring(c + 1, d)),
                        Integer.parseInt(s.substring(d + 1, e)), s.substring(e + 1));
            } catch (RuntimeException ex) {
                return null;
            }
        }
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        return EWItems.reach(super.getAttributeModifiers(slot, stack), slot);
    }
}
