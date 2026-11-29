package org.bsdevelopment.soul_harvest.network.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.bsdevelopment.soul_harvest.client.MessageHandler;
import org.bsdevelopment.soul_harvest.registry.ModConstants;
import org.bsdevelopment.soul_harvest.utilities.MessageType;

public record MessagePayload(MessageType messageType, Component message) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MessagePayload> ID = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessagePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(index -> MessageType.values()[index], MessageType::ordinal), MessagePayload::messageType,
            ComponentSerialization.TRUSTED_STREAM_CODEC, MessagePayload::message,
            MessagePayload::new
    );

    public void process(IPayloadContext context) {
        context.enqueueWork(() -> MessageHandler.show(messageType, message));
    }

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
