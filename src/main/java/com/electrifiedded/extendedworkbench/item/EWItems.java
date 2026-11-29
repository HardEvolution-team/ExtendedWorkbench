package com.electrifiedded.extendedworkbench.item;

import com.electrifiedded.extendedworkbench.EWConfig;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;

import java.util.UUID;

/** Shared helpers: the 1.7 coremod made every Extended Workbench item reach further; 1.12 has a reach attribute. */
public final class EWItems {
    private EWItems() {}

    public static final UUID REACH_UUID = UUID.fromString("6c3b2f0e-8f53-4c1e-9a77-2f3e0b1d5a10");

    public static Multimap<String, AttributeModifier> reach(Multimap<String, AttributeModifier> base, EntityEquipmentSlot slot) {
        if (slot != EntityEquipmentSlot.MAINHAND || !EWConfig.extendReach || EWConfig.increaseToolReach == 1F) return base;
        Multimap<String, AttributeModifier> m = HashMultimap.create(base);
        m.put(EntityPlayer.REACH_DISTANCE.getName(), new AttributeModifier(REACH_UUID, "Extended reach", EWConfig.increaseToolReach - 1F, 1));
        return m;
    }
}
