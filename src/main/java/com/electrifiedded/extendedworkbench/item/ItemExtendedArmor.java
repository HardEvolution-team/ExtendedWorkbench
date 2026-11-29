package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.EWConfig;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class ItemExtendedArmor extends ItemArmor {
    /** 1.7 default colour of undyed extended leather */
    public static final int DEFAULT_LEATHER = 6499867;

    public ItemExtendedArmor(ArmorMaterial material, EntityEquipmentSlot slot) {
        super(material, 0, slot);
        setMaxDamage((int) (material.getDurability(slot) * EWConfig.increaseArmorDurability));
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        String prefix = switch (getArmorMaterial()) {
            case LEATHER -> "extendedCloth";
            case GOLD -> "extendedGold";
            case DIAMOND -> "extendedDiamond";
            default -> "extendedIron";
        };
        int layer = slot == EntityEquipmentSlot.LEGS ? 2 : 1;
        return "extendedworkbench:textures/models/armor/" + prefix + "_layer_" + layer + (type == null ? "" : "_" + type) + ".png";
    }

    @Override
    public int getColor(ItemStack stack) {
        if (getArmorMaterial() != ArmorMaterial.LEATHER) return 16777215;
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.hasKey("display", 10)) {
            NBTTagCompound d = tag.getCompoundTag("display");
            if (d.hasKey("color", 3)) return d.getInteger("color");
        }
        return DEFAULT_LEATHER;
    }
}
