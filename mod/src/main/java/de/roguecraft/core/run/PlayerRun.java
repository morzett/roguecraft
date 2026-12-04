package de.roguecraft.core.run;

import de.roguecraft.core.content.RunItem;
import de.roguecraft.core.content.Stat;
import de.roguecraft.core.content.Weapon;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Alles, was ein Spieler in einem Run sammelt: Level, Seelenfunken, Gold, Waffen, Items, Werte. */
public final class PlayerRun {
    public static final int WEAPON_SLOTS = 2;
    public static final int START_REROLLS = 2;

    public static final class WeaponSlot {
        public final Weapon weapon;
        public int level;
        public int cooldown;
        public double damageDealt;

        WeaponSlot(Weapon weapon, int level) {
            this.weapon = weapon;
            this.level = level;
        }
    }

    public int level = 1;
    public int xp;
    public int gold;
    public int goldEarned;
    public int kills;
    public double damageDealt;
    public int pendingLevelUps;
    public int rerolls = START_REROLLS;
    public final List<WeaponSlot> weapons = new ArrayList<>();
    public final Map<RunItem, Integer> items = new EnumMap<>(RunItem.class);
    public final Map<Stat, Double> bonus = new EnumMap<>(Stat.class);

    /** Aktuelles Level-Up-Angebot (wird nicht gespeichert, sondern bei Bedarf neu gewürfelt). */
    public List<Card> offer;
    /** Teilweise geheilte Lebenspunkte aus der Regeneration. */
    public double regenBuffer;

    public double stat(Stat s) {
        return bonus.getOrDefault(s, 0.0);
    }

    public void addStat(Stat s, double v) {
        bonus.merge(s, v, Double::sum);
    }

    public WeaponSlot weapon(Weapon w) {
        for (WeaponSlot slot : weapons) if (slot.weapon == w) return slot;
        return null;
    }

    public int weaponLevel(Weapon w) {
        WeaponSlot s = weapon(w);
        return s == null ? 0 : s.level;
    }

    public void addWeapon(Weapon w) {
        if (weapon(w) == null && weapons.size() < WEAPON_SLOTS) weapons.add(new WeaponSlot(w, 1));
    }

    public int itemCount() {
        int n = 0;
        for (int c : items.values()) n += c;
        return n;
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putInt("level", level);
        t.putInt("xp", xp);
        t.putInt("gold", gold);
        t.putInt("goldEarned", goldEarned);
        t.putInt("kills", kills);
        t.putDouble("damage", damageDealt);
        t.putInt("pending", pendingLevelUps);
        t.putInt("rerolls", rerolls);
        ListTag ws = new ListTag();
        for (WeaponSlot s : weapons) {
            CompoundTag w = new CompoundTag();
            w.putString("id", s.weapon.id);
            w.putInt("level", s.level);
            w.putDouble("damage", s.damageDealt);
            ws.add(w);
        }
        t.put("weapons", ws);
        CompoundTag it = new CompoundTag();
        items.forEach((k, v) -> it.putInt(k.id, v));
        t.put("items", it);
        CompoundTag st = new CompoundTag();
        bonus.forEach((k, v) -> st.putDouble(k.id, v));
        t.put("stats", st);
        return t;
    }

    public static PlayerRun load(CompoundTag t) {
        PlayerRun p = new PlayerRun();
        p.level = t.getInt("level");
        p.xp = t.getInt("xp");
        p.gold = t.getInt("gold");
        p.goldEarned = t.getInt("goldEarned");
        p.kills = t.getInt("kills");
        p.damageDealt = t.getDouble("damage");
        p.pendingLevelUps = t.getInt("pending");
        p.rerolls = t.getInt("rerolls");
        for (Tag e : t.getList("weapons", Tag.TAG_COMPOUND)) {
            CompoundTag w = (CompoundTag) e;
            Weapon weapon = Weapon.byId(w.getString("id"));
            if (weapon != null) {
                WeaponSlot slot = new WeaponSlot(weapon, w.getInt("level"));
                slot.damageDealt = w.getDouble("damage");
                p.weapons.add(slot);
            }
        }
        CompoundTag it = t.getCompound("items");
        for (String k : it.getAllKeys()) {
            RunItem item = RunItem.byId(k);
            if (item != null) p.items.put(item, it.getInt(k));
        }
        CompoundTag st = t.getCompound("stats");
        for (String k : st.getAllKeys()) {
            Stat s = Stat.byId(k);
            if (s != null) p.bonus.put(s, st.getDouble(k));
        }
        if (p.level < 1) p.level = 1;
        return p;
    }
}
