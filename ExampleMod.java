package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.*;
import java.util.stream.Collectors;

public class ExampleMod implements ModInitializer {

	private String player1 = null;
	private String player2 = null;
	private boolean playersAssigned = false;
	private boolean singlePlayerMode = false;

	private final int roundTimeSeconds = 900;
	private final Random random = new Random();

	private final Set<Block> usedBlocksP1 = new HashSet<>();
	private final Set<Block> usedBlocksP2 = new HashSet<>();

	private List<Block> allAvailableBlocks = null;

	private Block targetBlockP1;
	private Block targetBlockP2;
	private long roundStartTime;
	private boolean roundActive = false;
	private long lastCountdownTick = 0;
	private boolean oneMinuteWarningSent = false;

	private boolean p1SuccessThisRound = false;
	private boolean p2SuccessThisRound = false;
	private boolean p1SuccessMessageSent = false;
	private boolean p2SuccessMessageSent = false;

	private int p1Wins = 0;
	private int p2Wins = 0;
	private int draws = 0;
	private int roundsPlayed = 0;

	// Set of blocks to exclude
	private final Set<Block> excludedBlocks = new HashSet<>();

	@Override
	public void onInitialize() {
		System.out.println("[BlockGameMod] Loading all Minecraft blocks...");

		initializeExcludedBlocks();

		allAvailableBlocks = BuiltInRegistries.BLOCK.stream()
				// Only solid blocks (physical collision)
				.filter(block -> block.defaultBlockState().isSolid())
				// Filter out all excluded blocks
				.filter(block -> !excludedBlocks.contains(block))
				.collect(Collectors.toList());

		System.out.println("[BlockGameMod] Loaded " + allAvailableBlocks.size() + " common Overworld blocks!");
		System.out.println("[BlockGameMod] Use /startgame to begin!");
		System.out.println("[BlockGameMod] Excluded " + excludedBlocks.size() + " blocks");

		ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
		registerCommands();
	}

