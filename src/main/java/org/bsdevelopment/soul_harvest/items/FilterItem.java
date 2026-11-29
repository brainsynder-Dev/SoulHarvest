package org.bsdevelopment.soul_harvest.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.bsdevelopment.soul_harvest.blocks.entity.base.IFilterable;
import org.bsdevelopment.soul_harvest.component.FilterData;
import org.bsdevelopment.soul_harvest.container.FilterContainer;
import org.bsdevelopment.soul_harvest.items.base.BaseItem;
import org.bsdevelopment.soul_harvest.registry.ModComponents;
import org.bsdevelopment.soul_harvest.utilities.MessageType;
import org.bsdevelopment.soul_harvest.utilities.Messages;

import java.util.function.Consumer;

public class FilterItem extends BaseItem {
    public FilterItem(Properties properties) {
        super(properties);
    }

    public static boolean passes(ItemStack filter, ItemStack candidate, Level level) {
        boolean listed = filter.getOrDefault(ModComponents.FILTER_DATA.get(), FilterData.EMPTY).lists(candidate, level);
        return filter.has(ModComponents.FILTER_BLACKLIST.get()) != listed;
    }

    public static void setBlacklist(ItemStack filter, boolean blacklist) {
        if (blacklist) {
            filter.set(ModComponents.FILTER_BLACKLIST.get(), Unit.INSTANCE);
        } else {
            filter.remove(ModComponents.FILTER_BLACKLIST.get());
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        Level level = context.getLevel();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof IFilterable filterable)) return InteractionResult.PASS;

        ItemStack filter = context.getItemInHand();
        if (!player.isShiftKeyDown() && !filter.has(ModComponents.FILTER_SETTINGS.get())) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        if (player.isShiftKeyDown()) {
            filter.set(ModComponents.FILTER_SETTINGS.get(), filterable.copyFilterSettings());
            Messages.send(player, MessageType.SUCCESS, "message.soul_harvest.filter.copied");
            return InteractionResult.SUCCESS;
        }

        filterable.applyFilterSettings(filter.get(ModComponents.FILTER_SETTINGS.get()));
        Messages.send(player, MessageType.SUCCESS, "message.soul_harvest.filter.pasted");
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        ItemStack filter = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            setBlacklist(filter, !filter.has(ModComponents.FILTER_BLACKLIST.get()));
            return InteractionResult.SUCCESS;
        }

        FilterContainer.open(player, hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(ModComponents.FILTER_SETTINGS.get()) || super.isFoil(stack);
    }

    @Override
    public void appendItemInformation(ItemStack stack, TooltipContext context, Consumer<Component> info, boolean advanced) {
        super.appendItemInformation(stack, context, info, advanced);
        if (!stack.has(ModComponents.FILTER_SETTINGS.get())) return;

        info.accept(Component.translatable(getDescriptionId() + ".copied").withStyle(ChatFormatting.AQUA));
    }

    @Override
    public Component getName(ItemStack stack) {
        if (stack.has(ModComponents.FILTER_BLACKLIST.get())) return Component.translatable(getDescriptionId() + ".blacklist");

        return super.getName(stack);
    }
}
