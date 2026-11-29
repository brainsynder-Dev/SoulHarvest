package org.bsdevelopment.soul_harvest.utilities;

import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import org.bsdevelopment.soul_harvest.registry.ModConstants;

public enum Icon {
    INFO("info"),
    CHECKMARK("checkmark"),
    EXCLAMATION("exclamation"),
    CROSS("cross"),
    CONSOLE("console");

    private final Identifier sprite;

    Icon(String name) {
        sprite = Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, "icon/" + name);
    }

    public Identifier getSprite() {
        return sprite;
    }

    public MutableComponent toComponent() {
        return Component.object(new AtlasSprite(AtlasIds.GUI, sprite));
    }
}
