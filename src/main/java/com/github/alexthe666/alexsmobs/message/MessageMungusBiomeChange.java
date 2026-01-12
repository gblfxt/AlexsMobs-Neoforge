package com.github.alexthe666.alexsmobs.message;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.entity.EntityMungus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.lang.reflect.Field;

public class MessageMungusBiomeChange implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageMungusBiomeChange> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsMobs.MODID, "mungus_biome_change"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageMungusBiomeChange> STREAM_CODEC = StreamCodec.of(
        (buf, message) -> write(message, buf),
        MessageMungusBiomeChange::read
    );

    public int mungusID;
    public int posX;
    public int posZ;
    public String biomeOption;

    public MessageMungusBiomeChange(int mungusID, int posX, int posY, String biomeOption) {
        this.mungusID = mungusID;
        this.posX = posX;
        this.posZ = posY;
        this.biomeOption = biomeOption;
    }

    public MessageMungusBiomeChange() {
    }

    public static MessageMungusBiomeChange read(RegistryFriendlyByteBuf buf) {
        return new MessageMungusBiomeChange(buf.readInt(), buf.readInt(), buf.readInt(), buf.readUtf());
    }

    public static void write(MessageMungusBiomeChange message, RegistryFriendlyByteBuf buf) {
        buf.writeInt(message.mungusID);
        buf.writeInt(message.posX);
        buf.writeInt(message.posZ);
        buf.writeUtf(message.biomeOption);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static class Handler {
        private static Field biomesField;

        static {
            try {
                biomesField = LevelChunkSection.class.getDeclaredField("biomes");
                biomesField.setAccessible(true);
            } catch (NoSuchFieldException e) {
                AlexsMobs.LOGGER.error("Failed to find biomes field in LevelChunkSection", e);
            }
        }

        public Handler() {
        }

        public static void handle(MessageMungusBiomeChange message, IPayloadContext context) {
            context.enqueueWork(() -> {
                Player player = context.player();
                if (context.flow() == PacketFlow.CLIENTBOUND) {
                    player = AlexsMobs.PROXY.getClientSidePlayer();
                }

                if (player != null) {
                    if (player.level() != null) {
                        Entity entity = player.level().getEntity(message.mungusID);
                        Registry<Biome> registry = player.level().registryAccess().registryOrThrow(Registries.BIOME);
                        Biome biome = registry.get(ResourceLocation.parse(message.biomeOption));
                        ResourceKey<Biome> resourceKey = registry.getResourceKey(biome).orElse(null);
                        Holder<Biome> holder = registry.getHolder(resourceKey).orElse(null);
                        if (AMConfig.mungusBiomeTransformationType == 2) {
                            if (entity instanceof EntityMungus && entity.distanceToSqr(message.posX, entity.getY(), message.posZ) < 1000 && biome != null) {
                                LevelChunk chunk = player.level().getChunkAt(new BlockPos(message.posX, 0, message.posZ));
                                int i = QuartPos.fromBlock(chunk.getMinBuildHeight());
                                int k = i + QuartPos.fromBlock(chunk.getHeight()) - 1;
                                int l = Mth.clamp(QuartPos.fromBlock((int)entity.getY()), i, k);
                                int j = chunk.getSectionIndex(QuartPos.toBlock(l));
                                LevelChunkSection section = chunk.getSection(j);
                                if(section != null && biomesField != null){
                                    try {
                                        PalettedContainer<Holder<Biome>> container = section.getBiomes().recreate();
                                        for (int biomeX = 0; biomeX < 4; ++biomeX) {
                                            for (int biomeY = 0; biomeY < 4; ++biomeY) {
                                                for (int biomeZ = 0; biomeZ < 4; ++biomeZ) {
                                                    container.getAndSetUnchecked(biomeX, biomeY, biomeZ, holder);
                                                }
                                            }
                                        }
                                        biomesField.set(section, container);
                                    } catch (IllegalAccessException e) {
                                        AlexsMobs.LOGGER.error("Failed to set biomes field", e);
                                    }
                                }
                                AlexsMobs.PROXY.updateBiomeVisuals(message.posX, message.posZ);
                            }
                        }
                    }
                }
            });
        }
    }
}
