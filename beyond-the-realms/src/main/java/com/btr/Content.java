package com.btr;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class Content {
    private static final List<Item> ITEMS = new ArrayList<>();

    public static final Block MOSSLIGHT_BLOOM = block("mosslight_bloom",
            p -> new FlowerBlock(MobEffects.GLOWING, 5f, p), plant().lightLevel(s -> 9));
    public static final Block WHISPER_REED = block("whisper_reed",
            p -> new FlowerBlock(MobEffects.SLOW_FALLING, 5f, p), plant());
    public static final Block EMBER_BLOOM = block("ember_bloom", AlienPlantBlock::new, plant().lightLevel(s -> 8));
    public static final Block ASTRAL_FERN = block("astral_fern", AlienPlantBlock::new, plant().lightLevel(s -> 5));
    public static final Block ASHSTONE = block("ashstone", Block::new, stone());
    public static final Block PALE_STONE = block("pale_stone", Block::new, stone());
    public static final Block CINDERGLASS = block("cinderglass", p -> new TransparentBlock(p) {}, glass());
    public static final Block SOOT_GLASS = block("soot_glass", p -> new TransparentBlock(p) {}, glass());
    public static final Block GLOW_MOSS = block("glow_moss", Block::new,
            props().strength(0.5f).sound(SoundType.MOSS).lightLevel(s -> 7));
    public static final Block ASTRAL_SHARD_ORE = block("astral_shard_ore", Block::new,
            props().strength(3f, 9f).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(s -> 6));
    public static final Block ASTRAL_LAMP = block("astral_lamp", Block::new,
            props().strength(0.3f).sound(SoundType.GLASS).lightLevel(s -> 15));
    public static final Block SURVEY_BEACON = block("survey_beacon", SurveyBeaconBlock::new,
            props().strength(1.5f).sound(SoundType.METAL).lightLevel(s -> 7));
    public static final Block WIND_CHIME = block("wind_chime", WindChimeBlock::new,
            props().strength(0.8f).sound(SoundType.AMETHYST));
    public static final Block WEATHER_SENSOR = block("weather_sensor", WeatherSensorBlock::new,
            props().strength(1.5f).sound(SoundType.METAL));
    public static final Block FIELD_BENCH = block("field_bench", FieldBenchBlock::new,
            props().strength(2f).sound(SoundType.WOOD));
    public static final Block ECOLOGY_STONE = block("ecology_stone", Block::new, station());
    public static final Block HEAT_STONE = block("heat_stone", Block::new, station());
    public static final Block GRAVITY_STONE = block("gravity_stone", Block::new, station());

    public static final Block ASHSTONE_STAIRS = block("ashstone_stairs",
            p -> new StairBlock(ASHSTONE.defaultBlockState(), p) {}, stone());
    public static final Block ASHSTONE_SLAB = block("ashstone_slab", SlabBlock::new, stone());
    public static final Block ASHSTONE_WALL = block("ashstone_wall", WallBlock::new, stone());
    public static final Block PALE_STONE_STAIRS = block("pale_stone_stairs",
            p -> new StairBlock(PALE_STONE.defaultBlockState(), p) {}, stone());
    public static final Block PALE_STONE_SLAB = block("pale_stone_slab", SlabBlock::new, stone());
    public static final Block PALE_STONE_WALL = block("pale_stone_wall", WallBlock::new, stone());

    public static final Item ASTRAL_SHARD = item("astral_shard", Item::new, new Item.Properties());
    public static final Item WORLDSEED_CREST = item("worldseed_crest", Item::new, new Item.Properties().stacksTo(1));
    public static final Item FIELD_JOURNAL = item("field_journal", FieldJournalItem::new,
            new Item.Properties().stacksTo(1));
    public static final Item BUILDERS_CHALK = item("builders_chalk", BuildersChalkItem::new,
            new Item.Properties().durability(64));
    public static final Item WATERING_CAN = item("watering_can", WateringCanItem::new,
            new Item.Properties().durability(32));
    public static final Item CAVE_MAPPER = item("cave_mapper", CaveMapperItem::new, new Item.Properties().stacksTo(1));
    public static final Item ENDER_SURVEYOR = item("ender_surveyor", EnderSurveyorItem::new,
            new Item.Properties().stacksTo(1));
    public static final Item FUNGAL_CULTIVATOR = item("fungal_cultivator", FungalCultivatorItem::new,
            new Item.Properties().durability(32));
    public static final Item HEAT_GAUGE = item("heat_gauge", HeatGaugeItem::new, new Item.Properties().stacksTo(1));

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of();
    }

    private static BlockBehaviour.Properties stone() {
        return props().strength(1.5f, 6f).requiresCorrectToolForDrops().sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties glass() {
        return props().strength(0.4f).sound(SoundType.GLASS).noOcclusion();
    }

    private static BlockBehaviour.Properties station() {
        return props().strength(50f, 1200f).sound(SoundType.STONE).lightLevel(s -> 12);
    }

    private static BlockBehaviour.Properties plant() {
        return props().noCollision().instabreak().sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY);
    }

    private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory,
                               BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, BeyondTheRealms.id(name));
        Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
        item(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
        return block;
    }

    private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BeyondTheRealms.id(name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        ITEMS.add(item);
        return item;
    }

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, BeyondTheRealms.id("main"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.btr.main"))
                .icon(() -> new ItemStack(ASTRAL_SHARD))
                .displayItems((params, output) -> ITEMS.forEach(output::accept))
                .build());
    }
}
