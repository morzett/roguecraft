package de.roguecraft.core.run;

import de.roguecraft.core.content.Rarity;
import de.roguecraft.core.content.Stat;
import de.roguecraft.core.content.Weapon;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/** Seelenfunken, Level-Ups und das Würfeln der Level-Up-Karten. */
public final class Leveling {
    private Leveling() {
    }

    /** Fügt Seelenfunken hinzu und gibt zurück, wie viele Level-Ups dabei entstanden sind. */
    public static int addXp(PlayerRun run, StageDef stage, int amount) {
        run.xp += amount;
        int ups = 0;
        int need = stage.xpForLevel(run.level);
        while (run.xp >= need) {
            run.xp -= need;
            run.level++;
            ups++;
            need = stage.xpForLevel(run.level);
        }
        run.pendingLevelUps += ups;
        return ups;
    }

    private record Candidate(Card card, double weight) {}

    /** Würfelt drei verschiedene Karten: neue Waffen, Waffen-Upgrades und Stat-Boni. */
    public static List<Card> rollOffer(PlayerRun run, RandomSource random, double luck) {
        List<Candidate> pool = new ArrayList<>();
        if (run.weapons.size() < PlayerRun.WEAPON_SLOTS) {
            for (Weapon w : Weapon.values()) {
                if (run.weapon(w) == null) pool.add(new Candidate(Card.newWeapon(w), 3.0));
            }
        }
        for (PlayerRun.WeaponSlot slot : run.weapons) {
            if (slot.level < Weapon.MAX_LEVEL) pool.add(new Candidate(Card.upgradeWeapon(slot.weapon, slot.level), 2.5));
        }
        for (Stat s : Stat.CARD_STATS) {
            pool.add(new Candidate(Card.stat(s, Rarity.roll(random, luck)), 1.0));
        }
        List<Card> result = new ArrayList<>();
        while (result.size() < 3 && !pool.isEmpty()) {
            double total = 0;
            for (Candidate c : pool) total += c.weight;
            double pick = random.nextDouble() * total;
            int index = pool.size() - 1;
            for (int i = 0; i < pool.size(); i++) {
                pick -= pool.get(i).weight;
                if (pick <= 0) {
                    index = i;
                    break;
                }
            }
            result.add(pool.remove(index).card);
        }
        return result;
    }

    /** Wendet eine gewählte Karte an. Gibt false zurück, wenn sie nicht (mehr) passt. */
    public static boolean apply(PlayerRun run, Card card) {
        switch (card.kind()) {
            case "weapon_new" -> {
                Weapon w = Weapon.byId(card.key());
                if (w == null || run.weapon(w) != null || run.weapons.size() >= PlayerRun.WEAPON_SLOTS) return false;
                run.addWeapon(w);
                return true;
            }
            case "weapon_up" -> {
                Weapon w = Weapon.byId(card.key());
                PlayerRun.WeaponSlot slot = w == null ? null : run.weapon(w);
                if (slot == null || slot.level >= Weapon.MAX_LEVEL) return false;
                slot.level++;
                return true;
            }
            case "stat" -> {
                Stat s = Stat.byId(card.key());
                if (s == null) return false;
                run.addStat(s, card.value());
                return true;
            }
            default -> {
                return false;
            }
        }
    }
}
