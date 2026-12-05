package com.github.justinwon777.humancompanions.core;

import com.github.justinwon777.humancompanions.HumanCompanions;
import com.github.justinwon777.humancompanions.networking.CompanionActionPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;

public final class PacketHandler {
    @SuppressWarnings("unchecked")
    public static final Channel<CustomPacketPayload> CHANNEL = (Channel<CustomPacketPayload>) ChannelBuilder
            .named(HumanCompanions.id("main"))
            .networkProtocolVersion(1)
            .payloadChannel()
            .play()
            .serverbound()
            .addMain(CompanionActionPacket.TYPE, CompanionActionPacket.STREAM_CODEC, CompanionActionPacket::handle)
            .build();

    private PacketHandler() {
    }

    public static void init() {
        HumanCompanions.LOGGER.debug("Registered channel {}", CHANNEL.getName());
    }
}
