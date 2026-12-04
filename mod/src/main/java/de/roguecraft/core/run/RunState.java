package de.roguecraft.core.run;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Zustand des laufenden Runs, gespeichert in der Welt (data/roguecraft_run.dat). */
public final class RunState extends SavedData {
    public enum Phase { NONE, COUNTDOWN, STAGE, BOSS, OVERTIME, ENDING, ENDED }

    public static final class LootChest {
        public final BlockPos pos;
        public final boolean free;
        @Nullable public UUID label;

        public LootChest(BlockPos pos, boolean free) {
            this.pos = pos;
            this.free = free;
        }
    }

    public Phase phase = Phase.NONE;
    public ResourceLocation stage = StageLoader.FOREST;
    /** Ticks seit Start der Stage-Uhr (ohne Countdown). */
    public int clock;
    public int phaseTicks;
    public int totalTicks;
    public int nextEvent;
    public double spawnBudget;
    public boolean victory;
    public int bossesDefeated;
    public int chestsOpened;
    public int chestTimer;
    @Nullable public UUID boss;
    @Nullable public UUID miniboss;
    public final List<LootChest> chests = new ArrayList<>();
    public final Map<UUID, PlayerRun> players = new HashMap<>();

    public static RunState get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(new SavedData.Factory<>(RunState::new, RunState::load), "roguecraft_run");
    }

    public boolean isRunning() {
        return phase == Phase.COUNTDOWN || phase == Phase.STAGE || phase == Phase.BOSS || phase == Phase.OVERTIME;
    }

    public boolean isFighting() {
        return phase == Phase.STAGE || phase == Phase.BOSS || phase == Phase.OVERTIME;
    }

    public PlayerRun player(UUID id) {
        return players.computeIfAbsent(id, k -> new PlayerRun());
    }

    @Nullable
    public LootChest chestAt(BlockPos pos) {
        for (LootChest c : chests) if (c.pos.equals(pos)) return c;
        return null;
    }

    public void reset() {
        phase = Phase.NONE;
        clock = phaseTicks = totalTicks = nextEvent = chestsOpened = chestTimer = bossesDefeated = 0;
        spawnBudget = 0;
        victory = false;
        boss = miniboss = null;
        chests.clear();
        players.clear();
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider registries) {
        t.putString("phase", phase.name());
        t.putString("stage", stage.toString());
        t.putInt("clock", clock);
        t.putInt("phaseTicks", phaseTicks);
        t.putInt("totalTicks", totalTicks);
        t.putInt("nextEvent", nextEvent);
        t.putDouble("spawnBudget", spawnBudget);
        t.putBoolean("victory", victory);
        t.putInt("bosses", bossesDefeated);
        t.putInt("chestsOpened", chestsOpened);
        t.putInt("chestTimer", chestTimer);
        if (boss != null) t.putUUID("boss", boss);
        if (miniboss != null) t.putUUID("miniboss", miniboss);
        ListTag cl = new ListTag();
        for (LootChest c : chests) {
            CompoundTag ct = new CompoundTag();
            ct.putLong("pos", c.pos.asLong());
            ct.putBoolean("free", c.free);
            if (c.label != null) ct.putUUID("label", c.label);
            cl.add(ct);
        }
        t.put("chests", cl);
        CompoundTag ps = new CompoundTag();
        players.forEach((id, p) -> ps.put(id.toString(), p.save()));
        t.put("players", ps);
        return t;
    }

    public static RunState load(CompoundTag t, HolderLookup.Provider registries) {
        RunState s = new RunState();
        try {
            s.phase = Phase.valueOf(t.getString("phase"));
        } catch (IllegalArgumentException e) {
            s.phase = Phase.NONE;
        }
        ResourceLocation stage = ResourceLocation.tryParse(t.getString("stage"));
        if (stage != null) s.stage = stage;
        s.clock = t.getInt("clock");
        s.phaseTicks = t.getInt("phaseTicks");
        s.totalTicks = t.getInt("totalTicks");
        s.nextEvent = t.getInt("nextEvent");
        s.spawnBudget = t.getDouble("spawnBudget");
        s.victory = t.getBoolean("victory");
        s.bossesDefeated = t.getInt("bosses");
        s.chestsOpened = t.getInt("chestsOpened");
        s.chestTimer = t.getInt("chestTimer");
        if (t.hasUUID("boss")) s.boss = t.getUUID("boss");
        if (t.hasUUID("miniboss")) s.miniboss = t.getUUID("miniboss");
        for (Tag e : t.getList("chests", Tag.TAG_COMPOUND)) {
            CompoundTag ct = (CompoundTag) e;
            LootChest c = new LootChest(BlockPos.of(ct.getLong("pos")), ct.getBoolean("free"));
            if (ct.hasUUID("label")) c.label = ct.getUUID("label");
            s.chests.add(c);
        }
        CompoundTag ps = t.getCompound("players");
        for (String k : ps.getAllKeys()) {
            try {
                s.players.put(UUID.fromString(k), PlayerRun.load(ps.getCompound(k)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return s;
    }
}
