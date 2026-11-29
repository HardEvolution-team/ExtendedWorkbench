package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.EWConfig;
import com.google.common.collect.Multimap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.IShearable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ItemExtendedShears extends ItemShears {
    public ItemExtendedShears() {
        setMaxDamage((int) (getMaxDamage() * EWConfig.increaseShearDurability));
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        return super.getDestroySpeed(stack, state) * EWConfig.increaseShearMiningSpeed;
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        return EWItems.reach(super.getAttributeModifiers(slot, stack), slot);
    }

    /** 1.7: double the wool, then randomly one more or one less. */
    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase entity, EnumHand hand) {
        if (entity.world.isRemote) return false;
        if (!(entity instanceof IShearable target)) return false;
        BlockPos pos = new BlockPos(entity.posX, entity.posY, entity.posZ);
        if (target.isShearable(stack, entity.world, pos)) {
            Random rand = new Random();
            List<ItemStack> drops = new ArrayList<>(target.onSheared(stack, entity.world, pos,
                    EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, stack)));
            for (ItemStack s : new ArrayList<>(drops)) drops.add(s.copy());
            if (!drops.isEmpty() && rand.nextBoolean()) {
                if (rand.nextBoolean()) drops.add(drops.get(rand.nextInt(drops.size())).copy());
                else drops.remove(rand.nextInt(drops.size()));
            }
            for (ItemStack s : drops) {
                EntityItem ei = entity.entityDropItem(s, 1.0F);
                if (ei == null) continue;
                ei.motionY += rand.nextFloat() * 0.05F;
                ei.motionX += (rand.nextFloat() - rand.nextFloat()) * 0.1F;
                ei.motionZ += (rand.nextFloat() - rand.nextFloat()) * 0.1F;
            }
            stack.damageItem(1, entity);
        }
        return true;
    }
}
