package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.EWConfig;
import com.google.common.collect.Multimap;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class ItemExtendedFishingRod extends ItemFishingRod {
    public ItemExtendedFishingRod() {
        setMaxDamage((int) (getMaxDamage() * EWConfig.increaseFishingRodDurability));
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.fishEntity != null) {
            stack.damageItem(player.fishEntity.handleHookRetraction(), player);
            player.swingArm(hand);
            world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_BOBBER_RETRIEVE, SoundCategory.NEUTRAL, 1.0F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        } else {
            world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_BOBBER_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
            if (!world.isRemote) {
                EntityFishHook hook = new EntityFishHook(world, player);
                // 1.7: fishing time * increaseFishingSpeed (0.8 = 20% faster); one lure level = 100 of ~350 ticks
                int lure = EnchantmentHelper.getFishingSpeedBonus(stack) + Math.round((1F - EWConfig.increaseFishingSpeed) * 3.5F);
                if (lure > 0) hook.setLureSpeed(lure);
                int luck = EnchantmentHelper.getFishingLuckBonus(stack);
                if (luck > 0) hook.setLuck(luck);
                hook.motionX *= EWConfig.increaseFishHookThrowSpeed;
                hook.motionY *= EWConfig.increaseFishHookThrowSpeed;
                hook.motionZ *= EWConfig.increaseFishHookThrowSpeed;
                world.spawnEntity(hook);
            }
            player.swingArm(hand);
            player.addStat(StatList.getObjectUseStats(this));
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        return EWItems.reach(super.getAttributeModifiers(slot, stack), slot);
    }
}
