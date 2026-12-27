package com.btr.client;

import com.btr.BeyondTheRealms;
import com.btr.Content;
import com.btr.Creatures;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;

public class BeyondTheRealmsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.putBlock(Content.MOSSLIGHT_BLOOM, ChunkSectionLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(Content.WHISPER_REED, ChunkSectionLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(Content.EMBER_BLOOM, ChunkSectionLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(Content.ASTRAL_FERN, ChunkSectionLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(Content.CINDERGLASS, ChunkSectionLayer.TRANSLUCENT);
        BlockRenderLayerMap.putBlock(Content.SOOT_GLASS, ChunkSectionLayer.TRANSLUCENT);

        EntityModelLayerRegistry.registerModelLayer(CritterModel.LAYER, CritterModel::create);
        Creatures.ALL.forEach((name, type) -> EntityRendererRegistry.register(type,
                context -> new CritterRenderer(context,
                        BeyondTheRealms.id("textures/entity/" + name + ".png"))));
    }
}
