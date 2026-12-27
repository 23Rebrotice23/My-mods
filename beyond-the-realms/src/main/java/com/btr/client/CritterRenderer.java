package com.btr.client;

import com.btr.Critter;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class CritterRenderer extends MobRenderer<Critter, LivingEntityRenderState, CritterModel> {
    private final Identifier texture;

    public CritterRenderer(EntityRendererProvider.Context context, Identifier texture) {
        super(context, new CritterModel(context.bakeLayer(CritterModel.LAYER)), 0.3f);
        this.texture = texture;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return texture;
    }
}
