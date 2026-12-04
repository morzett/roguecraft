package de.roguecraft.core.content;

import net.minecraft.network.chat.Component;

/** Waffen eines Runs. Das Schwert führt man selbst, die anderen lösen automatisch aus. */
public enum Weapon {
    IRON_SWORD("iron_sword", false, "item:minecraft:iron_sword"),
    SOUL_BLADES("soul_blades", true, "gui:star"),
    SOUL_BOLT("soul_bolt", true, "gui:soul");

    public static final int MAX_LEVEL = 8;

    public final String id;
    public final boolean auto;
    public final String icon;

    Weapon(String id, boolean auto, String icon) {
        this.id = id;
        this.auto = auto;
        this.icon = icon;
    }

    public Component displayName() {
        return Component.translatable("roguecraft.weapon." + id);
    }

    // --- Werte pro Stufe ---------------------------------------------------

    /** Schwert: Bonus auf Nahkampfschaden pro Stufe über 1. */
    public static double swordDamageBonus(int level) {
        return 0.12 * (level - 1);
    }

    public static double swordSpeedBonus(int level) {
        return 0.04 * (level - 1);
    }

    public static float bladesDamage(int level) {
        return 3.0f + 1.5f * (level - 1);
    }

    public static double bladesRadius(int level) {
        return 2.5 + 0.15 * (level - 1);
    }

    public static int bladesCount(int level) {
        return 2 + level / 3;
    }

    public static float boltDamage(int level) {
        return 8.0f + 3.0f * (level - 1);
    }

    public static int boltCooldownTicks(int level) {
        return Math.max(16, 50 - 4 * (level - 1));
    }

    public static int boltTargets(int level) {
        return 1 + (level - 1) / 2;
    }

    /** Beschreibung für eine neue Waffe. */
    public Component newDescription() {
        return switch (this) {
            case IRON_SWORD -> Component.translatable("roguecraft.weapon.iron_sword.desc");
            case SOUL_BLADES -> Component.translatable("roguecraft.weapon.soul_blades.desc",
                    bladesCount(1), fmt(bladesRadius(1)), fmt(bladesDamage(1)));
            case SOUL_BOLT -> Component.translatable("roguecraft.weapon.soul_bolt.desc",
                    fmt(boltDamage(1)), fmt(boltCooldownTicks(1) / 20.0));
        };
    }

    /** Beschreibung des Upgrades von Stufe level auf level+1. */
    public Component upgradeDescription(int level) {
        int next = level + 1;
        return switch (this) {
            case IRON_SWORD -> Component.translatable("roguecraft.weapon.iron_sword.up",
                    Math.round(100 * (swordDamageBonus(next) - swordDamageBonus(level))),
                    Math.round(100 * (swordSpeedBonus(next) - swordSpeedBonus(level))));
            case SOUL_BLADES -> Component.translatable("roguecraft.weapon.soul_blades.up",
                    fmt(bladesDamage(level)), fmt(bladesDamage(next)), bladesCount(next));
            case SOUL_BOLT -> Component.translatable("roguecraft.weapon.soul_bolt.up",
                    fmt(boltDamage(level)), fmt(boltDamage(next)), boltTargets(next));
        };
    }

    private static String fmt(double v) {
        if (Math.abs(v - Math.round(v)) < 0.01) return Long.toString(Math.round(v));
        return String.format(java.util.Locale.GERMANY, "%.1f", v);
    }

    public static Weapon byId(String id) {
        for (Weapon w : values()) if (w.id.equals(id)) return w;
        return null;
    }
}
