package xyz.lazuline;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Block;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.lazuline.utils.*;

public class UltimateOriginsUtilityMod implements ModInitializer {
	public static final String MOD_ID = "uo-utils";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing " + MOD_ID);

		try {
			// Load configurations first
			UOConfig.load(); // Initialize migration config
			//Might separate into loadEstrogenConfig and loadDefaultConfig for testing.
			BlockUtils.loadConfig();
			InventoryUtils.loadConfig();

			// Register command and event handlers
			registerCommands();
			registerEventHandlers();
			//new BlockIDFinder();

			startBlockIDFinder();

			LOGGER.info(MOD_ID + " initialization completed successfully");
		} catch (Exception e) {
			LOGGER.error("Failed to initialize " + MOD_ID + ": " + e.getMessage(), e);
		}
	}

	private void processWorldMigrations(MinecraftServer server) {
		if (!UOConfig.isMigrationEnabled()) {
			LOGGER.info("Migration is disabled in config, skipping world migrations");
			return;
		}

		LOGGER.info("Processing world migrations (Migration enabled in config)");
		try {
			for (ServerWorld world : server.getWorlds()) {
				LOGGER.info("Processing world: {}", world.getRegistryKey());
				BlockUtils.replaceAllBlocksInWorld(world);
			}
		} catch (Exception e) {
			LOGGER.error("Error processing world migrations", e);
		}
	}

	private void processWorldEstrogenFix(MinecraftServer server) {
		if (!UOConfig.isEstrogenFixEnabled()) {
			LOGGER.info("Estrogen fix is disabled in config, skipping world estrogen fix");
			return;
		}

		LOGGER.info("Processing world estrogen fix (Estrogen fix enabled in config)");
		try {
			for (ServerWorld world : server.getWorlds()) {
				LOGGER.info("Processing world: {}", world.getRegistryKey());
				BlockUtils.replaceAllEstrogenFixBlocksInWorld(world);
			}
		} catch (Exception e) {
			LOGGER.error("Error processing world estrogen fix", e);
		}
	}
	public void startBlockIDFinder(){
		if (UOConfig.isBlockIdFinderEnabled()) {
			BlockIDFinder.register();
		}
	}
	private void processMigrationForPlayer(ServerPlayerEntity player) {
		if (!UOConfig.isMigrationEnabled()) {
			return;
		}


		player.sendMessage(Text.literal(
				"§6[UO-Utils] §eMigration Feature Active:\n" +
						"§7This feature helps fix known issues present when updating from 1.19.2 to 1.20.1.\n" +
						"§7It runs once per join and is recommended for:\n" +
						"§7• Large worlds/servers\n" +
						"§7• Multiple world saves\n\n" +
						"§7To disable this feature and message, run: §f/uo-utils migration false"
		));

		try {
			LOGGER.info("Processing migrations for player: {}", player.getName().getString());
			// Make sure we process blocks first as they might affect storage/inventory
			InventoryUtils.loadConfig();
			BlockUtils.loadConfig();
			BlockUtils.replaceAllBlocksAroundPlayer(player);
			StorageUtils.replaceAllAroundPlayer(player);
			InventoryUtils.replaceAll(player);
		} catch (Exception e) {
			LOGGER.error("Error processing migrations for player: {}", player.getName().getString(), e);
		}
	}

	private void processEstrogenFixForPlayer(ServerPlayerEntity player) {
		if (!UOConfig.isEstrogenFixEnabled()) {
			return;
		}

		player.sendMessage(Text.literal(
				"§6[UO-Utils] §eEstrogen Fix Feature Active:\n" +
						"§7This feature replaces the old estrogen block with the new createestrogen block due to the mod splitting in two in a previous update.\n" +
						"§7It runs once per join and is recommended for worlds that still have the old blocks. Disable when not needed as this will cause slowdowns every time a player joins.\n\n" +
						"§7To disable this feature and message, run: §f/uo-utils estrogenfix false"
		));

		try {
			LOGGER.info("Processing estrogen fix for player: {}", player.getName().getString());
			BlockUtils.loadConfig();
			BlockUtils.replaceAllEstrogenFixBlocksAroundPlayer(player);
		} catch (Exception e) {
			LOGGER.error("Error processing estrogen fix for player: {}", player.getName().getString(), e);
		}
	}

	private void registerCommands() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(CommandManager.literal("uo-utils")
					.requires(source -> source.hasPermissionLevel(3))
					.then(CommandManager.literal("migration")
							.then(CommandManager.argument("enabled", BoolArgumentType.bool())
									.executes(context -> {
										boolean enabled = BoolArgumentType.getBool(context, "enabled");
										boolean wasEnabled = UOConfig.isMigrationEnabled();
										UOConfig.setMigrationEnabled(enabled);

										ServerCommandSource source = context.getSource();
										source.sendFeedback(
												() -> Text.literal("UO-Utils migration " +
														(enabled ? "enabled" : "disabled")),
												true
										);

										// Only process if enabling migration or if it was disabled and now enabled
										if (enabled) {
											processWorldMigrations(source.getServer());
											if (source.isExecutedByPlayer()) {
												InventoryUtils.loadConfig();
												BlockUtils.loadConfig();
												processMigrationForPlayer(source.getPlayer());
											}
										}

										return Command.SINGLE_SUCCESS;
									})
							)
							// Add a subcommand to force execution without changing the enabled state
							.then(CommandManager.literal("run")
									.executes(context -> {
										ServerCommandSource source = context.getSource();
										source.sendFeedback(
												() -> Text.literal("UO-Utils forcing migration run..."),
												true
										);

										processWorldMigrations(source.getServer());
										if (source.isExecutedByPlayer()) {
											InventoryUtils.loadConfig();
											BlockUtils.loadConfig();
											processMigrationForPlayer(source.getPlayer());
										}

										source.sendFeedback(
												() -> Text.literal("UO-Utils migration run completed"),
												true
										);

										return Command.SINGLE_SUCCESS;
									})
							)
							)
							.then(CommandManager.literal("estrogenfix")
									.then(CommandManager.argument("enabled", BoolArgumentType.bool())
											.executes(context -> {
												boolean enabled = BoolArgumentType.getBool(context, "enabled");
												UOConfig.setEstrogenFixEnabled(enabled);

												ServerCommandSource source = context.getSource();
												source.sendFeedback(
														() -> Text.literal("UO-Utils estrogenfix " +
																(enabled ? "enabled" : "disabled")),
														true
												);

												if (enabled) {
													processWorldEstrogenFix(source.getServer());
													if (source.isExecutedByPlayer()) {
														BlockUtils.loadConfig();
														processEstrogenFixForPlayer(source.getPlayer());
													}
												}

												return Command.SINGLE_SUCCESS;
											})
									)
									// Add a subcommand to force execution without changing the enabled state
									.then(CommandManager.literal("run")
											.executes(context -> {
												ServerCommandSource source = context.getSource();
												source.sendFeedback(
														() -> Text.literal("UO-Utils forcing estrogenfix run..."),
														true
												);

												processWorldEstrogenFix(source.getServer());
												if (source.isExecutedByPlayer()) {
													BlockUtils.loadConfig();
													processEstrogenFixForPlayer(source.getPlayer());
												}

												source.sendFeedback(
														() -> Text.literal("UO-Utils estrogenfix run completed"),
														true
												);

												return Command.SINGLE_SUCCESS;
											})
									)
					)
			);
		});
	}

	private void registerEventHandlers() {
		// Player join event handler
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			if (UOConfig.isMigrationEnabled()) {
				InventoryUtils.loadConfig();
				BlockUtils.loadConfig();
				processMigrationForPlayer(handler.player);
			}
			if (UOConfig.isEstrogenFixEnabled()) {
				BlockUtils.loadConfig();
				processEstrogenFixForPlayer(handler.player);
			}
		});

		// Server start event handler
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			if (UOConfig.isMigrationEnabled()) {
				LOGGER.info("Migration enabled in config, processing on server start");
				processWorldMigrations(server);
			}
			if (UOConfig.isEstrogenFixEnabled()) {
				LOGGER.info("Estrogen fix enabled in config, processing on server start");
				processWorldEstrogenFix(server);
			}
		});

		// World load event handler which ensures blocks are processed when worlds are loaded
		ServerWorldEvents.LOAD.register((server, world) -> {
			if (UOConfig.isMigrationEnabled()) {
				LOGGER.info("Migration enabled in config, processing newly loaded world: {}",
						world.getRegistryKey());
				InventoryUtils.loadConfig();
				BlockUtils.loadConfig();
				BlockUtils.replaceAllBlocksInWorld(world);
			}
			if (UOConfig.isEstrogenFixEnabled()) {
				LOGGER.info("Estrogen fix enabled in config, processing newly loaded world: {}",
						world.getRegistryKey());
				BlockUtils.loadConfig();
				BlockUtils.replaceAllEstrogenFixBlocksInWorld(world);
			}
		});
	}
}
