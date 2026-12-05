package com.github.justinwon777.humancompanions.networking;

import com.github.justinwon777.humancompanions.HumanCompanions;
import com.github.justinwon777.humancompanions.entity.AbstractHumanCompanionEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.network.CustomPayloadEvent;

public record CompanionActionPacket(int entityId, Action action) implements CustomPacketPayload {
    public static final Type<CompanionActionPacket> TYPE = new Type<>(HumanCompanions.id("action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CompanionActionPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            CompanionActionPacket::entityId,
            ByteBufCodecs.VAR_INT.map(index -> Action.values()[index], Action::ordinal),
            CompanionActionPacket::action,
            CompanionActionPacket::new
    );

    public enum Action {
        ALERT,
        HUNTING,
        PATROL,
        STATIONERY,
        CLEAR,
        RELEASE
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CompanionActionPacket packet, CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        Entity entity = player.level().getEntity(packet.entityId());
        if (!(entity instanceof AbstractHumanCompanionEntity companion) || !companion.isOwnedBy(player)) {
            return;
        }
        switch (packet.action()) {
            case ALERT -> companion.toggleAlert();
            case HUNTING -> companion.toggleHunting();
            case PATROL -> companion.cycleOrders();
            case STATIONERY -> companion.toggleStationery();
            case CLEAR -> companion.clearTarget();
            case RELEASE -> companion.release();
        }
    }
}
