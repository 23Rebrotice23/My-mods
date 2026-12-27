package com.btr;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class Creatures {
    public static final Map<String, EntityType<Critter>> ALL = new LinkedHashMap<>();

    public static void register() {
        add("pollen_puff", "mosslight_grove", false, 0.2);
        add("reed_burrower", "whisperfen", false, 0.22);
        add("tide_skimmer", "prism_tide_pools", false, 0.25);
        add("dusk_flit", "mosslight_grove", false, 0.28);
        add("cinder_snail", "cinder_canopy", true, 0.1);
        add("ash_skipper", "emberbloom_gardens", true, 0.3);
        add("drift_ray", "luminous_driftfields", false, 0.2);
        add("shard_mite", "shattered_expanse", false, 0.25);
    }

    private static void add(String name, String biome, boolean fireproof, double speed) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, BeyondTheRealms.id(name));
        EntityType.Builder<Critter> builder = EntityType.Builder.<Critter>of(Critter::new, MobCategory.CREATURE)
                .sized(0.6f, 0.6f).clientTrackingRange(8);
        if (fireproof) builder.fireImmune();
        EntityType<Critter> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
        FabricDefaultAttributeRegistry.register(type, Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, speed));
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(WorldGen.biome(biome)),
                MobCategory.CREATURE, type, 12, 1, 3);
        ALL.put(name, type);
    }
}