	private void initializeExcludedBlocks() {
		// ============ BLOCKS YOU CAN'T PHYSICALLY STAND ON ============
		// Non-solid blocks
		excludedBlocks.add(Blocks.AIR);
		excludedBlocks.add(Blocks.CAVE_AIR);
		excludedBlocks.add(Blocks.VOID_AIR);
		excludedBlocks.add(Blocks.WATER);
		excludedBlocks.add(Blocks.LAVA);
		excludedBlocks.add(Blocks.BUBBLE_COLUMN);

		// Plants & flowers (can't stand on - they break)
		excludedBlocks.add(Blocks.SHORT_GRASS);
		excludedBlocks.add(Blocks.TALL_GRASS);
		excludedBlocks.add(Blocks.FERN);
		excludedBlocks.add(Blocks.LARGE_FERN);
		excludedBlocks.add(Blocks.DEAD_BUSH);
		excludedBlocks.add(Blocks.SEAGRASS);
		excludedBlocks.add(Blocks.TALL_SEAGRASS);
		excludedBlocks.add(Blocks.KELP);
		excludedBlocks.add(Blocks.KELP_PLANT);
		excludedBlocks.add(Blocks.SWEET_BERRY_BUSH);
		excludedBlocks.add(Blocks.NETHER_SPROUTS);
		excludedBlocks.add(Blocks.CRIMSON_ROOTS);
		excludedBlocks.add(Blocks.WARPED_ROOTS);
		excludedBlocks.add(Blocks.HANGING_ROOTS);
		excludedBlocks.add(Blocks.SMALL_DRIPLEAF);
		excludedBlocks.add(Blocks.BIG_DRIPLEAF);
		excludedBlocks.add(Blocks.BIG_DRIPLEAF_STEM);
		excludedBlocks.add(Blocks.SPORE_BLOSSOM);
		excludedBlocks.add(Blocks.MOSS_CARPET);
		excludedBlocks.add(Blocks.PINK_PETALS);

		// Flowers
		excludedBlocks.add(Blocks.DANDELION);
		excludedBlocks.add(Blocks.POPPY);
		excludedBlocks.add(Blocks.BLUE_ORCHID);
		excludedBlocks.add(Blocks.ALLIUM);
		excludedBlocks.add(Blocks.AZURE_BLUET);
		excludedBlocks.add(Blocks.RED_TULIP);
		excludedBlocks.add(Blocks.ORANGE_TULIP);
		excludedBlocks.add(Blocks.WHITE_TULIP);
		excludedBlocks.add(Blocks.PINK_TULIP);
		excludedBlocks.add(Blocks.OXEYE_DAISY);
		excludedBlocks.add(Blocks.CORNFLOWER);
		excludedBlocks.add(Blocks.LILY_OF_THE_VALLEY);
		excludedBlocks.add(Blocks.WITHER_ROSE);
		excludedBlocks.add(Blocks.SUNFLOWER);
		excludedBlocks.add(Blocks.LILAC);
		excludedBlocks.add(Blocks.ROSE_BUSH);
		excludedBlocks.add(Blocks.PEONY);
		excludedBlocks.add(Blocks.CHORUS_FLOWER);

		// Crops
		excludedBlocks.add(Blocks.WHEAT);
		excludedBlocks.add(Blocks.CARROTS);
		excludedBlocks.add(Blocks.POTATOES);
		excludedBlocks.add(Blocks.BEETROOTS);
		excludedBlocks.add(Blocks.SUGAR_CANE);
		excludedBlocks.add(Blocks.BAMBOO);
		excludedBlocks.add(Blocks.BAMBOO_SAPLING);
		excludedBlocks.add(Blocks.COCOA);
		excludedBlocks.add(Blocks.NETHER_WART);
		excludedBlocks.add(Blocks.CAVE_VINES);
		excludedBlocks.add(Blocks.CAVE_VINES_PLANT);
		excludedBlocks.add(Blocks.TWISTING_VINES);
		excludedBlocks.add(Blocks.TWISTING_VINES_PLANT);
		excludedBlocks.add(Blocks.WEEPING_VINES);
		excludedBlocks.add(Blocks.WEEPING_VINES_PLANT);

		// Saplings
		excludedBlocks.add(Blocks.OAK_SAPLING);
		excludedBlocks.add(Blocks.SPRUCE_SAPLING);
		excludedBlocks.add(Blocks.BIRCH_SAPLING);
		excludedBlocks.add(Blocks.JUNGLE_SAPLING);
		excludedBlocks.add(Blocks.ACACIA_SAPLING);
		excludedBlocks.add(Blocks.DARK_OAK_SAPLING);
		excludedBlocks.add(Blocks.MANGROVE_PROPAGULE);
		excludedBlocks.add(Blocks.CHERRY_SAPLING);
		excludedBlocks.add(Blocks.AZALEA);
		excludedBlocks.add(Blocks.FLOWERING_AZALEA);
		excludedBlocks.add(Blocks.BROWN_MUSHROOM);
		excludedBlocks.add(Blocks.RED_MUSHROOM);
		excludedBlocks.add(Blocks.CRIMSON_FUNGUS);
		excludedBlocks.add(Blocks.WARPED_FUNGUS);

		// Carpets (can stand but not solid block)
		excludedBlocks.add(Blocks.WHITE_CARPET);
		excludedBlocks.add(Blocks.ORANGE_CARPET);
		excludedBlocks.add(Blocks.MAGENTA_CARPET);
		excludedBlocks.add(Blocks.LIGHT_BLUE_CARPET);
		excludedBlocks.add(Blocks.YELLOW_CARPET);
		excludedBlocks.add(Blocks.LIME_CARPET);
		excludedBlocks.add(Blocks.PINK_CARPET);
		excludedBlocks.add(Blocks.GRAY_CARPET);
		excludedBlocks.add(Blocks.LIGHT_GRAY_CARPET);
		excludedBlocks.add(Blocks.CYAN_CARPET);
		excludedBlocks.add(Blocks.PURPLE_CARPET);
		excludedBlocks.add(Blocks.BLUE_CARPET);
		excludedBlocks.add(Blocks.BROWN_CARPET);
		excludedBlocks.add(Blocks.GREEN_CARPET);
		excludedBlocks.add(Blocks.RED_CARPET);
		excludedBlocks.add(Blocks.BLACK_CARPET);
		excludedBlocks.add(Blocks.MOSS_CARPET);

		// Pressure plates (can stand but not solid block)
		excludedBlocks.add(Blocks.OAK_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.SPRUCE_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.BIRCH_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.JUNGLE_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.ACACIA_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.DARK_OAK_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.MANGROVE_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.CHERRY_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.CRIMSON_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.WARPED_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.STONE_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);

		// Buttons (can't stand on)
		excludedBlocks.add(Blocks.OAK_BUTTON);
		excludedBlocks.add(Blocks.SPRUCE_BUTTON);
		excludedBlocks.add(Blocks.BIRCH_BUTTON);
		excludedBlocks.add(Blocks.JUNGLE_BUTTON);
		excludedBlocks.add(Blocks.ACACIA_BUTTON);
		excludedBlocks.add(Blocks.DARK_OAK_BUTTON);
		excludedBlocks.add(Blocks.MANGROVE_BUTTON);
		excludedBlocks.add(Blocks.CHERRY_BUTTON);
		excludedBlocks.add(Blocks.CRIMSON_BUTTON);
		excludedBlocks.add(Blocks.WARPED_BUTTON);
		excludedBlocks.add(Blocks.STONE_BUTTON);
		excludedBlocks.add(Blocks.POLISHED_BLACKSTONE_BUTTON);

		// Rails
		excludedBlocks.add(Blocks.RAIL);
		excludedBlocks.add(Blocks.POWERED_RAIL);
		excludedBlocks.add(Blocks.DETECTOR_RAIL);
		excludedBlocks.add(Blocks.ACTIVATOR_RAIL);

		// Redstone components
		excludedBlocks.add(Blocks.REDSTONE_WIRE);
		excludedBlocks.add(Blocks.REPEATER);
		excludedBlocks.add(Blocks.COMPARATOR);
		excludedBlocks.add(Blocks.LEVER);
		excludedBlocks.add(Blocks.TRIPWIRE);
		excludedBlocks.add(Blocks.TRIPWIRE_HOOK);

		// Torches & lights
		excludedBlocks.add(Blocks.TORCH);
		excludedBlocks.add(Blocks.WALL_TORCH);
		excludedBlocks.add(Blocks.SOUL_TORCH);
		excludedBlocks.add(Blocks.SOUL_WALL_TORCH);
		excludedBlocks.add(Blocks.REDSTONE_TORCH);
		excludedBlocks.add(Blocks.REDSTONE_WALL_TORCH);

		// Heads (can't stand on)
		excludedBlocks.add(Blocks.SKELETON_SKULL);
		excludedBlocks.add(Blocks.SKELETON_WALL_SKULL);
		excludedBlocks.add(Blocks.WITHER_SKELETON_SKULL);
		excludedBlocks.add(Blocks.WITHER_SKELETON_WALL_SKULL);
		excludedBlocks.add(Blocks.ZOMBIE_HEAD);
		excludedBlocks.add(Blocks.ZOMBIE_WALL_HEAD);
		excludedBlocks.add(Blocks.PLAYER_HEAD);
		excludedBlocks.add(Blocks.PLAYER_WALL_HEAD);
		excludedBlocks.add(Blocks.CREEPER_HEAD);
		excludedBlocks.add(Blocks.CREEPER_WALL_HEAD);
		excludedBlocks.add(Blocks.DRAGON_HEAD);
		excludedBlocks.add(Blocks.DRAGON_WALL_HEAD);
		excludedBlocks.add(Blocks.PIGLIN_HEAD);
		excludedBlocks.add(Blocks.PIGLIN_WALL_HEAD);

		// Signs
		excludedBlocks.add(Blocks.OAK_SIGN);
		excludedBlocks.add(Blocks.OAK_WALL_SIGN);
		excludedBlocks.add(Blocks.SPRUCE_SIGN);
		excludedBlocks.add(Blocks.SPRUCE_WALL_SIGN);
		excludedBlocks.add(Blocks.BIRCH_SIGN);
		excludedBlocks.add(Blocks.BIRCH_WALL_SIGN);
		excludedBlocks.add(Blocks.JUNGLE_SIGN);
		excludedBlocks.add(Blocks.JUNGLE_WALL_SIGN);
		excludedBlocks.add(Blocks.ACACIA_SIGN);
		excludedBlocks.add(Blocks.ACACIA_WALL_SIGN);
		excludedBlocks.add(Blocks.DARK_OAK_SIGN);
		excludedBlocks.add(Blocks.DARK_OAK_WALL_SIGN);
		excludedBlocks.add(Blocks.MANGROVE_SIGN);
		excludedBlocks.add(Blocks.MANGROVE_WALL_SIGN);
		excludedBlocks.add(Blocks.CHERRY_SIGN);
		excludedBlocks.add(Blocks.CHERRY_WALL_SIGN);
		excludedBlocks.add(Blocks.CRIMSON_SIGN);
		excludedBlocks.add(Blocks.CRIMSON_WALL_SIGN);
		excludedBlocks.add(Blocks.WARPED_SIGN);
		excludedBlocks.add(Blocks.WARPED_WALL_SIGN);

		// Hanging signs
		excludedBlocks.add(Blocks.OAK_HANGING_SIGN);
		excludedBlocks.add(Blocks.SPRUCE_HANGING_SIGN);
		excludedBlocks.add(Blocks.BIRCH_HANGING_SIGN);
		excludedBlocks.add(Blocks.JUNGLE_HANGING_SIGN);
		excludedBlocks.add(Blocks.ACACIA_HANGING_SIGN);
		excludedBlocks.add(Blocks.DARK_OAK_HANGING_SIGN);
		excludedBlocks.add(Blocks.MANGROVE_HANGING_SIGN);
		excludedBlocks.add(Blocks.CHERRY_HANGING_SIGN);
		excludedBlocks.add(Blocks.CRIMSON_HANGING_SIGN);
		excludedBlocks.add(Blocks.WARPED_HANGING_SIGN);

		// Banners
		excludedBlocks.add(Blocks.WHITE_BANNER);
		excludedBlocks.add(Blocks.WHITE_WALL_BANNER);
		excludedBlocks.add(Blocks.ORANGE_BANNER);
		excludedBlocks.add(Blocks.ORANGE_WALL_BANNER);
		excludedBlocks.add(Blocks.MAGENTA_BANNER);
		excludedBlocks.add(Blocks.MAGENTA_WALL_BANNER);
		excludedBlocks.add(Blocks.LIGHT_BLUE_BANNER);
		excludedBlocks.add(Blocks.LIGHT_BLUE_WALL_BANNER);
		excludedBlocks.add(Blocks.YELLOW_BANNER);
		excludedBlocks.add(Blocks.YELLOW_WALL_BANNER);
		excludedBlocks.add(Blocks.LIME_BANNER);
		excludedBlocks.add(Blocks.LIME_WALL_BANNER);
		excludedBlocks.add(Blocks.PINK_BANNER);
		excludedBlocks.add(Blocks.PINK_WALL_BANNER);
		excludedBlocks.add(Blocks.GRAY_BANNER);
		excludedBlocks.add(Blocks.GRAY_WALL_BANNER);
		excludedBlocks.add(Blocks.LIGHT_GRAY_BANNER);
		excludedBlocks.add(Blocks.LIGHT_GRAY_WALL_BANNER);
		excludedBlocks.add(Blocks.CYAN_BANNER);
		excludedBlocks.add(Blocks.CYAN_WALL_BANNER);
		excludedBlocks.add(Blocks.PURPLE_BANNER);
		excludedBlocks.add(Blocks.PURPLE_WALL_BANNER);
		excludedBlocks.add(Blocks.BLUE_BANNER);
		excludedBlocks.add(Blocks.BLUE_WALL_BANNER);
		excludedBlocks.add(Blocks.BROWN_BANNER);
		excludedBlocks.add(Blocks.BROWN_WALL_BANNER);
		excludedBlocks.add(Blocks.GREEN_BANNER);
		excludedBlocks.add(Blocks.GREEN_WALL_BANNER);
		excludedBlocks.add(Blocks.RED_BANNER);
		excludedBlocks.add(Blocks.RED_WALL_BANNER);
		excludedBlocks.add(Blocks.BLACK_BANNER);
		excludedBlocks.add(Blocks.BLACK_WALL_BANNER);

		// Other non-solid blocks
		excludedBlocks.add(Blocks.LADDER);
		excludedBlocks.add(Blocks.VINE);
		excludedBlocks.add(Blocks.GLOW_LICHEN);
		excludedBlocks.add(Blocks.SCAFFOLDING);
		excludedBlocks.add(Blocks.CAKE);
		excludedBlocks.add(Blocks.CANDLE);
		excludedBlocks.add(Blocks.WHITE_CANDLE);
		excludedBlocks.add(Blocks.ORANGE_CANDLE);
		excludedBlocks.add(Blocks.MAGENTA_CANDLE);
		excludedBlocks.add(Blocks.LIGHT_BLUE_CANDLE);
		excludedBlocks.add(Blocks.YELLOW_CANDLE);
		excludedBlocks.add(Blocks.LIME_CANDLE);
		excludedBlocks.add(Blocks.PINK_CANDLE);
		excludedBlocks.add(Blocks.GRAY_CANDLE);
		excludedBlocks.add(Blocks.LIGHT_GRAY_CANDLE);
		excludedBlocks.add(Blocks.CYAN_CANDLE);
		excludedBlocks.add(Blocks.PURPLE_CANDLE);
		excludedBlocks.add(Blocks.BLUE_CANDLE);
		excludedBlocks.add(Blocks.BROWN_CANDLE);
		excludedBlocks.add(Blocks.GREEN_CANDLE);
		excludedBlocks.add(Blocks.RED_CANDLE);
		excludedBlocks.add(Blocks.BLACK_CANDLE);
		excludedBlocks.add(Blocks.CANDLE_CAKE);
		excludedBlocks.add(Blocks.END_ROD);
		excludedBlocks.add(Blocks.LIGHTNING_ROD);
		excludedBlocks.add(Blocks.BELL);
		excludedBlocks.add(Blocks.CAMPFIRE);
		excludedBlocks.add(Blocks.SOUL_CAMPFIRE);
		excludedBlocks.add(Blocks.LANTERN);
		excludedBlocks.add(Blocks.SOUL_LANTERN);
		excludedBlocks.add(Blocks.CONDUIT);
		excludedBlocks.add(Blocks.DECORATED_POT);
		excludedBlocks.add(Blocks.FROGSPAWN);
		excludedBlocks.add(Blocks.TURTLE_EGG);
		excludedBlocks.add(Blocks.SNIFFER_EGG);

		// ============ CORAL BLOCKS - ALL REMOVED ============
		// Coral fans
		excludedBlocks.add(Blocks.TUBE_CORAL_FAN);
		excludedBlocks.add(Blocks.BRAIN_CORAL_FAN);
		excludedBlocks.add(Blocks.BUBBLE_CORAL_FAN);
		excludedBlocks.add(Blocks.FIRE_CORAL_FAN);
		excludedBlocks.add(Blocks.HORN_CORAL_FAN);
		excludedBlocks.add(Blocks.DEAD_TUBE_CORAL_FAN);
		excludedBlocks.add(Blocks.DEAD_BRAIN_CORAL_FAN);
		excludedBlocks.add(Blocks.DEAD_BUBBLE_CORAL_FAN);
		excludedBlocks.add(Blocks.DEAD_FIRE_CORAL_FAN);
		excludedBlocks.add(Blocks.DEAD_HORN_CORAL_FAN);

		// Coral wall fans
		excludedBlocks.add(Blocks.TUBE_CORAL_WALL_FAN);
		excludedBlocks.add(Blocks.BRAIN_CORAL_WALL_FAN);
		excludedBlocks.add(Blocks.BUBBLE_CORAL_WALL_FAN);
		excludedBlocks.add(Blocks.FIRE_CORAL_WALL_FAN);
		excludedBlocks.add(Blocks.HORN_CORAL_WALL_FAN);
		excludedBlocks.add(Blocks.DEAD_TUBE_CORAL_WALL_FAN);
		excludedBlocks.add(Blocks.DEAD_BRAIN_CORAL_WALL_FAN);
		excludedBlocks.add(Blocks.DEAD_BUBBLE_CORAL_WALL_FAN);
		excludedBlocks.add(Blocks.DEAD_FIRE_CORAL_WALL_FAN);
		excludedBlocks.add(Blocks.DEAD_HORN_CORAL_WALL_FAN);

		// Coral plants
		excludedBlocks.add(Blocks.TUBE_CORAL);
		excludedBlocks.add(Blocks.BRAIN_CORAL);
		excludedBlocks.add(Blocks.BUBBLE_CORAL);
		excludedBlocks.add(Blocks.FIRE_CORAL);
		excludedBlocks.add(Blocks.HORN_CORAL);
		excludedBlocks.add(Blocks.DEAD_TUBE_CORAL);
		excludedBlocks.add(Blocks.DEAD_BRAIN_CORAL);
		excludedBlocks.add(Blocks.DEAD_BUBBLE_CORAL);
		excludedBlocks.add(Blocks.DEAD_FIRE_CORAL);
		excludedBlocks.add(Blocks.DEAD_HORN_CORAL);

		// Coral blocks
		excludedBlocks.add(Blocks.TUBE_CORAL_BLOCK);
		excludedBlocks.add(Blocks.BRAIN_CORAL_BLOCK);
		excludedBlocks.add(Blocks.BUBBLE_CORAL_BLOCK);
		excludedBlocks.add(Blocks.FIRE_CORAL_BLOCK);
		excludedBlocks.add(Blocks.HORN_CORAL_BLOCK);
		excludedBlocks.add(Blocks.DEAD_TUBE_CORAL_BLOCK);
		excludedBlocks.add(Blocks.DEAD_BRAIN_CORAL_BLOCK);
		excludedBlocks.add(Blocks.DEAD_BUBBLE_CORAL_BLOCK);
		excludedBlocks.add(Blocks.DEAD_FIRE_CORAL_BLOCK);
		excludedBlocks.add(Blocks.DEAD_HORN_CORAL_BLOCK);

		// ============ OCEAN MONUMENT BLOCKS - ALL REMOVED ============
		excludedBlocks.add(Blocks.PRISMARINE);
		excludedBlocks.add(Blocks.PRISMARINE_BRICKS);
		excludedBlocks.add(Blocks.DARK_PRISMARINE);
		excludedBlocks.add(Blocks.PRISMARINE_SLAB);
		excludedBlocks.add(Blocks.PRISMARINE_BRICK_SLAB);
		excludedBlocks.add(Blocks.DARK_PRISMARINE_SLAB);
		excludedBlocks.add(Blocks.PRISMARINE_STAIRS);
		excludedBlocks.add(Blocks.PRISMARINE_BRICK_STAIRS);
		excludedBlocks.add(Blocks.DARK_PRISMARINE_STAIRS);
		excludedBlocks.add(Blocks.PRISMARINE_WALL);
		excludedBlocks.add(Blocks.SEA_LANTERN);
		excludedBlocks.add(Blocks.WET_SPONGE);
		excludedBlocks.add(Blocks.SPONGE);

		// ============ SHULKER BOXES - ALL TYPES REMOVED ============
		excludedBlocks.add(Blocks.SHULKER_BOX);
		excludedBlocks.add(Blocks.WHITE_SHULKER_BOX);
		excludedBlocks.add(Blocks.ORANGE_SHULKER_BOX);
		excludedBlocks.add(Blocks.MAGENTA_SHULKER_BOX);
		excludedBlocks.add(Blocks.LIGHT_BLUE_SHULKER_BOX);
		excludedBlocks.add(Blocks.YELLOW_SHULKER_BOX);
		excludedBlocks.add(Blocks.LIME_SHULKER_BOX);
		excludedBlocks.add(Blocks.PINK_SHULKER_BOX);
		excludedBlocks.add(Blocks.GRAY_SHULKER_BOX);
		excludedBlocks.add(Blocks.LIGHT_GRAY_SHULKER_BOX);
		excludedBlocks.add(Blocks.CYAN_SHULKER_BOX);
		excludedBlocks.add(Blocks.PURPLE_SHULKER_BOX);
		excludedBlocks.add(Blocks.BLUE_SHULKER_BOX);
		excludedBlocks.add(Blocks.BROWN_SHULKER_BOX);
		excludedBlocks.add(Blocks.GREEN_SHULKER_BOX);
		excludedBlocks.add(Blocks.RED_SHULKER_BOX);
		excludedBlocks.add(Blocks.BLACK_SHULKER_BOX);

		// ============ REMOVE ALL WAXED & OXIDIZED COPPER VARIANTS ============
		// Waxed variants - ALL REMOVED
		excludedBlocks.add(Blocks.WAXED_COPPER_BLOCK);
		excludedBlocks.add(Blocks.WAXED_EXPOSED_COPPER);
		excludedBlocks.add(Blocks.WAXED_WEATHERED_COPPER);
		excludedBlocks.add(Blocks.WAXED_OXIDIZED_COPPER);
		excludedBlocks.add(Blocks.WAXED_CUT_COPPER);
		excludedBlocks.add(Blocks.WAXED_EXPOSED_CUT_COPPER);
		excludedBlocks.add(Blocks.WAXED_WEATHERED_CUT_COPPER);
		excludedBlocks.add(Blocks.WAXED_OXIDIZED_CUT_COPPER);
		excludedBlocks.add(Blocks.WAXED_CUT_COPPER_SLAB);
		excludedBlocks.add(Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB);
		excludedBlocks.add(Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB);
		excludedBlocks.add(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB);
		excludedBlocks.add(Blocks.WAXED_CUT_COPPER_STAIRS);
		excludedBlocks.add(Blocks.WAXED_EXPOSED_CUT_COPPER_STAIRS);
		excludedBlocks.add(Blocks.WAXED_WEATHERED_CUT_COPPER_STAIRS);
		excludedBlocks.add(Blocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS);
		excludedBlocks.add(Blocks.WAXED_CHISELED_COPPER);
		excludedBlocks.add(Blocks.WAXED_EXPOSED_CHISELED_COPPER);
		excludedBlocks.add(Blocks.WAXED_WEATHERED_CHISELED_COPPER);
		excludedBlocks.add(Blocks.WAXED_OXIDIZED_CHISELED_COPPER);
		excludedBlocks.add(Blocks.WAXED_COPPER_GRATE);
		excludedBlocks.add(Blocks.WAXED_EXPOSED_COPPER_GRATE);
		excludedBlocks.add(Blocks.WAXED_WEATHERED_COPPER_GRATE);
		excludedBlocks.add(Blocks.WAXED_OXIDIZED_COPPER_GRATE);
		excludedBlocks.add(Blocks.WAXED_COPPER_BULB);
		excludedBlocks.add(Blocks.WAXED_EXPOSED_COPPER_BULB);
		excludedBlocks.add(Blocks.WAXED_WEATHERED_COPPER_BULB);
		excludedBlocks.add(Blocks.WAXED_OXIDIZED_COPPER_BULB);
		excludedBlocks.add(Blocks.WAXED_COPPER_DOOR);
		excludedBlocks.add(Blocks.WAXED_EXPOSED_COPPER_DOOR);
		excludedBlocks.add(Blocks.WAXED_WEATHERED_COPPER_DOOR);
		excludedBlocks.add(Blocks.WAXED_OXIDIZED_COPPER_DOOR);
		excludedBlocks.add(Blocks.WAXED_COPPER_TRAPDOOR);
		excludedBlocks.add(Blocks.WAXED_EXPOSED_COPPER_TRAPDOOR);
		excludedBlocks.add(Blocks.WAXED_WEATHERED_COPPER_TRAPDOOR);
		excludedBlocks.add(Blocks.WAXED_OXIDIZED_COPPER_TRAPDOOR);

		// Oxidized/exposed/weathered variants (non-waxed) - ALL REMOVED

		excludedBlocks.add(Blocks.EXPOSED_COPPER);
		excludedBlocks.add(Blocks.WEATHERED_COPPER);
		excludedBlocks.add(Blocks.OXIDIZED_COPPER);
		excludedBlocks.add(Blocks.EXPOSED_CUT_COPPER);
		excludedBlocks.add(Blocks.WEATHERED_CUT_COPPER);
		excludedBlocks.add(Blocks.OXIDIZED_CUT_COPPER);
		excludedBlocks.add(Blocks.EXPOSED_CUT_COPPER_SLAB);
		excludedBlocks.add(Blocks.WEATHERED_CUT_COPPER_SLAB);
		excludedBlocks.add(Blocks.OXIDIZED_CUT_COPPER_SLAB);
		excludedBlocks.add(Blocks.EXPOSED_CUT_COPPER_STAIRS);
		excludedBlocks.add(Blocks.WEATHERED_CUT_COPPER_STAIRS);
		excludedBlocks.add(Blocks.OXIDIZED_CUT_COPPER_STAIRS);
		excludedBlocks.add(Blocks.EXPOSED_CHISELED_COPPER);
		excludedBlocks.add(Blocks.WEATHERED_CHISELED_COPPER);
		excludedBlocks.add(Blocks.OXIDIZED_CHISELED_COPPER);
		excludedBlocks.add(Blocks.EXPOSED_COPPER_GRATE);
		excludedBlocks.add(Blocks.WEATHERED_COPPER_GRATE);
		excludedBlocks.add(Blocks.OXIDIZED_COPPER_GRATE);
		excludedBlocks.add(Blocks.EXPOSED_COPPER_BULB);
		excludedBlocks.add(Blocks.WEATHERED_COPPER_BULB);
		excludedBlocks.add(Blocks.OXIDIZED_COPPER_BULB);
		excludedBlocks.add(Blocks.EXPOSED_COPPER_DOOR);
		excludedBlocks.add(Blocks.WEATHERED_COPPER_DOOR);
		excludedBlocks.add(Blocks.OXIDIZED_COPPER_DOOR);
		excludedBlocks.add(Blocks.EXPOSED_COPPER_TRAPDOOR);
		excludedBlocks.add(Blocks.WEATHERED_COPPER_TRAPDOOR);
		excludedBlocks.add(Blocks.OXIDIZED_COPPER_TRAPDOOR);

		// ============ REMOVE HARD-TO-FIND BIOME BLOCKS ============

		// MANGROVE SWAMP - ALL REMOVED
		excludedBlocks.add(Blocks.MANGROVE_LOG);
		excludedBlocks.add(Blocks.MANGROVE_WOOD);
		excludedBlocks.add(Blocks.STRIPPED_MANGROVE_LOG);
		excludedBlocks.add(Blocks.STRIPPED_MANGROVE_WOOD);
		excludedBlocks.add(Blocks.MANGROVE_PLANKS);
		excludedBlocks.add(Blocks.MANGROVE_SLAB);
		excludedBlocks.add(Blocks.MANGROVE_STAIRS);
		excludedBlocks.add(Blocks.MANGROVE_FENCE);
		excludedBlocks.add(Blocks.MANGROVE_FENCE_GATE);
		excludedBlocks.add(Blocks.MANGROVE_DOOR);
		excludedBlocks.add(Blocks.MANGROVE_TRAPDOOR);
		excludedBlocks.add(Blocks.MANGROVE_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.MANGROVE_BUTTON);
		excludedBlocks.add(Blocks.MANGROVE_SIGN);
		excludedBlocks.add(Blocks.MANGROVE_WALL_SIGN);
		excludedBlocks.add(Blocks.MANGROVE_HANGING_SIGN);
		excludedBlocks.add(Blocks.MANGROVE_PROPAGULE);
		excludedBlocks.add(Blocks.MUD);
		excludedBlocks.add(Blocks.PACKED_MUD);
		excludedBlocks.add(Blocks.MUD_BRICKS);
		excludedBlocks.add(Blocks.MUD_BRICK_SLAB);
		excludedBlocks.add(Blocks.MUD_BRICK_STAIRS);
		excludedBlocks.add(Blocks.MUD_BRICK_WALL);

		// CHERRY BLOSSOM - ALL REMOVED
		excludedBlocks.add(Blocks.CHERRY_LOG);
		excludedBlocks.add(Blocks.CHERRY_WOOD);
		excludedBlocks.add(Blocks.STRIPPED_CHERRY_LOG);
		excludedBlocks.add(Blocks.STRIPPED_CHERRY_WOOD);
		excludedBlocks.add(Blocks.CHERRY_PLANKS);
		excludedBlocks.add(Blocks.CHERRY_SLAB);
		excludedBlocks.add(Blocks.CHERRY_STAIRS);
		excludedBlocks.add(Blocks.CHERRY_FENCE);
		excludedBlocks.add(Blocks.CHERRY_FENCE_GATE);
		excludedBlocks.add(Blocks.CHERRY_DOOR);
		excludedBlocks.add(Blocks.CHERRY_TRAPDOOR);
		excludedBlocks.add(Blocks.CHERRY_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.CHERRY_BUTTON);
		excludedBlocks.add(Blocks.CHERRY_SIGN);
		excludedBlocks.add(Blocks.CHERRY_WALL_SIGN);
		excludedBlocks.add(Blocks.CHERRY_HANGING_SIGN);
		excludedBlocks.add(Blocks.CHERRY_SAPLING);
		excludedBlocks.add(Blocks.PINK_PETALS);

		// ANCIENT CITY - ALL REMOVED
		excludedBlocks.add(Blocks.SCULK);
		excludedBlocks.add(Blocks.SCULK_VEIN);
		excludedBlocks.add(Blocks.SCULK_CATALYST);
		excludedBlocks.add(Blocks.SCULK_SHRIEKER);
		excludedBlocks.add(Blocks.SCULK_SENSOR);
		excludedBlocks.add(Blocks.CALIBRATED_SCULK_SENSOR);
		excludedBlocks.add(Blocks.REINFORCED_DEEPSLATE);

		// DEEPSLATE variants (ancient city/deep dark) - ALL REMOVED
		excludedBlocks.add(Blocks.DEEPSLATE);
		excludedBlocks.add(Blocks.COBBLED_DEEPSLATE);
		excludedBlocks.add(Blocks.POLISHED_DEEPSLATE);
		excludedBlocks.add(Blocks.DEEPSLATE_TILES);
		excludedBlocks.add(Blocks.DEEPSLATE_BRICKS);
		excludedBlocks.add(Blocks.CRACKED_DEEPSLATE_BRICKS);
		excludedBlocks.add(Blocks.CRACKED_DEEPSLATE_TILES);
		excludedBlocks.add(Blocks.CHISELED_DEEPSLATE);
		excludedBlocks.add(Blocks.DEEPSLATE_BRICK_SLAB);
		excludedBlocks.add(Blocks.DEEPSLATE_BRICK_STAIRS);
		excludedBlocks.add(Blocks.DEEPSLATE_BRICK_WALL);
		excludedBlocks.add(Blocks.DEEPSLATE_TILE_SLAB);
		excludedBlocks.add(Blocks.DEEPSLATE_TILE_STAIRS);
		excludedBlocks.add(Blocks.DEEPSLATE_TILE_WALL);
		excludedBlocks.add(Blocks.COBBLED_DEEPSLATE_SLAB);
		excludedBlocks.add(Blocks.COBBLED_DEEPSLATE_STAIRS);
		excludedBlocks.add(Blocks.COBBLED_DEEPSLATE_WALL);
		excludedBlocks.add(Blocks.POLISHED_DEEPSLATE_SLAB);
		excludedBlocks.add(Blocks.POLISHED_DEEPSLATE_STAIRS);
		excludedBlocks.add(Blocks.POLISHED_DEEPSLATE_WALL);

		// ============ END-ONLY BLOCKS ============
		excludedBlocks.add(Blocks.END_STONE);
		excludedBlocks.add(Blocks.END_STONE_BRICKS);
		excludedBlocks.add(Blocks.END_STONE_BRICK_SLAB);
		excludedBlocks.add(Blocks.END_STONE_BRICK_STAIRS);
		excludedBlocks.add(Blocks.END_STONE_BRICK_WALL);
		excludedBlocks.add(Blocks.PURPUR_BLOCK);
		excludedBlocks.add(Blocks.PURPUR_PILLAR);
		excludedBlocks.add(Blocks.PURPUR_SLAB);
		excludedBlocks.add(Blocks.PURPUR_STAIRS);
		excludedBlocks.add(Blocks.END_ROD);
		excludedBlocks.add(Blocks.END_GATEWAY);
		excludedBlocks.add(Blocks.END_PORTAL);
		excludedBlocks.add(Blocks.END_PORTAL_FRAME);
		excludedBlocks.add(Blocks.DRAGON_EGG);
		excludedBlocks.add(Blocks.DRAGON_HEAD);
		excludedBlocks.add(Blocks.DRAGON_WALL_HEAD);
		excludedBlocks.add(Blocks.CHORUS_PLANT);
		excludedBlocks.add(Blocks.CHORUS_FLOWER);

		// ============ NETHER-ONLY BLOCKS ============
		// Nether terrain blocks
		excludedBlocks.add(Blocks.NETHERRACK);
		excludedBlocks.add(Blocks.CRIMSON_NYLIUM);
		excludedBlocks.add(Blocks.WARPED_NYLIUM);
		excludedBlocks.add(Blocks.SOUL_SAND);
		excludedBlocks.add(Blocks.SOUL_SOIL);
		excludedBlocks.add(Blocks.BASALT);
		excludedBlocks.add(Blocks.POLISHED_BASALT);
		excludedBlocks.add(Blocks.SMOOTH_BASALT);
		excludedBlocks.add(Blocks.BLACKSTONE);
		excludedBlocks.add(Blocks.GILDED_BLACKSTONE);
		excludedBlocks.add(Blocks.POLISHED_BLACKSTONE);
		excludedBlocks.add(Blocks.POLISHED_BLACKSTONE_BRICKS);
		excludedBlocks.add(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
		excludedBlocks.add(Blocks.CHISELED_POLISHED_BLACKSTONE);
		excludedBlocks.add(Blocks.NETHER_GOLD_ORE);
		excludedBlocks.add(Blocks.NETHER_QUARTZ_ORE);
		excludedBlocks.add(Blocks.ANCIENT_DEBRIS);

		// Nether wood blocks
		excludedBlocks.add(Blocks.CRIMSON_STEM);
		excludedBlocks.add(Blocks.WARPED_STEM);
		excludedBlocks.add(Blocks.STRIPPED_CRIMSON_STEM);
		excludedBlocks.add(Blocks.STRIPPED_WARPED_STEM);
		excludedBlocks.add(Blocks.CRIMSON_HYPHAE);
		excludedBlocks.add(Blocks.WARPED_HYPHAE);
		excludedBlocks.add(Blocks.STRIPPED_CRIMSON_HYPHAE);
		excludedBlocks.add(Blocks.STRIPPED_WARPED_HYPHAE);
		excludedBlocks.add(Blocks.CRIMSON_PLANKS);
		excludedBlocks.add(Blocks.WARPED_PLANKS);
		excludedBlocks.add(Blocks.CRIMSON_SLAB);
		excludedBlocks.add(Blocks.WARPED_SLAB);
		excludedBlocks.add(Blocks.CRIMSON_STAIRS);
		excludedBlocks.add(Blocks.WARPED_STAIRS);
		excludedBlocks.add(Blocks.CRIMSON_FENCE);
		excludedBlocks.add(Blocks.WARPED_FENCE);
		excludedBlocks.add(Blocks.CRIMSON_FENCE_GATE);
		excludedBlocks.add(Blocks.WARPED_FENCE_GATE);
		excludedBlocks.add(Blocks.CRIMSON_DOOR);
		excludedBlocks.add(Blocks.WARPED_DOOR);
		excludedBlocks.add(Blocks.CRIMSON_TRAPDOOR);
		excludedBlocks.add(Blocks.WARPED_TRAPDOOR);
		excludedBlocks.add(Blocks.CRIMSON_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.WARPED_PRESSURE_PLATE);
		excludedBlocks.add(Blocks.CRIMSON_BUTTON);
		excludedBlocks.add(Blocks.WARPED_BUTTON);

		// Nether vegetation
		excludedBlocks.add(Blocks.NETHER_SPROUTS);
		excludedBlocks.add(Blocks.CRIMSON_ROOTS);
		excludedBlocks.add(Blocks.WARPED_ROOTS);
		excludedBlocks.add(Blocks.CRIMSON_FUNGUS);
		excludedBlocks.add(Blocks.WARPED_FUNGUS);
		excludedBlocks.add(Blocks.WEEPING_VINES);
		excludedBlocks.add(Blocks.WEEPING_VINES_PLANT);
		excludedBlocks.add(Blocks.TWISTING_VINES);
		excludedBlocks.add(Blocks.TWISTING_VINES_PLANT);
		excludedBlocks.add(Blocks.NETHER_WART);
		excludedBlocks.add(Blocks.NETHER_WART_BLOCK);
		excludedBlocks.add(Blocks.WARPED_WART_BLOCK);
		excludedBlocks.add(Blocks.SHROOMLIGHT);

		// Nether brick blocks
		excludedBlocks.add(Blocks.NETHER_BRICKS);
		excludedBlocks.add(Blocks.NETHER_BRICK_SLAB);
		excludedBlocks.add(Blocks.NETHER_BRICK_STAIRS);
		excludedBlocks.add(Blocks.NETHER_BRICK_WALL);
		excludedBlocks.add(Blocks.CRACKED_NETHER_BRICKS);
		excludedBlocks.add(Blocks.CHISELED_NETHER_BRICKS);
		excludedBlocks.add(Blocks.RED_NETHER_BRICKS);
		excludedBlocks.add(Blocks.RED_NETHER_BRICK_SLAB);
		excludedBlocks.add(Blocks.RED_NETHER_BRICK_STAIRS);
		excludedBlocks.add(Blocks.RED_NETHER_BRICK_WALL);

		// Nether ores and minerals
		excludedBlocks.add(Blocks.NETHERITE_BLOCK);
		excludedBlocks.add(Blocks.ANCIENT_DEBRIS);
		excludedBlocks.add(Blocks.QUARTZ_BLOCK);
		excludedBlocks.add(Blocks.QUARTZ_SLAB);
		excludedBlocks.add(Blocks.QUARTZ_STAIRS);
		excludedBlocks.add(Blocks.QUARTZ_PILLAR);
		excludedBlocks.add(Blocks.CHISELED_QUARTZ_BLOCK);
		excludedBlocks.add(Blocks.QUARTZ_BRICKS);
		excludedBlocks.add(Blocks.SMOOTH_QUARTZ);
		excludedBlocks.add(Blocks.SMOOTH_QUARTZ_SLAB);
		excludedBlocks.add(Blocks.SMOOTH_QUARTZ_STAIRS);

		// Nether miscellaneous
		excludedBlocks.add(Blocks.MAGMA_BLOCK);
		excludedBlocks.add(Blocks.GLOWSTONE);
		excludedBlocks.add(Blocks.SOUL_LANTERN);
		excludedBlocks.add(Blocks.SOUL_TORCH);
		excludedBlocks.add(Blocks.SOUL_WALL_TORCH);
		excludedBlocks.add(Blocks.SOUL_CAMPFIRE);
		excludedBlocks.add(Blocks.RESPAWN_ANCHOR);
		excludedBlocks.add(Blocks.LODESTONE);

		// ============ UNOBTAINABLE IN SURVIVAL ============
		excludedBlocks.add(Blocks.BEDROCK);
		excludedBlocks.add(Blocks.COMMAND_BLOCK);
		excludedBlocks.add(Blocks.REPEATING_COMMAND_BLOCK);
		excludedBlocks.add(Blocks.CHAIN_COMMAND_BLOCK);
		excludedBlocks.add(Blocks.BARRIER);
		excludedBlocks.add(Blocks.STRUCTURE_BLOCK);
		excludedBlocks.add(Blocks.STRUCTURE_VOID);
		excludedBlocks.add(Blocks.JIGSAW);
		excludedBlocks.add(Blocks.LIGHT);

		// Technical/unobtainable blocks
		excludedBlocks.add(Blocks.FARMLAND);
		excludedBlocks.add(Blocks.DIRT_PATH);
		excludedBlocks.add(Blocks.FROSTED_ICE);
		excludedBlocks.add(Blocks.POWDER_SNOW);
		excludedBlocks.add(Blocks.SPAWNER);
		excludedBlocks.add(Blocks.TRIAL_SPAWNER);
		excludedBlocks.add(Blocks.VAULT);

		// Budding amethyst (obtainable only through silk touch in creative)
		excludedBlocks.add(Blocks.BUDDING_AMETHYST);

		// Infested blocks
		excludedBlocks.add(Blocks.INFESTED_CHISELED_STONE_BRICKS);
		excludedBlocks.add(Blocks.INFESTED_COBBLESTONE);
		excludedBlocks.add(Blocks.INFESTED_CRACKED_STONE_BRICKS);
		excludedBlocks.add(Blocks.INFESTED_DEEPSLATE);
		excludedBlocks.add(Blocks.INFESTED_MOSSY_STONE_BRICKS);
		excludedBlocks.add(Blocks.INFESTED_STONE);
		excludedBlocks.add(Blocks.INFESTED_STONE_BRICKS);

		// Portal blocks
		excludedBlocks.add(Blocks.NETHER_PORTAL);
		excludedBlocks.add(Blocks.END_PORTAL);
		excludedBlocks.add(Blocks.END_PORTAL_FRAME);
		excludedBlocks.add(Blocks.END_GATEWAY);

		// Unobtainable decorative blocks
		excludedBlocks.add(Blocks.PETRIFIED_OAK_SLAB);
	}

	// Rest of the class remains exactly the same...
	// (Include all the methods below: getRandomUniqueBlock, registerCommands,
	// startNewRound, onServerTick, checkPlayerPositions, checkRound,
	// isPlayerOnTarget, broadcastToPlayers, broadcastToPlayer)

	private Block getRandomUniqueBlock(Set<Block> usedBlocks) {
		if (usedBlocks.size() >= allAvailableBlocks.size()) {
			usedBlocks.clear();
		}

		List<Block> availableBlocks = allAvailableBlocks.stream()
				.filter(block -> !usedBlocks.contains(block))
				.collect(Collectors.toList());

		if (availableBlocks.isEmpty()) {
			usedBlocks.clear();
			availableBlocks = new ArrayList<>(allAvailableBlocks);
		}

		Block selected = availableBlocks.get(random.nextInt(availableBlocks.size()));
		usedBlocks.add(selected);
		return selected;
	}

	private void registerCommands() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("startgame")
					.executes(context -> {
						MinecraftServer server = context.getSource().getServer();
						ServerPlayer player = context.getSource().getPlayer();

						if (player == null) {
							return 0;
						}

						p1Wins = 0;
						p2Wins = 0;
						draws = 0;
						roundsPlayed = 0;
						usedBlocksP1.clear();
						usedBlocksP2.clear();

						player1 = player.getName().getString();
						player2 = "AI_Opponent";
						playersAssigned = true;
						singlePlayerMode = true;
						roundActive = false;

						context.getSource().sendSuccess(() ->
								Component.literal("§aGame started! You are Player 1"), false);

						startNewRound(server);
						return 1;
					}));

