package de.roguecraft.core.run;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import java.util.ArrayList;
import java.util.List;

/** Eine Stage, geladen aus data/<namespace>/roguecraft_stages/<name>.json. */
public final class StageDef {
    public record EnemyEntry(ResourceLocation entity, int weight, int fromSeconds, int xp, int gold) {}

    public enum EventType { WAVE, MINIBOSS }

    public record StageEvent(int time, EventType type, String label, List<ResourceLocation> entities, int count,
                             String name, float health, int xp, int gold) {}

    public final ResourceLocation id;
    public String name = "Wald";
    public int stageNumber = 1;
    public int accentColor = 0x9BDB63;
    public int durationSeconds = 600;
    public int countdownSeconds = 5;
    public int borderSize = 300;

    public int maxEnemies = 60;
    public double ringMin = 18, ringMax = 30, leashDistance = 48;
    public double spawnRateStart = 0.6, spawnRateEnd = 2.6;
    public double eliteChance = 0.06;
    public int eliteFromSeconds = 60;

    public double healthPerMinute = 0.10, healthPerLevel = 0.03, damageBase = 2.0, damagePerMinute = 0.06;
    public double xpBase = 10, xpFactor = 6, xpExponent = 1.35;

    public final List<EnemyEntry> enemies = new ArrayList<>();
    public final List<StageEvent> events = new ArrayList<>();

    public ResourceLocation bossEntity = ResourceLocation.parse("mowziesmobs:ferrous_wroughtnaut");
    public double bossHealthMultiplier = 2.0;
    public ResourceLocation bossFallback = ResourceLocation.parse("minecraft:evoker");
    public String bossFallbackName = "Der Seelenrufer";
    public float bossFallbackHealth = 320;
    public int bossTimeLimitSeconds = 180;
    public double bossSpawnRateMultiplier = 0.35;
    public double overtimeSpawnPerMinute = 0.6, overtimeDamagePerMinute = 0.4;

    public int chestsInitial = 10, chestsMax = 14, chestRespawnSeconds = 90, chestBasePrice = 15, chestPriceStep = 10;

    public StageDef(ResourceLocation id) {
        this.id = id;
    }

    public int durationTicks() {
        return durationSeconds * 20;
    }

    /** Benötigte Seelenfunken für den Schritt von level auf level+1. */
    public int xpForLevel(int level) {
        return (int) Math.round(xpBase + xpFactor * Math.pow(Math.max(0, level - 1), xpExponent));
    }

