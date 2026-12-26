package com.rebrot.attributeswap;

import com.rebrot.attributeswap.mixin.ClientPlayerInteractionManagerAccessor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.ActionResult;

public final class AttributeSwap {
    private static final int SPEAR_SLOT = 7;
    private static final int MACE_SLOT = 8;
    private static boolean restoreSpearSlot;

    private AttributeSwap() {}

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, target, hitResult) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (player != client.player
                    || restoreSpearSlot
                    || player.getInventory().getSelectedSlot() != SPEAR_SLOT
                    || !player.getInventory().getStack(SPEAR_SLOT).isIn(ItemTags.SPEARS)
                    || !player.getInventory().getStack(MACE_SLOT).isOf(Items.MACE)
                    || client.interactionManager == null) {
                return ActionResult.PASS;
            }

            player.getInventory().setSelectedSlot(MACE_SLOT);
            syncSelectedSlot(client.interactionManager);
            restoreSpearSlot = true;
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!restoreSpearSlot) {
                return;
            }

            restoreSpearSlot = false;
            if (client.player != null
                    && client.interactionManager != null
                    && client.player.getInventory().getSelectedSlot() == MACE_SLOT) {
                client.player.getInventory().setSelectedSlot(SPEAR_SLOT);
                syncSelectedSlot(client.interactionManager);
            }
        });
    }

    private static void syncSelectedSlot(ClientPlayerInteractionManager interactionManager) {
        ((ClientPlayerInteractionManagerAccessor) (Object) interactionManager).rebrotRadar$syncSelectedSlot();
    }
}