			dispatcher.register(Commands.literal("assignplayers")
					.executes(context -> {
						MinecraftServer server = context.getSource().getServer();
						List<ServerPlayer> players = server.getPlayerList().getPlayers();

						if (players.size() >= 2) {
							p1Wins = 0;
							p2Wins = 0;
							draws = 0;
							roundsPlayed = 0;
							usedBlocksP1.clear();
							usedBlocksP2.clear();

							player1 = players.get(0).getName().getString();
							player2 = players.get(1).getName().getString();
							playersAssigned = true;
							singlePlayerMode = false;

							context.getSource().sendSuccess(() ->
									Component.literal("§aPlayers: " + player1 + " & " + player2), false);

							startNewRound(server);
						} else {
							context.getSource().sendSuccess(() ->
									Component.literal("§cNeed 2 players!"), false);
						}
						return 1;
					}));

			dispatcher.register(Commands.literal("checkblock")
					.executes(context -> {
						ServerPlayer player = context.getSource().getPlayer();
						if (player != null) {
							BlockPos pos = player.blockPosition().below();
							Block block = context.getSource().getLevel().getBlockState(pos).getBlock();
							context.getSource().sendSuccess(() ->
									Component.literal("§eStanding on: " + block.getName().getString()), false);
						}
						return 1;
					}));

