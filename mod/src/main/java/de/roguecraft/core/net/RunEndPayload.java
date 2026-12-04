package de.roguecraft.core.net;

import de.roguecraft.core.RogueCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Server → Client: der Run ist vorbei. Der Client zeigt die Zusammenfassung. */
public record RunEndPayload(boolean victory, int totalTicks, int kills, int level, int goldEarned, int bosses, int damage,
                            String stageName, List<Entry> weapons, List<Entry> items,
                            Component topWeapon, int topWeaponDamage) implements CustomPacketPayload {
    public static final Type<RunEndPayload> TYPE = new Type<>(RogueCraft.id("run_end"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RunEndPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.victory);
                buf.writeVarInt(p.totalTicks);
                buf.writeVarInt(p.kills);
                buf.writeVarInt(p.level);
                buf.writeVarInt(p.goldEarned);
                buf.writeVarInt(p.bosses);
                buf.writeVarInt(p.damage);
                ByteBufCodecs.STRING_UTF8.encode(buf, p.stageName);
                Entry.LIST_CODEC.encode(buf, p.weapons);
                Entry.LIST_CODEC.encode(buf, p.items);
                ComponentSerialization.STREAM_CODEC.encode(buf, p.topWeapon);
                buf.writeVarInt(p.topWeaponDamage);
            },
            buf -> new RunEndPayload(buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), ByteBufCodecs.STRING_UTF8.decode(buf),
                    Entry.LIST_CODEC.decode(buf), Entry.LIST_CODEC.decode(buf),
                    ComponentSerialization.STREAM_CODEC.decode(buf), buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
