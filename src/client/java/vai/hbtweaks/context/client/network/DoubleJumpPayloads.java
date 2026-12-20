package vai.hbtweaks.context.client.network;

import fr.herobrine.network.mods.ClientboundHerobrineTweaksHandshakePacket;
import fr.herobrine.network.mods.ServerboundHerobrineTweaksHandshakePacket;
import fr.herobrine.network.movement.ServerboundDoubleJumpSidePacket;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import vai.hbtweaks.context.client.config.HBConfig;
import vai.hbtweaks.context.client.doublejump.DoubleJump;

public final class DoubleJumpPayloads {

    private DoubleJumpPayloads() {}

    public static void init() {
        Packets.registerS2C(ClientboundHerobrineTweaksHandshakePacket.PACKET_INFO);
        Packets.registerC2S(ServerboundDoubleJumpSidePacket.PACKET_INFO);

        ClientPlayConnectionEvents.INIT.register((_, _) -> DoubleJump.reset());
        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> DoubleJump.reset());

        ClientPlayNetworking.registerGlobalReceiver(Packets.type(ClientboundHerobrineTweaksHandshakePacket.PACKET_INFO),
                (_, _) -> {
                    DoubleJump.allow();
                    sendSide();
                    DoubleJump.announce();
                });

        ServerPlayNetworking.registerGlobalReceiver(Packets.type(ServerboundHerobrineTweaksHandshakePacket.PACKET_INFO),
                (_, context) -> context.responseSender().sendPacket(ClientboundHerobrineTweaksHandshakePacket.INSTANCE));
        ServerPlayNetworking.registerGlobalReceiver(Packets.type(ServerboundDoubleJumpSidePacket.PACKET_INFO), (_, _) -> {});

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) DoubleJump.tick(client.player);
        });
    }

    public static void onOptionChanged() {
        if (!DoubleJump.isAllowed()) return;
        sendSide();
        DoubleJump.announce();
    }

    private static void sendSide() {
        if (ClientPlayNetworking.canSend(Packets.type(ServerboundDoubleJumpSidePacket.PACKET_INFO)))
            ClientPlayNetworking.send(new ServerboundDoubleJumpSidePacket(HBConfig.get().clientDoubleJump));
    }
}
