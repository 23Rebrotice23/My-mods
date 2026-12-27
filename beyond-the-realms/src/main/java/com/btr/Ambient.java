package com.btr;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Light biome atmosphere, plus low gravity in the Driftfields. */
public final class Ambient {
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ServerLevel level = (ServerLevel) player.level();
                String biome = level.getBiome(player.blockPosition()).unwrapKey()
                        .map(key -> key.identifier().toString()).orElse("");
                SimpleParticleType particle = switch (biome) {
                    case "btr:mosslight_grove", "btr:whisperfen" -> ParticleTypes.SPORE_BLOSSOM_AIR;
                    case "btr:windglass_highlands" -> ParticleTypes.CLOUD;
                    case "btr:cinder_canopy", "btr:sootglass_basin" -> ParticleTypes.WHITE_ASH;
                    case "btr:emberbloom_gardens" -> ParticleTypes.SMALL_FLAME;
                    case "btr:astral_gardens", "btr:shattered_expanse", "btr:luminous_driftfields" -> ParticleTypes.END_ROD;
                    default -> null;
                };
                if (particle != null) {
                    level.sendParticles(particle, player.getX(), player.getY() + 3, player.getZ(), 6, 8, 3, 8, 0.01);
                }
                if (biome.equals("btr:luminous_driftfields")) {
                    player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
                    player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 60, 1, true, false));
                }
            }
        });
    }
}