			dispatcher.register(Commands.literal("stats")
					.executes(context -> {
						if (playersAssigned) {
							context.getSource().sendSuccess(() ->
									Component.literal("§6" + player1 + ": " + p1Wins + " | " + player2 + ": " + p2Wins + " | Draws: " + draws), false);
							context.getSource().sendSuccess(() ->
									Component.literal("§7Blocks: " + usedBlocksP1.size() + "/" + allAvailableBlocks.size()), false);
						}
						return 1;
					}));

			dispatcher.register(Commands.literal("resetgame")
					.executes(context -> {
						playersAssigned = false;
						player1 = null;
						player2 = null;
						roundActive = false;
						singlePlayerMode = false;
						p1Wins = 0;
						p2Wins = 0;
						draws = 0;
						roundsPlayed = 0;
						usedBlocksP1.clear();
						usedBlocksP2.clear();

						context.getSource().sendSuccess(() ->
								Component.literal("§eGame reset! Use /startgame"), true);
						return 1;
					}));

			dispatcher.register(Commands.literal("excludedblocks")
					.executes(context -> {
						context.getSource().sendSuccess(() ->
								Component.literal("§cExcluded " + excludedBlocks.size() + " blocks"), false);
						return 1;
					}));

			dispatcher.register(Commands.literal("blockcount")
					.executes(context -> {
						context.getSource().sendSuccess(() ->
								Component.literal("§aCommon Overworld blocks: " + allAvailableBlocks.size()), false);
						return 1;
					}));
		});
	}

	private void startNewRound(MinecraftServer server) {
		if (!playersAssigned) {
			return;
		}

		targetBlockP1 = getRandomUniqueBlock(usedBlocksP1);
		targetBlockP2 = getRandomUniqueBlock(usedBlocksP2);

		roundStartTime = System.currentTimeMillis();
		roundActive = true;
		lastCountdownTick = 0;
		oneMinuteWarningSent = false;
		roundsPlayed++;

		// Reset ALL success flags
		p1SuccessThisRound = false;
		p2SuccessThisRound = false;
		p1SuccessMessageSent = false;
		p2SuccessMessageSent = false;

		broadcastToPlayer(server, player1, "§6=== New Round " + roundsPlayed + " ===");
		broadcastToPlayer(server, player1, "§eStand on: §b§l" + targetBlockP1.getName().getString());

		if (!singlePlayerMode) {
			broadcastToPlayer(server, player2, "§6=== New Round " + roundsPlayed + " ===");
			broadcastToPlayer(server, player2, "§eStand on: §b§l" + targetBlockP2.getName().getString());
		}
	}

	private void onServerTick(MinecraftServer server) {
		if (!playersAssigned || !roundActive) {
			return;
		}

		long elapsed = (System.currentTimeMillis() - roundStartTime) / 1000;
		long remaining = roundTimeSeconds - elapsed;

		checkPlayerPositions(server);

		if (remaining == 60 && !oneMinuteWarningSent) {
			oneMinuteWarningSent = true;
			broadcastToPlayers(server, "§e⚠ 1 minute remaining!");
		}

		if (remaining <= 10 && remaining > 0) {
			if (remaining != lastCountdownTick) {
				broadcastToPlayers(server, "§c⏰ " + remaining + "s");
				lastCountdownTick = remaining;
			}
		}

		if (elapsed >= roundTimeSeconds) {
			checkRound(server);
		}
	}

	private void checkPlayerPositions(MinecraftServer server) {
		ServerLevel world = server.overworld();

		if (!p1SuccessThisRound && player1 != null) {
			boolean p1OnTarget = isPlayerOnTarget(world, player1, targetBlockP1);
			if (p1OnTarget && !p1SuccessMessageSent) {
				p1SuccessThisRound = true;
				p1SuccessMessageSent = true;
				broadcastToPlayer(server, player1, "§a✅ Success! " + targetBlockP1.getName().getString());
			}
		}

		if (!singlePlayerMode && !p2SuccessThisRound && player2 != null) {
			boolean p2OnTarget = isPlayerOnTarget(world, player2, targetBlockP2);
			if (p2OnTarget && !p2SuccessMessageSent) {
				p2SuccessThisRound = true;
				p2SuccessMessageSent = true;
				broadcastToPlayer(server, player2, "§a✅ Success! " + targetBlockP2.getName().getString());
			}
		}

		if (singlePlayerMode && p1SuccessThisRound && roundActive) {
			p1Wins++;
			broadcastToPlayer(server, player1, "§6🎉 Round " + roundsPlayed + " complete!");
			startNewRound(server);
		}

		if (!singlePlayerMode && p1SuccessThisRound && p2SuccessThisRound && roundActive) {
			draws++;
			broadcastToPlayers(server, "§6🎉 Round " + roundsPlayed + " complete! (Both succeeded)");
			startNewRound(server);
		}
	}

	private void checkRound(MinecraftServer server) {
		if (singlePlayerMode) {
			if (p1SuccessThisRound) {
				p1Wins++;
				broadcastToPlayer(server, player1, "§6🎉 Round " + roundsPlayed + " complete!");
				startNewRound(server);
			} else {
				broadcastToPlayer(server, player1, "§c❌ Time's up! Game over.");
				broadcastToPlayer(server, player1, "§7Final: " + p1Wins + " wins | " + usedBlocksP1.size() + " blocks");
				roundActive = false;
				playersAssigned = false;
			}
			return;
		}

		// Multiplayer - use tracked successes from during the round
		if (p1SuccessThisRound && p2SuccessThisRound) {
			draws++;
			broadcastToPlayers(server, "§6🎉 Round " + roundsPlayed + " complete! (Draw - both succeeded)");
			startNewRound(server);
		} else if (!p1SuccessThisRound && !p2SuccessThisRound) {
			draws++;
			broadcastToPlayers(server, "§c❌ Round " + roundsPlayed + " - Draw! (Both failed)");
			roundActive = false;
			playersAssigned = false;
		} else if (!p1SuccessThisRound) {
			p2Wins++;
			broadcastToPlayers(server, "§6🎉 " + player2 + " wins round " + roundsPlayed + "!");
			roundActive = false;
			playersAssigned = false;
		} else {
			p1Wins++;
			broadcastToPlayers(server, "§6🎉 " + player1 + " wins round " + roundsPlayed + "!");
			roundActive = false;
			playersAssigned = false;
		}
	}

	private boolean isPlayerOnTarget(ServerLevel world, String username, Block target) {
		if (username == null) return false;

		for (ServerPlayer player : world.players()) {
			if (player.getName().getString().equals(username)) {
				BlockPos pos = player.blockPosition().below();
				return world.getBlockState(pos).getBlock() == target;
			}
		}
		return false;
	}

	private void broadcastToPlayers(MinecraftServer server, String message) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			player.sendSystemMessage(Component.literal("§6[BG]§r " + message));
		}
		System.out.println("[BlockGameMod] " + message);
	}

	private void broadcastToPlayer(MinecraftServer server, String username, String message) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.getName().getString().equals(username)) {
				player.sendSystemMessage(Component.literal("§6[BG]§r " + message));
				break;
			}
		}
		System.out.println("[BlockGameMod] [" + username + "] " + message);
	}
}