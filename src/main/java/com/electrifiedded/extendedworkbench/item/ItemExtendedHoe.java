package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.EWConfig;
import com.google.common.collect.Multimap;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;

public class ItemExtendedHoe extends ItemHoe {
    public ItemExtendedHoe(ToolMaterial material) {
        super(material);
        setMaxDamage((int) (getMaxDamage() * EWConfig.increaseHoeDurability));
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        return EWItems.reach(super.getAttributeModifiers(slot, stack), slot);
    }
}
