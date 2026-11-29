package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.EWConfig;
import com.google.common.collect.Multimap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;

public class ItemExtendedPickaxe extends ItemPickaxe {
    public ItemExtendedPickaxe(ToolMaterial material) {
        super(material);
        setMaxDamage((int) (getMaxDamage() * EWConfig.increaseToolDurability));
        this.attackDamage = Math.round(this.attackDamage * EWConfig.increaseToolAttackDamage);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        return super.getDestroySpeed(stack, state) * EWConfig.increaseToolPower;
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        return EWItems.reach(super.getAttributeModifiers(slot, stack), slot);
    }
}
