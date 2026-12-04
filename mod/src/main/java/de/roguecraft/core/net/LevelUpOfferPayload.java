package de.roguecraft.core.net;

import de.roguecraft.core.RogueCraft;
import de.roguecraft.core.run.Card;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Server → Client: drei Karten zur Auswahl. Der Client öffnet die Level-Up-Auswahl. */
public record LevelUpOfferPayload(int level, List<Card> cards, int rerolls, int pendingAfter) implements CustomPacketPayload {
    public static final Type<LevelUpOfferPayload> TYPE = new Type<>(RogueCraft.id("level_up_offer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LevelUpOfferPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LevelUpOfferPayload::level,
            Card.STREAM_CODEC.apply(ByteBufCodecs.list()), LevelUpOfferPayload::cards,
            ByteBufCodecs.VAR_INT, LevelUpOfferPayload::rerolls,
            ByteBufCodecs.VAR_INT, LevelUpOfferPayload::pendingAfter,
            LevelUpOfferPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
