package org.bsdevelopment.soul_harvest.utilities;

public enum MessageType {
    INFO(Icon.INFO, ModUtilities.color("#58DDC2"), true, false),
    SUCCESS(Icon.CHECKMARK, ModUtilities.color("#7EE081"), true, false),
    WARNING(Icon.EXCLAMATION, ModUtilities.color("#F0BA4A"), true, false),
    ERROR(Icon.CROSS, ModUtilities.color("#E86060"), true, true),
    DEBUG(Icon.CONSOLE, ModUtilities.color("#9EAAB2"), false, true);

    private final Icon icon;
    private final int color;
    private final boolean shownAsNotice;
    private final boolean shownInChat;

    MessageType(Icon icon, int color, boolean shownAsNotice, boolean shownInChat) {
        this.icon = icon;
        this.color = color;
        this.shownAsNotice = shownAsNotice;
        this.shownInChat = shownInChat;
    }

    public Icon getIcon() {
        return icon;
    }

    public int getColor() {
        return color;
    }

    public boolean isShownAsNotice() {
        return shownAsNotice;
    }

    public boolean isShownInChat() {
        return shownInChat;
    }
}
