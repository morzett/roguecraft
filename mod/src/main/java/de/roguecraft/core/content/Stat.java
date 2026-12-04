package de.roguecraft.core.content;

import net.minecraft.network.chat.Component;

/**
 * Alle Werte, die Items und Level-Up-Karten verbessern können.
 * Prozentwerte werden als Anteil gespeichert (0.08 = 8 %).
 */
public enum Stat {
    MAX_HEALTH("max_health", false, 10),
    DAMAGE("damage", true, 0.08),
    ATTACK_SPEED("attack_speed", true, 0.08),
    MOVE_SPEED("move_speed", true, 0.05),
    ARMOR("armor", false, 1),
    LUCK("luck", false, 0.5),
    MAGNET("magnet", false, 1.5),
    XP_GAIN("xp_gain", true, 0.10),
    REGEN("regen", false, 0.25),
    CRIT("crit", true, 0.04),
    LIFESTEAL("lifesteal", false, 1),
    EXPLODE("explode", true, 0.05);

    public final String id;
    public final boolean percent;
    /** Grundwert einer Level-Up-Karte (gewöhnlich). */
    public final double cardValue;

    Stat(String id, boolean percent, double cardValue) {
        this.id = id;
        this.percent = percent;
        this.cardValue = cardValue;
    }

    /** Stats, die als Level-Up-Karte auftauchen können. */
    public static final Stat[] CARD_STATS = {MAX_HEALTH, DAMAGE, ATTACK_SPEED, MOVE_SPEED, ARMOR, LUCK, MAGNET, XP_GAIN, REGEN, CRIT};

    public String formatValue(double v) {
        if (percent) return "+" + Math.round(v * 100) + " %";
        if (Math.abs(v - Math.round(v)) < 0.01) return "+" + Math.round(v);
        return "+" + String.format(java.util.Locale.GERMANY, "%.1f", v);
    }

    /** z. B. "+8 % Schaden" */
    public Component describe(double v) {
        return Component.translatable("roguecraft.stat." + id, formatValue(v));
    }

    public Component cardName() {
        return Component.translatable("roguecraft.card.stat." + id);
    }

    public static Stat byId(String id) {
        for (Stat s : values()) if (s.id.equals(id)) return s;
        return null;
    }
}
