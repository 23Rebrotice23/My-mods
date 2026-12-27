package com.btr;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Use on an Ember Bloom or Nether fungus to spread a copy nearby. */
public class FungalCultivatorItem extends Item {
    public FungalCultivatorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        BlockState plant = level.getBlockState(pos);
        if (player == null || !(plant.is(Content.EMBER_BLOOM) || plant.is(Blocks.CRIMSON_FUNGUS)
                || plant.is(Blocks.WARPED_FUNGUS))) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        for (int tries = 0; tries < 12; tries++) {
            BlockPos target = pos.offset(level.getRandom().nextInt(5) - 2, 0, level.getRandom().nextInt(5) - 2);
            if (level.isEmptyBlock(target) && plant.canSurvive(level, target)) {
                level.setBlock(target, plant, 3);
                context.getItemInHand().hurtAndBreak(1, player, context.getHand());
                break;
            }
        }
        return InteractionResult.SUCCESS;
    }
}
