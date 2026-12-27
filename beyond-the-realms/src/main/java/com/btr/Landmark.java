package com.btr;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Small structures and scenery, built block by block. The origin is the first air block above ground. */
public class Landmark extends Feature<NoneFeatureConfiguration> {
    private final String kind;

    public Landmark(String kind) {
        super(NoneFeatureConfiguration.CODEC);
        this.kind = kind;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos o = context.origin();
        RandomSource random = context.random();
        if (o.getY() < level.getMinY() + 14) return false;
        if (!level.getBlockState(o.below()).isFaceSturdy(level, o.below(), Direction.UP)) return false;

        switch (kind) {
            case "naturalist_station" -> {
                house(level, o, 3, Blocks.MOSSY_COBBLESTONE, Blocks.OAK_LOG, Blocks.SPRUCE_SLAB);
                set(level, o, Content.ECOLOGY_STONE);
                set(level, o.offset(-2, 0, 2), Blocks.BOOKSHELF);
                set(level, o.offset(-1, 0, 2), Blocks.BOOKSHELF);
                chest(level, o.offset(2, 0, 2), "overworld", random);
            }
            case "weather_station" -> {
                house(level, o, 2, Blocks.COBBLESTONE, Blocks.COBBLESTONE_WALL, Blocks.AIR);
                set(level, o, Blocks.COBBLESTONE);
                set(level, o.above(), Content.WEATHER_SENSOR);
                set(level, o.offset(1, 0, 1), Content.WIND_CHIME);
                chest(level, o.offset(-1, 0, 1), "overworld", random);
            }
            case "rootbound_archive" -> {
                BlockPos room = o.below(10);
                box(level, room.offset(-4, -1, -4), room.offset(4, 4, 4), Blocks.MOSSY_STONE_BRICKS);
                box(level, room.offset(-3, 0, -3), room.offset(3, 3, 3), Blocks.AIR);
                box(level, room.offset(-3, 0, 3), room.offset(-1, 2, 3), Blocks.BOOKSHELF);
                set(level, room.offset(0, 3, 0), Content.ASTRAL_LAMP);
                chest(level, room.offset(2, 0, 2), "archive", random);
                BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH);
                for (int y = 0; y < 10; y++) {
                    set(level, room.offset(0, y, 1), Blocks.MOSSY_STONE_BRICKS);
                    level.setBlock(room.offset(0, y, 0), ladder, 2);
                }
                set(level, o.offset(0, 0, 1), Blocks.MOSSY_COBBLESTONE_WALL);
            }
            case "cinder_observatory" -> {
                house(level, o, 4, Content.ASHSTONE, Content.ASHSTONE_WALL, Content.ASHSTONE_SLAB);
                box(level, o.offset(-3, 1, -4), o.offset(3, 2, -4), Content.CINDERGLASS);
                set(level, o, Content.HEAT_STONE);
                set(level, o.offset(3, 0, -3), Blocks.SHROOMLIGHT);
                chest(level, o.offset(-3, 0, 3), "nether", random);
            }
            case "fungal_nursery" -> {
                box(level, o.offset(-2, -1, -2), o.offset(2, -1, 2), Blocks.SOUL_SAND);
                box(level, o.offset(-2, 0, -2), o.offset(2, 1, 2), Blocks.AIR);
                for (int x = -2; x <= 2; x++) {
                    set(level, o.offset(x, 0, -2), Blocks.NETHER_WART);
                    set(level, o.offset(x, 0, 2), Content.EMBER_BLOOM);
                }
                chest(level, o, "nether", random);
            }
            case "waystation" -> {
                box(level, o.offset(-2, -1, -2), o.offset(2, -1, 2), Content.ASHSTONE);
                box(level, o.offset(-2, 0, -2), o.offset(2, 2, 2), Blocks.AIR);
                set(level, o, Blocks.SOUL_CAMPFIRE);
                chest(level, o.offset(2, 0, 2), "nether", random);
            }
            case "starfall_observatory" -> {
                disc(level, o.below(), 5, Content.PALE_STONE);
                for (int[] c : new int[][]{{4, 0}, {-4, 0}, {0, 4}, {0, -4}}) {
                    box(level, o.offset(c[0], 0, c[1]), o.offset(c[0], 3, c[1]), Content.PALE_STONE_WALL);
                    set(level, o.offset(c[0], 4, c[1]), Content.ASTRAL_LAMP);
                }
                set(level, o, Content.GRAVITY_STONE);
                chest(level, o.offset(2, 0, 2), "end", random);
            }
            case "wayfinder_spire" -> {
                int height = 10 + random.nextInt(8);
                box(level, o, o.above(height), Content.PALE_STONE);
                set(level, o.above(height + 1), Content.ASTRAL_LAMP);
            }
            case "research_platform" -> {
                box(level, o.offset(-2, -1, -2), o.offset(2, -1, 2), Content.PALE_STONE);
                set(level, o.offset(-2, 0, -2), Content.ASTRAL_FERN);
                set(level, o.offset(2, 0, -2), Content.SURVEY_BEACON);
                chest(level, o, "end", random);
            }
            case "stone_arch" -> {
                for (int x = -5; x <= 5; x++) {
                    int y = 7 - x * x / 5;
                    box(level, o.offset(x, Math.max(0, y - 1), 0), o.offset(x, y, 1), Blocks.CALCITE);
                    if (Math.abs(x) >= 4) box(level, o.offset(x, -1, 0), o.offset(x, y, 1), Blocks.CALCITE);
                }
            }
            case "root_bridge" -> {
                for (int x = -5; x <= 5; x++) set(level, o.offset(x, 2 - x * x / 10, 0), Blocks.MANGROVE_WOOD);
            }
            case "tide_pool" -> {
                disc(level, o.below(2), 3, Blocks.PRISMARINE);
                disc(level, o.below(), 3, Blocks.SANDSTONE);
                disc(level, o.below(), 2, Blocks.WATER);
                set(level, o.offset(0, -2, 0), Blocks.SEA_LANTERN);
            }
            case "canopy_pillar" -> {
                int height = 8 + random.nextInt(6);
                box(level, o, o.above(height), Content.ASHSTONE);
                disc(level, o.above(height), 3, Blocks.NETHER_WART_BLOCK);
                set(level, o.above(height - 1).east(), Blocks.SHROOMLIGHT);
            }
            case "soot_spike" -> {
                int height = 5 + random.nextInt(8);
                for (int y = 0; y < height; y++) disc(level, o.above(y), Math.max(0, 2 - y * 3 / height), Content.SOOT_GLASS);
            }
            case "floating_rock" -> {
                BlockPos c = o.above(10 + random.nextInt(10));
                disc(level, c, 4, Blocks.END_STONE);
                disc(level, c.below(), 2, Blocks.END_STONE);
                disc(level, c.below(2), 1, Content.PALE_STONE);
                set(level, c.above(), Content.ASTRAL_FERN);
            }
            case "astral_terrace" -> {
                disc(level, o.below(), 5, Content.PALE_STONE);
                disc(level, o.below(), 2, Blocks.WATER);
                disc(level, o.below(2), 2, Content.ASTRAL_LAMP);
                set(level, o.offset(4, 0, 0), Content.ASTRAL_FERN);
                set(level, o.offset(-4, 0, 0), Content.ASTRAL_FERN);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void set(WorldGenLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 2);
    }

    private void box(WorldGenLevel level, BlockPos a, BlockPos b, Block block) {
        for (BlockPos pos : BlockPos.betweenClosed(a, b)) set(level, pos, block);
    }

    private void disc(WorldGenLevel level, BlockPos center, int radius, Block block) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z <= radius * radius + 1) set(level, center.offset(x, 0, z), block);
            }
        }
    }

    /** Floor, cleared inside, four posts and a flat roof. Open sides. */
    private void house(WorldGenLevel level, BlockPos o, int r, Block floor, Block post, Block roof) {
        box(level, o.offset(-r, -1, -r), o.offset(r, -1, r), floor);
        box(level, o.offset(-r, 0, -r), o.offset(r, 3, r), Blocks.AIR);
        for (int x : new int[]{-r, r}) {
            for (int z : new int[]{-r, r}) box(level, o.offset(x, 0, z), o.offset(x, 2, z), post);
        }
        box(level, o.offset(-r, 3, -r), o.offset(r, 3, r), roof);
    }

    private void chest(WorldGenLevel level, BlockPos pos, String table, RandomSource random) {
        set(level, pos, Blocks.CHEST);
        if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, BeyondTheRealms.id("chests/" + table)));
            chest.setLootTableSeed(random.nextLong());
        }
    }
}
