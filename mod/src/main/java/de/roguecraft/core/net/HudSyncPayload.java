package de.roguecraft.core.net;

import de.roguecraft.core.RogueCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Server → Client, mehrmals pro Sekunde: alles, was das HUD anzeigt. */
public record HudSyncPayload(
        int phase, int clockTicks, int durationTicks, int countdownTicks,
        String stageName, int stageNumber, int accent,
        Component nextLabel, int nextInTicks,
        int level, int xp, int xpNeeded, int gold, int kills, int chestPrice,
        List<Entry> weapons, List<Entry> items,
        boolean hasBoss, Component bossName, float bossHealth, float bossMaxHealth, boolean miniboss,
        int bossTimeLeft, int overtimeTicks) implements CustomPacketPayload {

    public static final Type<HudSyncPayload> TYPE = new Type<>(RogueCraft.id("hud_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HudSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.phase);
                buf.writeVarInt(p.clockTicks);
                buf.writeVarInt(p.durationTicks);
                buf.writeVarInt(p.countdownTicks);
                ByteBufCodecs.STRING_UTF8.encode(buf, p.stageName);
                buf.writeVarInt(p.stageNumber);
                buf.writeInt(p.accent);
                ComponentSerialization.STREAM_CODEC.encode(buf, p.nextLabel);
                buf.writeInt(p.nextInTicks);
                buf.writeVarInt(p.level);
                buf.writeVarInt(p.xp);
                buf.writeVarInt(p.xpNeeded);
                buf.writeVarInt(p.gold);
                buf.writeVarInt(p.kills);
                buf.writeVarInt(p.chestPrice);
                Entry.LIST_CODEC.encode(buf, p.weapons);
                Entry.LIST_CODEC.encode(buf, p.items);
                buf.writeBoolean(p.hasBoss);
                ComponentSerialization.STREAM_CODEC.encode(buf, p.bossName);
                buf.writeFloat(p.bossHealth);
                buf.writeFloat(p.bossMaxHealth);
                buf.writeBoolean(p.miniboss);
                buf.writeInt(p.bossTimeLeft);
                buf.writeVarInt(p.overtimeTicks);
            },
            buf -> new HudSyncPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    ByteBufCodecs.STRING_UTF8.decode(buf), buf.readVarInt(), buf.readInt(),
                    ComponentSerialization.STREAM_CODEC.decode(buf), buf.readInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    Entry.LIST_CODEC.decode(buf), Entry.LIST_CODEC.decode(buf),
                    buf.readBoolean(), ComponentSerialization.STREAM_CODEC.decode(buf), buf.readFloat(), buf.readFloat(), buf.readBoolean(),
                    buf.readInt(), buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
