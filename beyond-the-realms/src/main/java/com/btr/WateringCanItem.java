package com.btr;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Durability bar = water left. Use while standing in water to refill. */
public class WateringCanItem extends Item {
    public WateringCanItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isInWater()) return InteractionResult.PASS;
        refill(level, player, player.getItemInHand(hand));
        return InteractionResult.SUCCESS;
    }

    private void refill(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) return;
        stack.setDamageValue(0);
        player.displayClientMessage(Component.translatable("message.btr.can_filled"), true);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        if (player.isInWater()) {
            refill(level, player, stack);
            return InteractionResult.SUCCESS;
        }

        BlockPos center = context.getClickedPos();
        if (level.getBlockState(center).getBlock() instanceof CropBlock) center = center.below();
        if (!level.getBlockState(center).is(Blocks.FARMLAND)) return InteractionResult.PASS;
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

        if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
            player.displayClientMessage(Component.translatable("message.btr.can_empty"), true);
            return InteractionResult.SUCCESS;
        }
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
            BlockState soil = server.getBlockState(pos);
            if (!soil.is(Blocks.FARMLAND)) continue;
            server.setBlock(pos, soil.setValue(BlockStateProperties.MOISTURE, 7), 2);
            BlockPos above = pos.above();
            BlockState crop = server.getBlockState(above);
            if (crop.getBlock() instanceof CropBlock && server.getRandom().nextInt(4) == 0) {
                crop.randomTick(server, above, server.getRandom());
            }
            server.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
                    6, 0.3, 0.05, 0.3, 0);
        }
        stack.setDamageValue(stack.getDamageValue() + 1);
        return InteractionResult.SUCCESS;
    }
}
