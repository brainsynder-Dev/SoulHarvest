package org.bsdevelopment.soul_harvest.utilities;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import org.bsdevelopment.soul_harvest.network.PacketHandler;
import org.bsdevelopment.soul_harvest.network.client.MessagePayload;

import java.util.Arrays;

public class Messages {
    public static void send(Player player, MessageType messageType, String translationKey, Object... args) {
        send(player, messageType, Component.translatable(translationKey, highlight(messageType, args)));
    }

    public static void send(Player player, MessageType messageType, Component message) {
        PacketHandler.sendPayload(player, new MessagePayload(messageType, message));
    }

    public static MutableComponent format(MessageType messageType, Component message, int count) {
        MutableComponent formatted = Component.empty().append(messageType.getIcon().toComponent()).append(" ").append(message.copy().withColor(ModUtilities.color("#D8E0E2")));
        if (count > 1) formatted.append(Component.translatable("message.soul_harvest.repeat_count", count).withColor(ModUtilities.color("#7A848A")));

        return formatted;
    }

    private static Object[] highlight(MessageType messageType, Object... args) {
        return Arrays.stream(args).map(arg -> arg instanceof Component component ? component : Component.literal(String.valueOf(arg)).withColor(messageType.getColor())).toArray();
    }
}
