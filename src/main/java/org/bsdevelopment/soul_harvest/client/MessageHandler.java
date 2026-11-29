package org.bsdevelopment.soul_harvest.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.bsdevelopment.soul_harvest.utilities.MessageType;
import org.bsdevelopment.soul_harvest.utilities.Messages;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class MessageHandler {
    private static final Map<MessageType, ChatEntry> LAST_CHAT_ENTRIES = new EnumMap<>(MessageType.class);

    public static void show(MessageType messageType, Component message) {
        if (messageType.isShownAsNotice()) NoticeOverlay.addNotice(messageType, message);
        if (messageType.isShownInChat()) showInChat(messageType, message);
    }

    private static void showInChat(MessageType messageType, Component message) {
        ChatComponent chat = Minecraft.getInstance().gui.getChat();
        ChatEntry lastEntry = LAST_CHAT_ENTRIES.get(messageType);
        long now = Util.getMillis();
        boolean repeated = (lastEntry != null) && lastEntry.message().equals(message) && (now - lastEntry.sentAt() <= 5000);
        boolean replaceLast = (lastEntry != null) && (repeated || (messageType == MessageType.DEBUG));
        if (replaceLast && chat.allMessages.remove(lastEntry.guiMessage())) chat.refreshTrimmedMessages();

        int count = repeated ? lastEntry.count() + 1 : 1;
        Component formatted = Messages.format(messageType, message, count);
        chat.addClientSystemMessage(formatted);

        GuiMessage addedMessage = chat.allMessages.isEmpty() || (chat.allMessages.getFirst().content() != formatted) ? null : chat.allMessages.getFirst();
        LAST_CHAT_ENTRIES.put(messageType, new ChatEntry(message, addedMessage, count, now));
    }

    private record ChatEntry(Component message, @Nullable GuiMessage guiMessage, int count, long sentAt) {}
}
