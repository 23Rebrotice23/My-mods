package com.btr;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class HeatGaugeItem extends Item {
    public HeatGaugeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        BlockPos here = player.blockPosition();
        int heat = 0;
        for (BlockPos pos : BlockPos.betweenClosed(here.offset(-8, -4, -8), here.offset(8, 4, 8))) {
            BlockState state = level.getBlockState(pos);
            if (state.getFluidState().is(FluidTags.LAVA) || state.is(Blocks.FIRE) || state.is(Blocks.MAGMA_BLOCK)) heat++;
        }
        String word = heat == 0 ? "Cool" : heat < 20 ? "Warm" : heat < 100 ? "Hot" : "Dangerous";
        player.displayClientMessage(Component.literal("Heat: " + word), true);
        return InteractionResult.SUCCESS;
    }
}
