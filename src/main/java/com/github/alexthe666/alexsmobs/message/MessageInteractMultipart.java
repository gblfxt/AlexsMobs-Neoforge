package com.github.alexthe666.alexsmobs.message;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class MessageInteractMultipart implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageInteractMultipart> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "interact_multipart"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageInteractMultipart> STREAM_CODEC = StreamCodec.of(
        (buf, message) -> write(message, buf),
        MessageInteractMultipart::read
    );

    public boolean offhand;
    public int parent;

    public MessageInteractMultipart(int parent, boolean offhand) {
        this.parent = parent;
        this.offhand = offhand;
    }

    public MessageInteractMultipart() {
    }

    public static MessageInteractMultipart read(RegistryFriendlyByteBuf buf) {
        return new MessageInteractMultipart(buf.readInt(), buf.readBoolean());
    }

    public static void write(MessageInteractMultipart message, RegistryFriendlyByteBuf buf) {
        buf.writeInt(message.parent);
        buf.writeBoolean(message.offhand);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static class Handler {
        public Handler() {
        }

        public static void handle(MessageInteractMultipart message, IPayloadContext context) {
            context.enqueueWork(() -> {
                Player player = context.player();

                if (player != null) {
                    if (player.level() != null) {
                        Entity parent = player.level().getEntity(message.parent);
                        if (player.distanceTo(parent) < 20 && parent instanceof Mob) {
                            player.interactOn(parent, message.offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
                        }
                    }
                }
            });
        }
    }
}
