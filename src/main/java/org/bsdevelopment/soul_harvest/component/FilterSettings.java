package org.bsdevelopment.soul_harvest.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.component.ItemContainerContents;

public record FilterSettings(ItemContainerContents filters, boolean whitelist, boolean matchComponents) {
    public static final Codec<FilterSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemContainerContents.CODEC.optionalFieldOf("filters", ItemContainerContents.EMPTY).forGetter(FilterSettings::filters),
            Codec.BOOL.optionalFieldOf("whitelist", false).forGetter(FilterSettings::whitelist),
            Codec.BOOL.optionalFieldOf("match_components", false).forGetter(FilterSettings::matchComponents)
    ).apply(instance, FilterSettings::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FilterSettings> STREAM_CODEC = StreamCodec.composite(
            ItemContainerContents.STREAM_CODEC, FilterSettings::filters,
            ByteBufCodecs.BOOL, FilterSettings::whitelist,
            ByteBufCodecs.BOOL, FilterSettings::matchComponents,
            FilterSettings::new
    );
}
