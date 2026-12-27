package com.btr;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/** Use: drop a breadcrumb. Sneak + use: show the way back to each one. */
public class CaveMapperItem extends Item {
    public CaveMapperItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String key = "trail_" + level.dimension().identifier().getPath();
        String saved = tag.getStringOr(key, "");
        List<String> trail = new ArrayList<>(saved.isEmpty() ? List.of() : List.of(saved.split(",")));

        if (player.isShiftKeyDown()) {
            player.displayClientMessage(Component.literal("Marks: " + trail.size()), false);
            for (int i = 0; i < trail.size(); i++) {
                BlockPos mark = BlockPos.of(Long.parseLong(trail.get(i)));
                player.displayClientMessage(Component.literal(
                        (i + 1) + ": " + Directions.describe(player.blockPosition(), mark)), false);
            }
        } else {
            trail.add(Long.toString(player.blockPosition().asLong()));
            if (trail.size() > 16) trail.remove(0);
            tag.putString(key, String.join(",", trail));
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            player.displayClientMessage(Component.literal("Mark " + trail.size() + " saved"), true);
        }
        return InteractionResult.SUCCESS;
    }
}
