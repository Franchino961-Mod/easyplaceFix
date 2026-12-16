package org.uiop.easyplacefix.until;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;

public class PlayerInputAction {

    public static void SetShift(boolean isPressed) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getNetworkHandler() == null) {
            return;
        }
        ClientCommandC2SPacket.Mode mode = isPressed
                ? ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY
                : ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY;
        client.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(client.player, mode));
    }
}
