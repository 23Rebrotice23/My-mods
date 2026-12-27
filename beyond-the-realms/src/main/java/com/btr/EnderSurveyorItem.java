package com.btr;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Gives a rough direction to a nearby spire lamp or gravity stone. */
public class EnderSurveyorItem extends Item {
    public EnderSurveyorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        BlockPos here = player.blockPosition();
        BlockPos best = null;
        for (BlockPos pos : BlockPos.betweenClosed(here.offset(-32, -20, -32), here.offset(32, 20, 32))) {
            if (!level.isLoaded(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if ((state.is(Content.GRAVITY_STONE) || state.is(Content.ASTRAL_LAMP))
                    && (best == null || pos.distSqr(here) < best.distSqr(here))) {
                best = pos.immutable();
            }
        }
        player.displayClientMessage(Component.literal(best == null
                ? "No landmark within range" : "Signal: " + Directions.describe(here, best)), true);
        player.getCooldowns().addCooldown(player.getItemInHand(hand), 100);
        return InteractionResult.SUCCESS;
    }
}
