package com.btr;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Hold a worn Beyond the Realms tool and click: one copper ingot repairs it. */
public class FieldBenchBlock extends Block {
    public FieldBenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack tool = player.getMainHandItem();
        boolean ours = BuiltInRegistries.ITEM.getKey(tool.getItem()).getNamespace().equals(BeyondTheRealms.ID);
        if (ours && tool.isDamaged()) {
            Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (stack.is(Items.COPPER_INGOT)) {
                    stack.shrink(1);
                    tool.setDamageValue(0);
                    player.displayClientMessage(Component.translatable("message.btr.repaired"), true);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        player.displayClientMessage(Component.translatable("message.btr.bench_help"), true);
        return InteractionResult.SUCCESS;
    }
}
