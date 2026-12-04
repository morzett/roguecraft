package de.roguecraft.core.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

/** Ein Eintrag für Waffen- oder Item-Leisten: ID, Icon, Zahl (Stufe/Anzahl) und ein Zusatzwert (Auto/Seltenheit). */
public record Entry(String id, String icon, int value, int extra) {
    public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.of(
            (buf, e) -> {
                ByteBufCodecs.STRING_UTF8.encode(buf, e.id);
                ByteBufCodecs.STRING_UTF8.encode(buf, e.icon);
                buf.writeVarInt(e.value);
                buf.writeVarInt(e.extra);
            },
            buf -> new Entry(ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf), buf.readVarInt(), buf.readVarInt()));

    public static final StreamCodec<RegistryFriendlyByteBuf, List<Entry>> LIST_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());
}
