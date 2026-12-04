package de.roguecraft.core.net;

import de.roguecraft.core.client.ClientPayloads;
import de.roguecraft.core.run.RunManager;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Registriert alle Nachrichten zwischen Server und Client. */
public final class Network {
    private Network() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToClient(HudSyncPayload.TYPE, HudSyncPayload.STREAM_CODEC, (p, ctx) -> ClientPayloads.hud(p));
        r.playToClient(LevelUpOfferPayload.TYPE, LevelUpOfferPayload.STREAM_CODEC, (p, ctx) -> ClientPayloads.levelUp(p));
        r.playToClient(RunEndPayload.TYPE, RunEndPayload.STREAM_CODEC, (p, ctx) -> ClientPayloads.runEnd(p));
        r.playToClient(DamageNumberPayload.TYPE, DamageNumberPayload.STREAM_CODEC, (p, ctx) -> ClientPayloads.damageNumber(p));
        r.playToServer(LevelUpChoicePayload.TYPE, LevelUpChoicePayload.STREAM_CODEC, (p, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) RunManager.onChoice(sp, p.choice());
        });
    }

    /** Sendet nur, wenn der Client die Nachricht kennt (z. B. nicht an Test-Spieler ohne echte Verbindung). */
    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        if (player.connection != null && player.connection.hasChannel(payload)) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }
}