    public static StageDef parse(ResourceLocation id, JsonObject json) {
        StageDef d = new StageDef(id);
        d.name = GsonHelper.getAsString(json, "name", d.name);
        d.stageNumber = GsonHelper.getAsInt(json, "stage_number", d.stageNumber);
        d.accentColor = parseColor(GsonHelper.getAsString(json, "accent_color", "#9BDB63"));
        d.durationSeconds = GsonHelper.getAsInt(json, "duration_seconds", d.durationSeconds);
        d.countdownSeconds = GsonHelper.getAsInt(json, "countdown_seconds", d.countdownSeconds);
        d.borderSize = GsonHelper.getAsInt(json, "border_size", d.borderSize);

        JsonObject sp = GsonHelper.getAsJsonObject(json, "spawning", new JsonObject());
        d.maxEnemies = GsonHelper.getAsInt(sp, "max_enemies", d.maxEnemies);
        d.ringMin = GsonHelper.getAsDouble(sp, "ring_min", d.ringMin);
        d.ringMax = GsonHelper.getAsDouble(sp, "ring_max", d.ringMax);
        d.leashDistance = GsonHelper.getAsDouble(sp, "leash_distance", d.leashDistance);
        d.spawnRateStart = GsonHelper.getAsDouble(sp, "spawns_per_second_start", d.spawnRateStart);
        d.spawnRateEnd = GsonHelper.getAsDouble(sp, "spawns_per_second_end", d.spawnRateEnd);
        d.eliteChance = GsonHelper.getAsDouble(sp, "elite_chance", d.eliteChance);
        d.eliteFromSeconds = GsonHelper.getAsInt(sp, "elite_from_seconds", d.eliteFromSeconds);

        JsonObject sc = GsonHelper.getAsJsonObject(json, "scaling", new JsonObject());
        d.healthPerMinute = GsonHelper.getAsDouble(sc, "health_per_minute", d.healthPerMinute);
        d.healthPerLevel = GsonHelper.getAsDouble(sc, "health_per_player_level", d.healthPerLevel);
        d.damageBase = GsonHelper.getAsDouble(sc, "damage_base", d.damageBase);
        d.damagePerMinute = GsonHelper.getAsDouble(sc, "damage_per_minute", d.damagePerMinute);

        JsonObject xp = GsonHelper.getAsJsonObject(json, "xp_curve", new JsonObject());
        d.xpBase = GsonHelper.getAsDouble(xp, "base", d.xpBase);
        d.xpFactor = GsonHelper.getAsDouble(xp, "factor", d.xpFactor);
        d.xpExponent = GsonHelper.getAsDouble(xp, "exponent", d.xpExponent);

        for (JsonElement e : GsonHelper.getAsJsonArray(json, "enemies", new JsonArray())) {
            JsonObject o = e.getAsJsonObject();
            d.enemies.add(new EnemyEntry(ResourceLocation.parse(GsonHelper.getAsString(o, "entity")),
                    GsonHelper.getAsInt(o, "weight", 1), GsonHelper.getAsInt(o, "from", 0),
                    GsonHelper.getAsInt(o, "xp", 3), GsonHelper.getAsInt(o, "gold", 1)));
        }

        for (JsonElement e : GsonHelper.getAsJsonArray(json, "events", new JsonArray())) {
            JsonObject o = e.getAsJsonObject();
            EventType type = "miniboss".equals(GsonHelper.getAsString(o, "type", "wave")) ? EventType.MINIBOSS : EventType.WAVE;
            List<ResourceLocation> ents = new ArrayList<>();
            if (o.has("entities")) {
                for (JsonElement x : GsonHelper.getAsJsonArray(o, "entities")) ents.add(ResourceLocation.parse(x.getAsString()));
            }
            if (o.has("entity")) ents.add(ResourceLocation.parse(GsonHelper.getAsString(o, "entity")));
            d.events.add(new StageEvent(GsonHelper.getAsInt(o, "time"), type, GsonHelper.getAsString(o, "label", ""),
                    ents, GsonHelper.getAsInt(o, "count", 1), GsonHelper.getAsString(o, "name", ""),
                    GsonHelper.getAsFloat(o, "health", 0), GsonHelper.getAsInt(o, "xp", 0), GsonHelper.getAsInt(o, "gold", 0)));
        }
        d.events.sort((a, b) -> Integer.compare(a.time(), b.time()));

        JsonObject boss = GsonHelper.getAsJsonObject(json, "boss", new JsonObject());
        d.bossEntity = ResourceLocation.parse(GsonHelper.getAsString(boss, "entity", d.bossEntity.toString()));
        d.bossHealthMultiplier = GsonHelper.getAsDouble(boss, "health_multiplier", d.bossHealthMultiplier);
        d.bossFallback = ResourceLocation.parse(GsonHelper.getAsString(boss, "fallback_entity", d.bossFallback.toString()));
        d.bossFallbackName = GsonHelper.getAsString(boss, "fallback_name", d.bossFallbackName);
        d.bossFallbackHealth = GsonHelper.getAsFloat(boss, "fallback_health", d.bossFallbackHealth);
        d.bossTimeLimitSeconds = GsonHelper.getAsInt(boss, "time_limit_seconds", d.bossTimeLimitSeconds);
        d.bossSpawnRateMultiplier = GsonHelper.getAsDouble(boss, "spawn_rate_multiplier", d.bossSpawnRateMultiplier);
        d.overtimeSpawnPerMinute = GsonHelper.getAsDouble(boss, "overtime_spawn_rate_per_minute", d.overtimeSpawnPerMinute);
        d.overtimeDamagePerMinute = GsonHelper.getAsDouble(boss, "overtime_damage_per_minute", d.overtimeDamagePerMinute);

        JsonObject ch = GsonHelper.getAsJsonObject(json, "chests", new JsonObject());
        d.chestsInitial = GsonHelper.getAsInt(ch, "initial", d.chestsInitial);
        d.chestsMax = GsonHelper.getAsInt(ch, "max", d.chestsMax);
        d.chestRespawnSeconds = GsonHelper.getAsInt(ch, "respawn_seconds", d.chestRespawnSeconds);
        d.chestBasePrice = GsonHelper.getAsInt(ch, "base_price", d.chestBasePrice);
        d.chestPriceStep = GsonHelper.getAsInt(ch, "price_step", d.chestPriceStep);
        return d;
    }

    private static int parseColor(String s) {
        try {
            return Integer.parseInt(s.replace("#", ""), 16);
        } catch (NumberFormatException e) {
            return 0x9BDB63;
        }
    }
}
