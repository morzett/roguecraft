package de.roguecraft.core.run;

import de.roguecraft.core.content.Rarity;
import de.roguecraft.core.content.Stat;
import de.roguecraft.core.content.Weapon;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Eine Karte in der Level-Up-Auswahl.
 * kind: "weapon_new", "weapon_up" oder "stat"; key: Waffen- bzw. Stat-ID.
 */
public record Card(String kind, String key, int rarity, double value, String icon,
                   Component title, Component tag, Component description) {

    public static final StreamCodec<RegistryFriendlyByteBuf, Card> STREAM_CODEC = StreamCodec.of(
            (buf, c) -> {
                ByteBufCodecs.STRING_UTF8.encode(buf, c.kind);
                ByteBufCodecs.STRING_UTF8.encode(buf, c.key);
                buf.writeVarInt(c.rarity);
                buf.writeDouble(c.value);
                ByteBufCodecs.STRING_UTF8.encode(buf, c.icon);
                ComponentSerialization.STREAM_CODEC.encode(buf, c.title);
                ComponentSerialization.STREAM_CODEC.encode(buf, c.tag);
                ComponentSerialization.STREAM_CODEC.encode(buf, c.description);
            },
            buf -> new Card(ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf), buf.readVarInt(),
                    buf.readDouble(), ByteBufCodecs.STRING_UTF8.decode(buf),
                    ComponentSerialization.STREAM_CODEC.decode(buf), ComponentSerialization.STREAM_CODEC.decode(buf),
                    ComponentSerialization.STREAM_CODEC.decode(buf)));

    public Rarity rarityEnum() {
        return Rarity.byIndex(rarity);
    }

    public static Card newWeapon(Weapon w) {
        return new Card("weapon_new", w.id, Rarity.EPIC.ordinal(), 1, w.icon, w.displayName(),
                Component.translatable(w.auto ? "roguecraft.card.tag.new_auto_weapon" : "roguecraft.card.tag.new_weapon"),
                w.newDescription());
    }

    public static Card upgradeWeapon(Weapon w, int currentLevel) {
        return new Card("weapon_up", w.id, Rarity.RARE.ordinal(), 1, w.icon, w.displayName(),
                Component.translatable("roguecraft.card.tag.upgrade", currentLevel, currentLevel + 1),
                w.upgradeDescription(currentLevel));
    }

    public static Card stat(Stat s, Rarity rarity) {
        double v = s.cardValue * rarity.multiplier;
        return new Card("stat", s.id, rarity.ordinal(), v, statIcon(s), s.cardName(),
                Component.translatable("roguecraft.card.tag.stat"), s.describe(v));
    }

    public static String statIcon(Stat s) {
        return switch (s) {
            case MAX_HEALTH -> "gui:heart";
            case DAMAGE -> "item:minecraft:flint";
            case ATTACK_SPEED -> "item:minecraft:clock";
            case MOVE_SPEED -> "item:minecraft:feather";
            case ARMOR -> "item:minecraft:iron_chestplate";
            case LUCK -> "item:minecraft:fern";
            case MAGNET -> "gui:orb";
            case XP_GAIN -> "item:minecraft:book";
            case REGEN -> "item:minecraft:glow_berries";
            case CRIT -> "item:minecraft:spyglass";
            case LIFESTEAL -> "item:minecraft:ghast_tear";
            case EXPLODE -> "item:minecraft:fire_charge";
        };
    }
}
