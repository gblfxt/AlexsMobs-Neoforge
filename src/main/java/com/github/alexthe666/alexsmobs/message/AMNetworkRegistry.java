package com.github.alexthe666.alexsmobs.message;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = AlexsMobs.MODID, bus = EventBusSubscriber.Bus.MOD)
public class AMNetworkRegistry {

    @SubscribeEvent
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(AlexsMobs.MODID).versioned("1.0");

        // Server-only payloads (client sends to server)
        registrar.playToServer(MessageSwingArm.TYPE, MessageSwingArm.STREAM_CODEC, MessageSwingArm.Handler::handle);
        registrar.playToServer(MessageHurtMultipart.TYPE, MessageHurtMultipart.STREAM_CODEC, MessageHurtMultipart.Handler::handle);
        registrar.playToServer(MessageInteractMultipart.TYPE, MessageInteractMultipart.STREAM_CODEC, MessageInteractMultipart.Handler::handle);

        // Client-only payloads (server sends to client)
        registrar.playToClient(MessageSetPupfishChunkOnClient.TYPE, MessageSetPupfishChunkOnClient.STREAM_CODEC, MessageSetPupfishChunkOnClient.Handler::handle);
        registrar.playToClient(MessageSendVisualFlagFromServer.TYPE, MessageSendVisualFlagFromServer.STREAM_CODEC, MessageSendVisualFlagFromServer.Handler::handle);
        registrar.playToClient(MessageKangarooEat.TYPE, MessageKangarooEat.STREAM_CODEC, MessageKangarooEat.Handler::handle);

        // Bidirectional payloads
        registrar.playBidirectional(MessageStartDancing.TYPE, MessageStartDancing.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageStartDancing.Handler::handle, MessageStartDancing.Handler::handle));
        registrar.playBidirectional(MessageCrowDismount.TYPE, MessageCrowDismount.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageCrowDismount.Handler::handle, MessageCrowDismount.Handler::handle));
        registrar.playBidirectional(MessageCrowMountPlayer.TYPE, MessageCrowMountPlayer.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageCrowMountPlayer.Handler::handle, MessageCrowMountPlayer.Handler::handle));
        registrar.playBidirectional(MessageMosquitoDismount.TYPE, MessageMosquitoDismount.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageMosquitoDismount.Handler::handle, MessageMosquitoDismount.Handler::handle));
        registrar.playBidirectional(MessageMosquitoMountPlayer.TYPE, MessageMosquitoMountPlayer.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageMosquitoMountPlayer.Handler::handle, MessageMosquitoMountPlayer.Handler::handle));
        registrar.playBidirectional(MessageUpdateCapsid.TYPE, MessageUpdateCapsid.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageUpdateCapsid.Handler::handle, MessageUpdateCapsid.Handler::handle));
        registrar.playBidirectional(MessageUpdateEagleControls.TYPE, MessageUpdateEagleControls.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageUpdateEagleControls.Handler::handle, MessageUpdateEagleControls.Handler::handle));
        registrar.playBidirectional(MessageMungusBiomeChange.TYPE, MessageMungusBiomeChange.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageMungusBiomeChange.Handler::handle, MessageMungusBiomeChange.Handler::handle));
        registrar.playBidirectional(MessageKangarooInventorySync.TYPE, MessageKangarooInventorySync.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageKangarooInventorySync.Handler::handle, MessageKangarooInventorySync.Handler::handle));
        registrar.playBidirectional(MessageTarantulaHawkSting.TYPE, MessageTarantulaHawkSting.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageTarantulaHawkSting.Handler::handle, MessageTarantulaHawkSting.Handler::handle));
        registrar.playBidirectional(MessageSyncEntityPos.TYPE, MessageSyncEntityPos.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageSyncEntityPos.Handler::handle, MessageSyncEntityPos.Handler::handle));
        registrar.playBidirectional(MessageUpdateTransmutablesToDisplay.TYPE, MessageUpdateTransmutablesToDisplay.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageUpdateTransmutablesToDisplay.Handler::handle, MessageUpdateTransmutablesToDisplay.Handler::handle));
        registrar.playBidirectional(MessageTransmuteFromMenu.TYPE, MessageTransmuteFromMenu.STREAM_CODEC,
            new DirectionalPayloadHandler<>(MessageTransmuteFromMenu.Handler::handle, MessageTransmuteFromMenu.Handler::handle));

        AlexsMobs.LOGGER.info("Registered Alex's Mobs network payloads");
    }
}
