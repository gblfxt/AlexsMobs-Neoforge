package com.github.alexthe666.alexsmobs.message;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.entity.EntityStraddleboard;
import com.github.alexthe666.alexsmobs.entity.IFalconry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.neoforge.network.handling.IPayloadContext;



public class MessageSyncEntityPos implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageSyncEntityPos> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "sync_entity_pos"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSyncEntityPos> STREAM_CODEC = StreamCodec.of(
        (buf, message) -> write(message, buf),
        MessageSyncEntityPos::read
    );

    public int eagleId;
    public double posX;
    public double posY;
    public double posZ;

    public MessageSyncEntityPos(int eagleId, double posX, double posY, double posZ) {
        this.eagleId = eagleId;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
    }

    public MessageSyncEntityPos() {
    }

    public static MessageSyncEntityPos read(RegistryFriendlyByteBuf buf) {
        return new MessageSyncEntityPos(buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void write(MessageSyncEntityPos message, RegistryFriendlyByteBuf buf) {
        buf.writeInt(message.eagleId);
        buf.writeDouble(message.posX);
        buf.writeDouble(message.posY);
        buf.writeDouble(message.posZ);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static class Handler {
        public Handler() {
        }

        public static void handle(MessageSyncEntityPos message, IPayloadContext context) {
            
            context.enqueueWork(() -> {
                Player player = (context.player() instanceof net.minecraft.server.level.ServerPlayer sp ? sp : null);
                if (context.flow() == PacketFlow.CLIENTBOUND) {
                    player = AlexsMobs.PROXY.getClientSidePlayer();
                }
                if (player != null) {
                    if (player.level() != null) {
                        Entity entity = player.level().getEntity(message.eagleId);
                        if (entity instanceof IFalconry || entity instanceof EntityStraddleboard) {
                            entity.setPos(message.posX, message.posY, message.posZ);
                            entity.teleportTo(message.posX, message.posY, message.posZ);
                        }
                    }
                }
            });
        }
    }
}