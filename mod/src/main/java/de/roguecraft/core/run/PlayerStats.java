package de.roguecraft.core.run;

import de.roguecraft.core.RogueCraft;
import de.roguecraft.core.content.Stat;
import de.roguecraft.core.content.Weapon;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Überträgt die Run-Werte des Spielers auf Minecraft-Attribute. */
public final class PlayerStats {
    /** Startwerte des Wanderers. */
    public static final double BASE_HEALTH = 100;
    public static final double BASE_ARMOR = 2;
    public static final double BASE_REGEN = 0.3;
    public static final double BASE_MAGNET = 8;
    /** Passiv des Wanderers: +1 % Schaden pro Level. */
    public static final double PASSIVE_DAMAGE_PER_LEVEL = 0.01;

    private static final ResourceLocation HEALTH = RogueCraft.id("run_health");
    private static final ResourceLocation DAMAGE = RogueCraft.id("run_damage");
    private static final ResourceLocation SPEED = RogueCraft.id("run_attack_speed");
    private static final ResourceLocation MOVE = RogueCraft.id("run_move_speed");
    private static final ResourceLocation ARMOR = RogueCraft.id("run_armor");
    private static final ResourceLocation LUCK = RogueCraft.id("run_luck");

    private PlayerStats() {
    }

    /** Multiplikator für allen Schaden des Spielers (Nahkampf und Auto-Waffen). */
    public static double damageMultiplier(PlayerRun run) {
        return 1.0 + run.stat(Stat.DAMAGE) + PASSIVE_DAMAGE_PER_LEVEL * (run.level - 1);
    }

    public static double maxHealth(PlayerRun run) {
        return BASE_HEALTH + run.stat(Stat.MAX_HEALTH);
    }

    public static double magnet(PlayerRun run) {
        return BASE_MAGNET + run.stat(Stat.MAGNET);
    }

    public static double regen(PlayerRun run) {
        return BASE_REGEN + run.stat(Stat.REGEN);
    }

    public static void apply(ServerPlayer player, PlayerRun run) {
        float oldMax = player.getMaxHealth();
        int sword = Math.max(1, run.weaponLevel(Weapon.IRON_SWORD));
        double damage = damageMultiplier(run) * (1.0 + Weapon.swordDamageBonus(sword)) - 1.0;
        set(player, Attributes.MAX_HEALTH, HEALTH, maxHealth(run) - 20.0, AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.ATTACK_DAMAGE, DAMAGE, damage, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        set(player, Attributes.ATTACK_SPEED, SPEED, run.stat(Stat.ATTACK_SPEED) + Weapon.swordSpeedBonus(sword),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        set(player, Attributes.MOVEMENT_SPEED, MOVE, run.stat(Stat.MOVE_SPEED), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(player, Attributes.ARMOR, ARMOR, BASE_ARMOR + run.stat(Stat.ARMOR), AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.LUCK, LUCK, run.stat(Stat.LUCK), AttributeModifier.Operation.ADD_VALUE);
        float newMax = player.getMaxHealth();
        if (newMax > oldMax) player.heal(newMax - oldMax);
        if (player.getHealth() > newMax) player.setHealth(newMax);
    }

    /** Entfernt alle Run-Werte (z. B. wenn ein Run per Befehl beendet wird). */
    public static void clear(ServerPlayer player) {
        remove(player, Attributes.MAX_HEALTH, HEALTH);
        remove(player, Attributes.ATTACK_DAMAGE, DAMAGE);
        remove(player, Attributes.ATTACK_SPEED, SPEED);
        remove(player, Attributes.MOVEMENT_SPEED, MOVE);
        remove(player, Attributes.ARMOR, ARMOR);
        remove(player, Attributes.LUCK, LUCK);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    private static void set(ServerPlayer player, Holder<Attribute> attr, ResourceLocation id, double value, AttributeModifier.Operation op) {
        AttributeInstance inst = player.getAttribute(attr);
        if (inst != null) inst.addOrUpdateTransientModifier(new AttributeModifier(id, value, op));
    }

    private static void remove(ServerPlayer player, Holder<Attribute> attr, ResourceLocation id) {
        AttributeInstance inst = player.getAttribute(attr);
        if (inst != null) inst.removeModifier(id);
    }
}
