package de.roguecraft.core.net;

import de.roguecraft.core.RogueCraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client → Server: gewählte Karte (0–2), SKIP oder REROLL. */
public record LevelUpChoicePayload(int choice) implements CustomPacketPayload {
    public static final int SKIP = -1;
    public static final int REROLL = -2;
    public static final Type<LevelUpChoicePayload> TYPE = new Type<>(RogueCraft.id("level_up_choice"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LevelUpChoicePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, LevelUpChoicePayload::choice, LevelUpChoicePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
