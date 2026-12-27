package com.btr;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** One friendly creature class; its registry name picks the special behaviour. */
public class Critter extends PathfinderMob {
    public Critter(EntityType<? extends Critter> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.4));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6f));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return !level.getBlockState(blockPosition().below()).isAir();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        String kind = BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();
        if (kind.equals("drift_ray")) {
            Vec3 motion = getDeltaMovement();
            if (!onGround() && motion.y < 0) setDeltaMovement(motion.x, motion.y * 0.6, motion.z);
        }
        if (!(level() instanceof ServerLevel server) || tickCount % 10 != 0) return;
        switch (kind) {
            case "cinder_snail" -> puff(server, ParticleTypes.SMALL_FLAME);
            case "dusk_flit" -> {
                if (server.isDarkOutside()) puff(server, ParticleTypes.END_ROD);
            }
            case "tide_skimmer" -> {
                if (isInWater()) puff(server, ParticleTypes.BUBBLE);
            }
            case "ash_skipper", "drift_ray" -> {
                if (onGround() && random.nextInt(8) == 0) getJumpControl().jump();
            }
            case "pollen_puff" -> {
                BlockPos here = blockPosition();
                if (random.nextInt(200) == 0 && server.isEmptyBlock(here)
                        && server.getBlockState(here.below()).is(Blocks.GRASS_BLOCK)) {
                    server.setBlock(here, Content.MOSSLIGHT_BLOOM.defaultBlockState(), 3);
                }
            }
            case "reed_burrower" -> {
                if (random.nextInt(300) == 0) spawnAtLocation(server, Items.WHEAT_SEEDS);
            }
            case "shard_mite" -> {
                if (random.nextInt(1200) == 0) spawnAtLocation(server, Content.ASTRAL_SHARD);
            }
            default -> {
            }
        }
    }

    private void puff(ServerLevel server, net.minecraft.core.particles.SimpleParticleType particle) {
        server.sendParticles(particle, getX(), getY() + 0.2, getZ(), 1, 0.2, 0.1, 0.2, 0);
    }
}
