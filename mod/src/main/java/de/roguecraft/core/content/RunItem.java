package de.roguecraft.core.content;

import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/**
 * Items aus Lootkisten. Sie sind unbegrenzt stapelbar; jeder Stapel gibt den Wert erneut.
 * Icons: "item:<id>" zeigt ein Minecraft-Item, "gui:<name>" ein Icon aus dem Design-Sheet.
 */
public enum RunItem {
    IRON_HEART("iron_heart", "gui:heart", Rarity.COMMON, Stat.MAX_HEALTH, 15),
    FEATHER("feather", "item:minecraft:feather", Rarity.COMMON, Stat.MOVE_SPEED, 0.06),
    WHETSTONE("whetstone", "item:minecraft:flint", Rarity.COMMON, Stat.DAMAGE, 0.08),
    ARMOR_PLATE("armor_plate", "item:minecraft:iron_chestplate", Rarity.COMMON, Stat.ARMOR, 2),
    SOUL_MAGNET("soul_magnet", "item:minecraft:compass", Rarity.COMMON, Stat.MAGNET, 2),
    CLOCK_SPRING("clock_spring", "item:minecraft:clock", Rarity.UNCOMMON, Stat.ATTACK_SPEED, 0.10),
    CLOVER("clover", "item:minecraft:fern", Rarity.UNCOMMON, Stat.LUCK, 1),
    WISDOM_BOOK("wisdom_book", "item:minecraft:book", Rarity.UNCOMMON, Stat.XP_GAIN, 0.15),
    MOSS_HEART("moss_heart", "item:minecraft:glow_berries", Rarity.UNCOMMON, Stat.REGEN, 0.3),
    VAMPIRE_FANG("vampire_fang", "item:minecraft:ghast_tear", Rarity.RARE, Stat.LIFESTEAL, 1),
    CRIT_LENS("crit_lens", "item:minecraft:spyglass", Rarity.RARE, Stat.CRIT, 0.06),
    EMBER_STONE("ember_stone", "item:minecraft:fire_charge", Rarity.EPIC, Stat.EXPLODE, 0.08);

    public final String id;
    public final String icon;
    public final Rarity rarity;
    public final Stat stat;
    public final double value;

    RunItem(String id, String icon, Rarity rarity, Stat stat, double value) {
        this.id = id;
        this.icon = icon;
        this.rarity = rarity;
        this.stat = stat;
        this.value = value;
    }

    public Component displayName() {
        return Component.translatable("roguecraft.item." + id);
    }

    /** Würfelt ein Item: zuerst die Seltenheit, dann ein Item dieser (oder der nächstniedrigeren) Stufe. */
    public static RunItem roll(RandomSource random, double luck) {
        Rarity rarity = Rarity.roll(random, luck);
        for (int r = rarity.ordinal(); r >= 0; r--) {
            List<RunItem> pool = new ArrayList<>();
            for (RunItem item : values()) if (item.rarity.ordinal() == r) pool.add(item);
            if (!pool.isEmpty()) return pool.get(random.nextInt(pool.size()));
        }
        return IRON_HEART;
    }

    public static RunItem byId(String id) {
        for (RunItem i : values()) if (i.id.equals(id)) return i;
        return null;
    }
}
