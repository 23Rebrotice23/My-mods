package com.btr.client;

import com.btr.BeyondTheRealms;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class CritterModel extends EntityModel<LivingEntityRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(BeyondTheRealms.id("critter"), "main");
    private final ModelPart[] legs = new ModelPart[4];

    public CritterModel(ModelPart root) {
        super(root);
        for (int i = 0; i < 4; i++) legs[i] = root.getChild("leg" + i);
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -3, -5, 8, 6, 10),
                PartPose.offset(0, 18, 0));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 0).addBox(-2.5f, -3, -4, 5, 5, 4),
                PartPose.offset(0, 16, -5));
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild("leg" + i,
                    CubeListBuilder.create().texOffs(0, 18).addBox(-1, 0, -1, 2, 3, 2),
                    PartPose.offset(i % 2 == 0 ? -3 : 3, 21, i < 2 ? -3 : 3));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        for (int i = 0; i < 4; i++) {
            float phase = (i == 0 || i == 3) ? 0 : (float) Math.PI;
            legs[i].xRot = Mth.cos(state.walkAnimationPos * 0.66f + phase) * 1.4f * state.walkAnimationSpeed;
        }
    }
}
