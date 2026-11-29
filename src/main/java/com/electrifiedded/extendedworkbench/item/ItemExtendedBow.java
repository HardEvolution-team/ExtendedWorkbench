package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.EWConfig;
import com.google.common.collect.Multimap;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArrow;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class ItemExtendedBow extends ItemBow {
    public ItemExtendedBow() {
        setMaxDamage((int) (getMaxDamage() * EWConfig.increaseBowDurability));
        setFull3D();
        // ticks the bow has been drawn (the vanilla "pull" property only works for Items.BOW)
        addPropertyOverride(new ResourceLocation("extendedworkbench", "pull_ticks"), (stack, world, entity) ->
                entity != null && entity.isHandActive() && entity.getActiveItemStack() == stack ? stack.getMaxItemUseDuration() - entity.getItemInUseCount() : 0);
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase living, int timeLeft) {
        if (!(living instanceof EntityPlayer p)) return;
        boolean inf = p.capabilities.isCreativeMode || EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY, stack) > 0;
        ItemStack ammo = findAmmo(p);
        int i = getMaxItemUseDuration(stack) - timeLeft;
        i = ForgeEventFactory.onArrowLoose(stack, world, p, i, !ammo.isEmpty() || inf);
        if (i < 0) return;
        if (ammo.isEmpty() && !inf) return;
        if (ammo.isEmpty()) ammo = new ItemStack(Items.ARROW);
        // 1.7 Extended Workbench: slower draw, a "super charge" after a long draw, stronger and harder hitting arrows
        i = (int) (i / EWConfig.increaseBowTime);
        float f = i / 20.0F;
        f = (f * f + f * 2.0F) / 3.0F;
        if (f < 0.1 * EWConfig.increaseBowTime) return;
        boolean superCharge = false;
        if (f > 1.0F) {
            if (f > 9.0F) superCharge = true;
            f = 1.0F;
        }
        boolean noConsume = p.capabilities.isCreativeMode || (ammo.getItem() instanceof ItemArrow a && a.isInfinite(ammo, stack, p));
        if (!world.isRemote) {
            ItemArrow ia = ammo.getItem() instanceof ItemArrow a ? a : (ItemArrow) Items.ARROW;
            EntityArrow arrow = ia.createArrow(world, ammo, p);
            arrow.shoot(p, p.rotationPitch, p.rotationYaw, 0.0F, f * 3.0F * (superCharge ? 2.0F : EWConfig.increaseBowStrength), 1.0F);
            if (f >= 1.0F) arrow.setIsCritical(true);
            int power = EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, stack);
            if (power > 0) arrow.setDamage(arrow.getDamage() + power * 0.5D + 0.5D);
            int punch = EnchantmentHelper.getEnchantmentLevel(Enchantments.PUNCH, stack);
            if (punch > 0) arrow.setKnockbackStrength(punch);
            if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FLAME, stack) > 0) arrow.setFire(100);
            arrow.setDamage(arrow.getDamage() * EWConfig.increaseBowDamage);
            stack.damageItem(1, p);
            if (noConsume || p.capabilities.isCreativeMode && (ammo.getItem() == Items.SPECTRAL_ARROW || ammo.getItem() == Items.TIPPED_ARROW))
                arrow.pickupStatus = EntityArrow.PickupStatus.CREATIVE_ONLY;
            world.spawnEntity(arrow);
        }
        world.playSound(null, p.posX, p.posY, p.posZ, SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
        if (!noConsume && !p.capabilities.isCreativeMode) {
            ammo.shrink(1);
            if (ammo.isEmpty()) p.inventory.deleteStack(ammo);
        }
        p.addStat(StatList.getObjectUseStats(this));
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        return EWItems.reach(super.getAttributeModifiers(slot, stack), slot);
    }
}
