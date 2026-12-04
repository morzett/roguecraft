package de.roguecraft.core.content;

import net.minecraft.util.RandomSource;

/** Seltenheiten im Stil der Erze aus dem Design-Sheet. */
public enum Rarity {
    COMMON("common", 0xB4AFC0, 1, 1.0, 60),
    UNCOMMON("uncommon", 0x5FD35A, 2, 1.3, 25),
    RARE("rare", 0x4C8DF0, 3, 1.6, 10),
    EPIC("epic", 0xB163F0, 4, 2.0, 4),
    LEGENDARY("legendary", 0xF5A623, 4, 3.0, 1);

    public final String id;
    public final int color;
    public final int pips;
    public final double multiplier;
    private final int weight;

    Rarity(String id, int color, int pips, double multiplier, int weight) {
        this.id = id;
        this.color = color;
        this.pips = pips;
        this.multiplier = multiplier;
        this.weight = weight;
    }

    /** Würfelt eine Seltenheit. Glück macht die seltenen Stufen wahrscheinlicher. */
    public static Rarity roll(RandomSource random, double luck) {
        double[] weights = new double[values().length];
        double total = 0;
        for (Rarity r : values()) {
            double w = r.weight * (r.ordinal() == 0 ? 1.0 : 1.0 + 0.25 * Math.max(0, luck) * r.ordinal());
            weights[r.ordinal()] = w;
            total += w;
        }
        double pick = random.nextDouble() * total;
        for (Rarity r : values()) {
            pick -= weights[r.ordinal()];
            if (pick <= 0) return r;
        }
        return COMMON;
    }

    public static Rarity byIndex(int i) {
        return values()[Math.max(0, Math.min(values().length - 1, i))];
    }
}
