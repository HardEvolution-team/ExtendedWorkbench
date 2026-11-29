package com.electrifiedded.extendedworkbench;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/** The 1.7 ExtendedWorkbench.cfg options plus the hard-coded 1.7 "extendedValues", now configurable. */
public final class EWConfig {
    private EWConfig() {}

    public static boolean extendReach = true;
    /** 0 off, 1 swords only, 2 all tools (client only) */
    public static int biggerTools = 2;

    public static float increaseToolReach = 1.5F;
    public static float increaseSwordDurability = 1.5F;
    public static float increaseSwordMiningSpeed = 1.5F;
    public static float increaseSwordDamage = 2.0F;
    public static float increaseToolDurability = 2.0F;
    public static float increaseToolPower = 2.0F;
    public static float increaseToolAttackDamage = 1.2F;
    public static float increaseHoeDurability = 2.0F;
    public static float increaseBowDurability = 1.5F;
    public static float increaseBowStrength = 1.5F;
    public static float increaseBowTime = 1.2F;
    public static float increaseBowDamage = 1.5F;
    public static float increaseArmorDurability = 1.5F;
    public static float increaseFishHookThrowSpeed = 1.5F;
    public static float increaseFishingSpeed = 0.8F;
    public static float increaseFishingRodDurability = 1.5F;
    public static float chanceToCatchCookedFish = 0.5F;
    public static float increaseFlintAndSteelDurability = 1.5F;
    public static float increaseShearDurability = 1.5F;
    public static float increaseShearMiningSpeed = 1.5F;

    public static void load(File file) {
        Configuration c = new Configuration(file);
        extendReach = c.getBoolean("extendReach", "general", extendReach, "Extended items increase block reach while held (1.7: useCoremod).");
        biggerTools = c.getInt("biggerTools", "client", biggerTools, 0, 2, "Render tools bigger: 0 off, 1 swords only, 2 all tools.");
        String v = "values";
        increaseToolReach = f(c, v, "increaseToolReach", increaseToolReach);
        increaseSwordDurability = f(c, v, "increaseSwordDurability", increaseSwordDurability);
        increaseSwordMiningSpeed = f(c, v, "increaseSwordMiningSpeed", increaseSwordMiningSpeed);
        increaseSwordDamage = f(c, v, "increaseSwordDamage", increaseSwordDamage);
        increaseToolDurability = f(c, v, "increaseToolDurability", increaseToolDurability);
        increaseToolPower = f(c, v, "increaseToolPower", increaseToolPower);
        increaseToolAttackDamage = f(c, v, "increaseToolAttackDamage", increaseToolAttackDamage);
        increaseHoeDurability = f(c, v, "increaseHoeDurability", increaseHoeDurability);
        increaseBowDurability = f(c, v, "increaseBowDurability", increaseBowDurability);
        increaseBowStrength = f(c, v, "increaseBowStrength", increaseBowStrength);
        increaseBowTime = f(c, v, "increaseBowTime", increaseBowTime);
        increaseBowDamage = f(c, v, "increaseBowDamage", increaseBowDamage);
        increaseArmorDurability = f(c, v, "increaseArmorDurability", increaseArmorDurability);
        increaseFishHookThrowSpeed = f(c, v, "increaseFishHookThrowSpeed", increaseFishHookThrowSpeed);
        increaseFishingSpeed = f(c, v, "increaseFishingSpeed", increaseFishingSpeed);
        increaseFishingRodDurability = f(c, v, "increaseFishingRodDurability", increaseFishingRodDurability);
        chanceToCatchCookedFish = f(c, v, "chanceToCatchCookedFish", chanceToCatchCookedFish);
        increaseFlintAndSteelDurability = f(c, v, "increaseFlintAndSteelDurability", increaseFlintAndSteelDurability);
        increaseShearDurability = f(c, v, "increaseShearDurability", increaseShearDurability);
        increaseShearMiningSpeed = f(c, v, "increaseShearMiningSpeed", increaseShearMiningSpeed);
        if (c.hasChanged()) c.save();
    }

    private static float f(Configuration c, String cat, String name, float def) {
        return c.getFloat(name, cat, def, 0.05F, 100F, "");
    }
}
