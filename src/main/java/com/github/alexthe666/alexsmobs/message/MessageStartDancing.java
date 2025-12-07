package com.github.alexthe666.alexsmobs.message;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.entity.IDancingMob;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.neoforge.network.handling.IPayloadContext;



public class MessageStartDancing implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageStartDancing> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "start_dancing"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageStartDancing> STREAM_CODEC = StreamCodec.of(
        (buf, message) -> write(message, buf),
        MessageStartDancing::read
    );

    public int entityID;
    public boolean dance;
    public BlockPos jukeBox;

    public MessageStartDancing(int entityID, boolean dance, BlockPos jukeBox) {
        this.entityID = entityID;
        this.dance = dance;
        this.jukeBox = jukeBox;
    }

    public MessageStartDancing() {
    }

    public static MessageStartDancing read(RegistryFriendlyByteBuf buf) {
        return new MessageStartDancing(buf.readInt(), buf.readBoolean(), buf.readBlockPos());
    }

    public static void write(MessageStartDancing message, RegistryFriendlyByteBuf buf) {
        buf.writeInt(message.entityID);
        buf.writeBoolean(message.dance);
        buf.writeBlockPos(message.jukeBox);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static class Handler {
        public Handler() {
        }

        public static void handle(MessageStartDancing message, IPayloadContext context) {
            
            context.enqueueWork(() -> {
                Player player = (context.player() instanceof net.minecraft.server.level.ServerPlayer sp ? sp : null);
                if(context.flow() == PacketFlow.CLIENTBOUND){
                    player = AlexsMobs.PROXY.getClientSidePlayer();
                }

                if (player != null) {
                    if (player.level() != null) {
                        Entity entity = player.level().getEntity(message.entityID);
                        if (entity instanceof IDancingMob) {
                            ((IDancingMob)entity).setDancing(message.dance);
                            if(message.dance){
                                ((IDancingMob)entity).setJukeboxPos(message.jukeBox);
                            }else{
                                ((IDancingMob)entity).setJukeboxPos(null);
                            }
                        }
                    }
                }
            });
        }
    }
}