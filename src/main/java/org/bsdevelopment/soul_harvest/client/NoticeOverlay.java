package org.bsdevelopment.soul_harvest.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import org.bsdevelopment.soul_harvest.registry.ModConstants;
import org.bsdevelopment.soul_harvest.utilities.MessageType;
import org.bsdevelopment.soul_harvest.utilities.Messages;
import org.bsdevelopment.soul_harvest.utilities.ModUtilities;

import java.util.ArrayList;
import java.util.List;

public class NoticeOverlay {
    public static final Identifier LAYER_ID = Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "notices");
    private static final Identifier PLATE_SPRITE = Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "notice_plate");
    private static final Identifier FLASH_SPRITE = Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "notice_plate_flash");
    private static final int PLATE_HEIGHT = 16;
    private static final long LIFETIME_MILLIS = 3000;
    private static final List<Notice> NOTICES = new ArrayList<>();

    public static void addNotice(MessageType messageType, Component message) {
        long currentTime = Util.getMillis();
        removeExpiredNotices(currentTime);

        for (int index = 0; index < NOTICES.size(); index++) {
            Notice notice = NOTICES.get(index);
            if (!notice.message().equals(message)) continue;

            NOTICES.set(index, new Notice(messageType, message, notice.repeatCount() + 1, notice.createdTime(), currentTime));
            return;
        }

        if (NOTICES.size() >= 3) NOTICES.removeFirst();
        NOTICES.add(new Notice(messageType, message, 1, currentTime, currentTime));
    }

    public static void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        long currentTime = Util.getMillis();
        removeExpiredNotices(currentTime);
        if (NOTICES.isEmpty() || minecraft.options.hideGui) return;

        int centerX = guiGraphics.guiWidth() / 2;
        int bottomY = guiGraphics.guiHeight() - Math.max(minecraft.gui.leftHeight, minecraft.gui.rightHeight) - 4 - PLATE_HEIGHT;
        for (int position = 0; position < NOTICES.size(); position++) {
            Notice notice = NOTICES.get(NOTICES.size() - 1 - position);
            drawNotice(guiGraphics, minecraft.font, notice, currentTime, centerX, bottomY - position * (PLATE_HEIGHT + 2));
        }
    }

    private static void removeExpiredNotices(long currentTime) {
        NOTICES.removeIf(notice -> currentTime - notice.lastShownTime() > LIFETIME_MILLIS);
    }

    private static void drawNotice(GuiGraphicsExtractor guiGraphics, Font font, Notice notice, long currentTime, int centerX, int baseY) {
        float fadeIn = Math.min(1f, (currentTime - notice.createdTime()) / 150f);
        float fadeOut = Math.min(1f, (LIFETIME_MILLIS - (currentTime - notice.lastShownTime())) / 500f);
        float alpha = Math.min(fadeIn, fadeOut);
        if (alpha <= 0.05f) return;

        Component formattedMessage = Messages.format(notice.messageType(), notice.message(), notice.repeatCount());
        int plateWidth = font.width(formattedMessage) + 14;
        int plateX = centerX - plateWidth / 2;
        int plateY = baseY + Math.round((1 - fadeIn) * 4);
        int typeColor = notice.messageType().getColor();

        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, PLATE_SPRITE, plateX, plateY, plateWidth, PLATE_HEIGHT, ARGB.white(alpha));
        guiGraphics.fill(plateX + 2, plateY + 2, plateX + 4, plateY + PLATE_HEIGHT - 2, ARGB.color(alpha, typeColor));
        guiGraphics.fill(plateX + 4, plateY + 2, plateX + 5, plateY + PLATE_HEIGHT - 2, ARGB.color(alpha, ARGB.scaleRGB(typeColor, 0.55f)));

        float flashStrength = 1 - (currentTime - notice.lastShownTime()) / 250f;
        if ((notice.repeatCount() > 1) && (flashStrength > 0)) guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, FLASH_SPRITE, plateX, plateY, plateWidth, PLATE_HEIGHT, ARGB.color(alpha * flashStrength, ARGB.srgbLerp(0.35f, typeColor, ModUtilities.color("#FFFFFF"))));

        guiGraphics.text(font, formattedMessage, plateX + 8, plateY + 4, ARGB.white(alpha));
    }

    private record Notice(MessageType messageType, Component message, int repeatCount, long createdTime, long lastShownTime) {}
}
