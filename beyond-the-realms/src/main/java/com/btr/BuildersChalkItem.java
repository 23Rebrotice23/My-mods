package com.btr;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;

public class BuildersChalkItem extends Item {
    public BuildersChalkItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;

        ItemStack stack = context.getItemInHand();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String dimension = level.dimension().identifier().toString();

        if (!tag.getStringOr("dim", "").equals(dimension)) {
            tag.putString("dim", dimension);
            tag.putString("start", Long.toString(pos.asLong()));
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            player.displayClientMessage(Component.translatable("message.btr.chalk_start"), true);
            return InteractionResult.SUCCESS;
        }

        BlockPos start = BlockPos.of(Long.parseLong(tag.getStringOr("start", "0")));
        stack.remove(DataComponents.CUSTOM_DATA);
        if (!start.closerThan(pos, 33)) {
            player.displayClientMessage(Component.translatable("message.btr.chalk_far"), true);
            return InteractionResult.SUCCESS;
        }
        Markers.line(level, start, pos);
        stack.hurtAndBreak(1, player, context.getHand());
        return InteractionResult.SUCCESS;
    }
}
