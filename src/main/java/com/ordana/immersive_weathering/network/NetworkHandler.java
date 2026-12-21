package com.ordana.immersive_weathering.network;

import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;

/**
 * Registers the custom particle packet of the mod with the Moonlight {@link NetworkHelper}.
 */
public class NetworkHandler {

    public static final Channel CHANNEL = new Channel();

    public static void init() {
        NetworkHelper.addNetworkRegistration(event -> {
            event.registerClientBound(SendCustomParticlesPacket.TYPE);
        }, 0);
    }

    public static final class Channel {
        public void sendToAllClientPlayersInRange(ServerLevel level, BlockPos pos, double radius, CustomPacketPayload payload) {
            NetworkHelper.sendToAllClientPlayersInRange(level, pos, radius, payload);
        }
    }
}
