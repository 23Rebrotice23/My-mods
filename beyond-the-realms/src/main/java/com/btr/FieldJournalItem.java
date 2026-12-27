package com.btr;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Use: record the biome you are in. Sneak + use: list recorded biomes. */
public class FieldJournalItem extends Item {
    public FieldJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String saved = tag.getStringOr("biomes", "");
        Set<String> biomes = new LinkedHashSet<>(saved.isEmpty() ? List.of() : List.of(saved.split(",")));

        if (player.isShiftKeyDown()) {
            player.displayClientMessage(Component.translatable("message.btr.journal_count", biomes.size()), false);
            for (String biome : biomes) player.displayClientMessage(name(Identifier.parse(biome)), false);
            return InteractionResult.SUCCESS;
        }

        level.getBiome(player.blockPosition()).unwrapKey().map(ResourceKey::identifier).ifPresent(id -> {
            boolean added = biomes.add(id.toString());
            if (added) {
                tag.putString("biomes", String.join(",", biomes));
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
            player.displayClientMessage(Component.translatable(
                    added ? "message.btr.journal_new" : "message.btr.journal_known", name(id)), true);
        });
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockState state = level.getBlockState(context.getClickedPos());
        String station = state.is(Content.ECOLOGY_STONE) ? "ecology" : state.is(Content.HEAT_STONE) ? "heat"
                : state.is(Content.GRAVITY_STONE) ? "gravity" : null;
        if (station == null || player == null) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        ItemStack stack = context.getItemInHand();
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String saved = tag.getStringOr("stations", "");
        Set<String> found = new LinkedHashSet<>(saved.isEmpty() ? List.of() : List.of(saved.split(",")));
        boolean added = found.add(station);
        tag.putString("stations", String.join(",", found));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        player.displayClientMessage(Component.translatable("message.btr.survey_" + station), false);
        player.displayClientMessage(Component.translatable("message.btr.survey_count", found.size()), false);
        if (added && found.size() == 3) {
            player.getInventory().placeItemBackInInventory(new ItemStack(Content.WORLDSEED_CREST));
            player.displayClientMessage(Component.translatable("message.btr.survey_done"), false);
        }
        return InteractionResult.SUCCESS;
    }

    private static Component name(Identifier id) {
        return Component.translatable(id.toLanguageKey("biome"));
    }
}
