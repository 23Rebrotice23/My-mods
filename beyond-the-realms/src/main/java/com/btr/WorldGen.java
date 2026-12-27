package com.btr;

import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.NetherBiomes;
import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import java.util.function.Predicate;

public final class WorldGen {
    public static ResourceKey<Biome> biome(String name) {
        return ResourceKey.create(Registries.BIOME, BeyondTheRealms.id(name));
    }

    /** Hands part of a few vanilla climate slots to the new Overworld biomes. */
    public static Pair<Climate.ParameterPoint, ResourceKey<Biome>> swapOverworld(
            Pair<Climate.ParameterPoint, ResourceKey<Biome>> pair) {
        if (pair.getFirst().weirdness().min() < 0) return pair;
        ResourceKey<Biome> old = pair.getSecond();
        String name = old == Biomes.FOREST || old == Biomes.BIRCH_FOREST ? "mosslight_grove"
                : old == Biomes.SWAMP ? "whisperfen"
                : old == Biomes.WINDSWEPT_HILLS ? "windglass_highlands"
                : old == Biomes.BEACH ? "prism_tide_pools" : null;
        return name == null ? pair : Pair.of(pair.getFirst(), biome(name));
    }

    public static void register() {
        for (String name : new String[]{"naturalist_station", "weather_station", "rootbound_archive",
                "cinder_observatory", "fungal_nursery", "waystation", "starfall_observatory", "wayfinder_spire",
                "research_platform", "stone_arch", "root_bridge", "tide_pool", "canopy_pillar", "soot_spike",
                "floating_rock", "astral_terrace"}) {
            Registry.register(BuiltInRegistries.FEATURE, BeyondTheRealms.id(name), new Landmark(name));
        }

        NetherBiomes.addNetherBiome(biome("cinder_canopy"), Climate.parameters(0.3f, 0.3f, 0, 0, 0, 0, 0));
        NetherBiomes.addNetherBiome(biome("emberbloom_gardens"), Climate.parameters(0.5f, -0.3f, 0, 0, 0, 0, 0));
        NetherBiomes.addNetherBiome(biome("sootglass_basin"), Climate.parameters(-0.3f, -0.3f, 0, 0, 0, 0, 0));
        for (String name : new String[]{"astral_gardens", "shattered_expanse", "luminous_driftfields"}) {
            TheEndBiomes.addHighlandsBiome(biome(name), 0.8);
            TheEndBiomes.addSmallIslandsBiome(biome(name), 0.3);
        }

        var vegetal = GenerationStep.Decoration.VEGETAL_DECORATION;
        var surface = GenerationStep.Decoration.SURFACE_STRUCTURES;
        var nether = GenerationStep.Decoration.UNDERGROUND_DECORATION;
        var forests = BiomeSelectors.tag(BiomeTags.IS_FOREST);
        var allNether = BiomeSelectors.foundInTheNether();
        var outerEnd = BiomeSelectors.includeByKey(Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS,
                Biomes.SMALL_END_ISLANDS, biome("astral_gardens"), biome("shattered_expanse"),
                biome("luminous_driftfields"));

        add(forests, surface, "naturalist_station");
        add(forests, surface, "rootbound_archive");
        add(forests, vegetal, "mosslight_bloom");
        add(only("mosslight_grove"), vegetal, "oak_trees");
        add(only("mosslight_grove"), vegetal, "birch_trees");
        add(only("mosslight_grove"), vegetal, "grass");
        add(only("mosslight_grove"), vegetal, "glow_moss");
        add(BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP, biome("whisperfen")),
                vegetal, "whisper_reed");
        add(only("whisperfen"), surface, "root_bridge");
        add(only("whisperfen"), vegetal, "swamp_trees");
        add(only("whisperfen"), vegetal, "grass");
        add(only("windglass_highlands"), surface, "stone_arch");
        add(only("windglass_highlands"), surface, "weather_station");
        add(only("windglass_highlands"), vegetal, "grass");
        add(only("prism_tide_pools"), surface, "tide_pool");

        add(allNether, GenerationStep.Decoration.UNDERGROUND_ORES, "ashstone");
        add(allNether, nether, "cinder_observatory");
        add(allNether, nether, "waystation");
        add(only("cinder_canopy"), nether, "canopy_pillar");
        add(only("emberbloom_gardens"), nether, "ember_bloom");
        add(only("emberbloom_gardens"), nether, "fungal_nursery");
        add(only("sootglass_basin"), nether, "soot_spike");

        add(outerEnd, GenerationStep.Decoration.UNDERGROUND_ORES, "astral_shard_ore");
        add(outerEnd, surface, "starfall_observatory");
        add(outerEnd, surface, "wayfinder_spire");
        add(outerEnd, surface, "research_platform");
        add(only("astral_gardens"), surface, "astral_terrace");
        add(only("astral_gardens"), vegetal, "astral_fern");
        add(only("shattered_expanse"), surface, "floating_rock");
        add(only("luminous_driftfields"), vegetal, "astral_fern");
    }

    private static Predicate<BiomeSelectionContext> only(String name) {
        return BiomeSelectors.includeByKey(biome(name));
    }

    private static void add(Predicate<BiomeSelectionContext> where, GenerationStep.Decoration step, String name) {
        ResourceKey<PlacedFeature> key = ResourceKey.create(Registries.PLACED_FEATURE, BeyondTheRealms.id(name));
        BiomeModifications.addFeature(where, step, key);
    }
}
