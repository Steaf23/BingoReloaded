package io.github.steaf23.bingoreloaded.gameloop;

import io.github.steaf23.bingoreloaded.BingoReloaded;
import io.github.steaf23.bingoreloaded.api.BingoEventListener;
import io.github.steaf23.bingoreloaded.data.BingoLobby;
import io.github.steaf23.bingoreloaded.data.BingoLobbyData;
import io.github.steaf23.bingoreloaded.data.PlayerSerializationData;
import io.github.steaf23.bingoreloaded.data.config.BingoConfigurationData;
import io.github.steaf23.bingoreloaded.data.config.BingoOptions;
import io.github.steaf23.bingoreloaded.data.config.GameSetup;
import io.github.steaf23.bingoreloaded.data.helper.SerializablePlayer;
import io.github.steaf23.bingoreloaded.data.record.LeaderboardData;
import io.github.steaf23.bingoreloaded.data.teleportgrid.TeleportGridData;
import io.github.steaf23.bingoreloaded.data.world.WorldData;
import io.github.steaf23.bingoreloaded.data.world.WorldSet;
import io.github.steaf23.bingoreloaded.gameloop.spawn.PlayerSpawnCoordinator;
import io.github.steaf23.bingoreloaded.gameloop.spawn.strategy.DispersedSpawnStrategy;
import io.github.steaf23.bingoreloaded.gameloop.spawn.strategy.GridSpawnStrategy;
import io.github.steaf23.bingoreloaded.gameloop.spawn.strategy.NoTeleportStrategy;
import io.github.steaf23.bingoreloaded.gameloop.spawn.strategy.SharedSpawnStrategy;
import io.github.steaf23.bingoreloaded.gameloop.spawn.strategy.SpawnStrategy;
import io.github.steaf23.bingoreloaded.gameloop.spawn.strategy.StaticSpawnStrategy;
import io.github.steaf23.bingoreloaded.gameloop.spawn.strategy.TeamSpawnStrategy;
import io.github.steaf23.bingoreloaded.lib.api.BingoReloadedRuntime;
import io.github.steaf23.bingoreloaded.lib.api.DimensionType;
import io.github.steaf23.bingoreloaded.lib.api.GlobalPosition;
import io.github.steaf23.bingoreloaded.lib.api.PlayerGamemode;
import io.github.steaf23.bingoreloaded.lib.api.WorldHandle;
import io.github.steaf23.bingoreloaded.lib.api.platform.PlatformServer;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.event.EventResult;
import io.github.steaf23.bingoreloaded.lib.util.ConsoleMessenger;
import io.github.steaf23.bingoreloaded.lib.util.DebugLogger;
import io.github.steaf23.bingoreloaded.lib.world.BlockBuilder;
import io.github.steaf23.bingoreloaded.player.BingoParticipant;
import io.github.steaf23.bingoreloaded.player.BingoPlayer;
import io.github.steaf23.bingoreloaded.protocol.message.MessageParser;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.intellij.lang.annotations.Subst;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class GameManager {

	protected final Map<String, BingoSession> sessions;

	private final PlatformServer server;
	private final BingoReloadedRuntime runtime;
	private final BingoConfigurationData config;

	private final PlayerSerializationData playerData;
	private final BingoEventListener eventListener;
	private final WorldData worldData;
	private final BingoLobbyData lobbyData;
	private final LeaderboardData leaderboard;
	private WorldHandle lobbyWorld;

	private Set<UUID> teleportingPlayers;

	private boolean sendErrorOnJoin = false;
	private boolean setupOnJoin = false;

	public GameManager(@NotNull PlatformServer server, @NotNull BingoReloadedRuntime runtime, BingoConfigurationData config) {
		this.server = server;
		this.runtime = runtime;
		this.config = config;
		this.setupOnJoin = !config.getOptionValue(BingoOptions.SETUP).setupWizardCompleted();

		this.lobbyData = new BingoLobbyData();
		this.leaderboard = new LeaderboardData();

		@Subst("gamemanager:none") String settingsName = config.getOptionValue(BingoOptions.CUSTOM_WORLD_GENERATION);
		Key generationSettings = settingsName.equals("null") ? null : Key.key(settingsName);
		this.worldData = new WorldData(server, runtime, new WorldData.Options(
				generationSettings,
				!config.getOptionValue(BingoOptions.DISABLE_NETHER),
				!config.getOptionValue(BingoOptions.DISABLE_THE_END))
		);

		this.sessions = new HashMap<>();
		this.playerData = new PlayerSerializationData();

		this.teleportingPlayers = new HashSet<>();

		this.eventListener = new BingoEventListener(this,
				config.getOptionValue(BingoOptions.DISABLE_ADVANCEMENTS),
				config.getOptionValue(BingoOptions.DISABLE_STATISTICS));

		if (config.getOptionValue(BingoOptions.CLEAR_DEFAULT_WORLDS)) {
			this.worldData.clearWorlds();
		}

		if (!setupOnJoin) {
			setup();
		}
	}

	public void setup() {
		cleanup();
		GameSetup setup = config.getOptionValue(BingoOptions.SETUP);

		if (setup.lobbyMode() != GameSetup.LobbyMode.VIRTUAL) {
			if (setup.hasExistingLobbyWorld()) {
				lobbyWorld = setup.lobbyWorldKey().map(server::getWorld).orElse(null);
				ConsoleMessenger.log("Using " + setup.lobbyWorldKey().orElse(null) + " as lobby world");
			} else {
				lobbyWorld = worldData.createWorld(GameSetup.getDefaultLobbyWorldKey(), DimensionType.OVERWORLD);
				ConsoleMessenger.log("Created lobby world");
			}
		} else {
			lobbyWorld = null;
		}

		if (setup.lobbyMode() == GameSetup.LobbyMode.GAME_WORLD) {
			createSessionInExistingWorld(setup.lobbyWorldKey().orElseThrow());
			return;
		}

		List<String> worldNames = config.getOptionValue(BingoOptions.DEFAULT_WORLDS);
		for (int i = 0; i < setup.maxConcurrentGames(); i++) {
			if (worldNames.size() <= i) {
				break;
			}
			createSession(worldNames.get(i));
		}

		ConsoleMessenger.log("Created world(s) " + worldNames);
	}

	public boolean createSession(String sessionName) {
		return createSession(sessionName, worldData.createWorldSetWithName(sessionName));
	}

	private boolean createSession(String sessionName, WorldSet worlds) {
		if (sessions.containsKey(sessionName)) {
			ConsoleMessenger.error("An instance of Bingo already exists in world '" + sessionName + "'!");
			return false;
		}

		if (sessions.size() >= config.getOptionValue(BingoOptions.SETUP).maxConcurrentGames()) {
			ConsoleMessenger.error("Cannot create Bingo game in world '" + sessionName + ", reached max concurrent game count");
			return false;
		}

		BingoSession session = new BingoSession(this, worlds, config);
		sessions.put(sessionName, session);
		return true;
	}

	public boolean createSessionInExistingWorld(Key overworldKey) {
		WorldSet worlds = worldSetFromExistingWorlds(overworldKey);
		if (worlds == null) {
			sendErrorOnJoin = true;
			return false;
		}
		return createSession(overworldKey.value(), worldSetFromExistingWorlds(overworldKey));
	}

	public @Nullable WorldSet worldSetFromExistingWorlds(Key overworldKey) {
		WorldHandle overworld = getServer().getWorld(overworldKey);
		WorldHandle nether;
		WorldHandle theEnd;
		// Special case for default overworld...
		if (overworldKey.equals(Key.key("minecraft:overworld"))) {
			nether = getServer().getWorld(Key.key("minecraft:the_nether"));
			theEnd = getServer().getWorld(Key.key("minecraft:the_end"));
		} else {
			nether = getServer().getWorld(WorldSet.netherKey(overworldKey));
			theEnd = getServer().getWorld(WorldSet.theEndKey(overworldKey));
		}

		if (overworld == null) {
			ConsoleMessenger.error("Could not create world group from existing world; " + overworldKey + " does not exist. Make sure the world exists and reload the plugin.");
			return null;
		}

		boolean createNether = !getGameConfig().getOptionValue(BingoOptions.DISABLE_NETHER);
		boolean createTheEnd = !getGameConfig().getOptionValue(BingoOptions.DISABLE_THE_END);

		if (createNether) {
			if (nether == null) {
				ConsoleMessenger.error("Could not create world group from existing world; " + overworldKey + "_nether does not exist. Make sure the world exists and reload the plugin.");
				return null;
			}
		}

		if (createTheEnd) {
			if (theEnd == null) {
				ConsoleMessenger.error("Could not create world group from existing world; " + overworldKey + "_the_end does not exist. Make sure the world exists and reload the plugin.");
				return null;
			}
		}

		return new WorldSet(getServer(), overworldKey, createNether, createTheEnd);
	}

	public boolean destroySession(String sessionName) {
		if (!sessions.containsKey(sessionName)) {
			return false;
		}

		endGame(sessionName);
		Optional<WorldSet> set = worldData.getWorldSet(sessionName);
		if (set.isEmpty()) {
			ConsoleMessenger.bug("Could not destroy worlds from session properly", this);
			return false;
		}
		worldData.destroyWorldGroup(set.get());
		sessions.get(sessionName).destroy();
		sessions.remove(sessionName);
		return true;
	}

	public boolean startGame(String sessionName) {
		if (!sessions.containsKey(sessionName)) {
			ConsoleMessenger.log("Cannot start a game that doesn't exist, create it first using '/autobingo <world> create'!");
			return false;
		}

		if (isSessionRunning(sessionName)) {
			ConsoleMessenger.log("Could not start bingo because the game is already running on world '" + sessionName + "'!");
			return false;
		}

		sessions.get(sessionName).startGame();
		return true;
	}

	public boolean endGame(String sessionName) {
		if (!isSessionRunning(sessionName)) {
			ConsoleMessenger.log("Could not end bingo because no game was started on world '" + sessionName + "'!");
			return false;
		}

		BingoSession session = sessions.get(sessionName);
		session.endGame();
		return true;
	}

	public Optional<BingoSession> getSession(String sessionName) {
		if (sessions.containsKey(sessionName)) {
			return Optional.of(sessions.get(sessionName));
		}
		return Optional.empty();
	}

	public Optional<BingoSession> getSessionFromWorld(@NotNull WorldHandle world) {
		return getSessionFromWorld(world.key());
	}

	public Optional<BingoSession> getSessionFromWorld(@NotNull Key worldKey) {
		for (String session : sessions.keySet()) {
			BingoSession s = sessions.get(session);
			if (s.usesWorld(worldKey)) {
				return Optional.of(s);
			}
		}
		return Optional.empty();
	}

	public String getNameOfSession(@Nullable BingoSession session) {
		if (session == null) {
			return "";
		}

		return getSessionNames().stream().filter(name -> getSession(name).isPresent()).findFirst().orElse("");
	}

	public void cleanup() {
		for (String session : new HashSet<>(sessions.keySet())) {
			sessions.get(session).destroy();
			sessions.remove(session);
		}
	}

	public BingoConfigurationData getGameConfig() {
		return config;
	}

	public boolean isSessionRunning(String sessionName) {
		return sessions.containsKey(sessionName) && sessions.get(sessionName).isRunning();
	}

	public boolean canPlayerOpenMenus(PlayerHandle player) {
		return getSessionFromWorld(player.world()).isPresent();
	}

	public boolean teleportPlayerToSession(PlayerHandle player, String sessionName) {
		Optional<WorldSet> bingoWorld = worldData.getWorldSet(sessionName);
		if (bingoWorld.isEmpty()) {
			return false;
		}

		bingoWorld.get().teleportPlayer(player);
		return true;
	}

	public Optional<BingoSession> getSessionOfPlayer(PlayerHandle player) {
		for (String sessionName : sessions.keySet()) {
			BingoSession session = sessions.get(sessionName);
			BingoParticipant participant = session.teamManager.getPlayerAsParticipant(player);
			if (participant != null) {
				return Optional.of(session);
			}
		}

		return Optional.empty();
	}

	public Collection<String> getSessionNames() {
		return new ArrayList<>(sessions.keySet());
	}

	public PlayerSpawnCoordinator createSpawnCoordinator(@Nullable GlobalPosition overridePosition) {
		int maxTeleport = config.getOptionValue(BingoOptions.TELEPORT_MAX_DISTANCE);
		if (overridePosition != null) {
			return new PlayerSpawnCoordinator(getServer(), new StaticSpawnStrategy(overridePosition), maxTeleport);
		}

		SpawnStrategy strat = switch (config.getOptionValue(BingoOptions.PLAYER_TELEPORT_STRATEGY)) {
			case ALONE -> new DispersedSpawnStrategy();
			case TEAM -> new TeamSpawnStrategy();
			case ALL -> new SharedSpawnStrategy();
			case GRID -> new GridSpawnStrategy(new TeleportGridData(config.getOptionValue(BingoOptions.TELEPORTATION_GRID), new Random()));
			case NONE -> new NoTeleportStrategy();
		};

		return new PlayerSpawnCoordinator(getServer(), strat, maxTeleport);
	}

	public EventResult<?> handlePlayerTeleport(final PlayerHandle player, final GlobalPosition fromPos, final GlobalPosition toPos) {
		WorldHandle sourceWorld = fromPos.world(server);
		WorldHandle targetWorld = toPos.world(server);

		// If the world didn't change, the event is not interesting for us
		if (sourceWorld == targetWorld) {
			return EventResult.IGNORE;
		}

		DebugLogger.addLog("Teleporting player already, returning early? " + teleportingPlayers.contains(player.uniqueId()));
		if (teleportingPlayers.contains(player.uniqueId())) {
			teleportingPlayers.remove(player.uniqueId());
			return EventResult.IGNORE;
		}

		if (sourceWorld == null) {
			ConsoleMessenger.bug("Source world is invalid", this);
			return EventResult.IGNORE;
		}
		if (targetWorld == null) {
			ConsoleMessenger.bug("Target world is invalid", this);
			return EventResult.IGNORE;
		}

		DebugLogger.addLog("Source world: " + sourceWorld.key());
		DebugLogger.addLog("Target world: " + targetWorld.key());

		Optional<BingoSession> sourceSession = getSessionFromWorld(sourceWorld);
		Optional<BingoSession> optionalTarget = getSessionFromWorld(targetWorld);

		DebugLogger.addLog("Source session: " + (sourceSession.isPresent() ? getNameOfSession(sourceSession.get()) : "<NULL>"));
		DebugLogger.addLog("Target session: " +  (optionalTarget.isPresent() ? getNameOfSession(optionalTarget.get()) : "<NULL>"));

		// We could have gone through a portal, so still both worlds could be in the same session, so we can return.
		if (sourceSession.equals(optionalTarget)) {
			DebugLogger.addLog("Teleported using a portal, target session is the source session.");
			return EventResult.IGNORE;
		}

		boolean savePlayerInformation = config.getOptionValue(BingoOptions.SAVE_PLAYER_INFORMATION);
		boolean goingToLobbyWorld = config.getOptionValue(BingoOptions.SETUP).lobbyWorldKey().map(key -> key.equals(targetWorld.key())).orElse(false);

		boolean cancel = false;
		if (sourceSession.isPresent()) {
			if (optionalTarget.isEmpty()) {
				DebugLogger.addLog("Player leaving the bingo world");
				player.clearInventory(); // If we are leaving a bingo world, we can always clear the player's inventory

				if (savePlayerInformation && !goingToLobbyWorld) {
					teleportingPlayers.add(player.uniqueId());
					DebugLogger.addLog("Scheduling player load...");
					// load player will teleport them, so we have to schedule it to make sure to do the right thing
					server.taskScheduler().runTask(t -> {
						if (playerData.loadPlayer(player) == null) {
                        // Player data was not saved for some reason?
                        ConsoleMessenger.bug(Component.text("No saved player data could be found for ").append(player.displayName()), this);
                        // Using the boolean we can check if we were already teleporting the player.
						}
						DebugLogger.addLog("Player loaded?");
					});

					cancel = true;
				}
			}
			sourceSession.get().removePlayer(player);
		}

		if (optionalTarget.isPresent()) {
			BingoSession targetSession = optionalTarget.get();
			boolean wasInLobbyWorld = config.getOptionValue(BingoOptions.SETUP).lobbyWorldKey().map(key -> key.equals(player.world().key())).orElse(false);
			if (savePlayerInformation && sourceSession.isEmpty() && !wasInLobbyWorld) {
				DebugLogger.addLog("Saving player data as they are entering a session world");
                // Only save player data if it does not pertain to a bingo world
                SerializablePlayer serializablePlayer = SerializablePlayer.fromPlayer(BingoReloaded.getMetaInfo().version(), player);
                playerData.savePlayer(serializablePlayer, false);
			}

			// If the player was already playing in another session, remove them from that game first
			getSessionOfPlayer(player).ifPresent(previousSession -> {
				if (previousSession == targetSession) {
					return;
				}
				BingoParticipant participant = previousSession.teamManager.getPlayerAsParticipant(player);
				if (participant != null) {
					previousSession.removeParticipant(participant);
				} else {
					// Maybe we can cheat it by creating a new team and then seeing if the player can be removed from automatic players...
					BingoPlayer playerProxy = new BingoPlayer(player, previousSession);
					previousSession.removeParticipant(playerProxy);
				}
				DebugLogger.addLog("Player teleported from one session to a different one(must be source session?) !");
			});

			// set spawn point of player in session world
			player.setRespawnPoint(targetSession.getOverworld().spawnPoint(), true);
			targetSession.addPlayer(player);
		}

		if (goingToLobbyWorld) {
			teleportToLobby(player, optionalTarget.orElse(null));
			DebugLogger.addLog("Player teleported to the lobby world!");
		}

		server.taskScheduler().runTask(_ -> player.updateCommands());

		return new EventResult<>(cancel, null);
	}

	public void handlePlayerJoinsServer(final PlayerHandle player) {
		if (BingoReloaded.isAdmin(player) && setupOnJoin) {
			player.setGamemode(PlayerGamemode.SPECTATOR);
			getRuntime().openSetupWizard(player);
			setupOnJoin = false;
		} else if (BingoReloaded.isAdmin(player) && sendErrorOnJoin) {
			player.sendMessage(MessageParser.MINI_BUILDER.deserialize("v(<yellow>" + BingoReloaded.getMetaInfo().version() + "</yellow>): <red>Cannot start Bingo Reloaded, something is up with your world setup.</red> 2 common causes: \n" +
					"<gray>1.</gray> Check if the world name is correctly specified. If your world is named differently from <aqua>" + getGameConfig().getOptionValue(BingoOptions.SETUP).lobbyWorldKey().map(Object::toString).orElse("???") + "</aqua> please edit the config by setting <aqua>defaultWorldName</aqua> to the actual world name." +
					"\n<gray>2.</gray> Make sure If you have disabled the nether or the end, please reflect this change in the config by setting <aqua>disableNether/disableTheEnd</aqua> to true."));
		}

		getSessionFromWorld(player.world())
				.ifPresent(session -> session.addPlayer(player));
	}

	public void handlePlayerQuitsServer(final PlayerHandle player) {
		getSessionFromWorld(player.world())
				.ifPresent(session -> session.removePlayer(player));

		runtime.getClientManager().playerLeavesServer(player);
	}

	public PlayerSerializationData getPlayerData() {
		return playerData;
	}

	public PlatformServer getServer() {
		return server;
	}

	public BingoReloadedRuntime getRuntime() {
		return runtime;
	}

	public BingoEventListener eventListener() {
		return eventListener;
	}

	public BingoLobbyData getLobbyData() {
		return lobbyData;
	}

	public LeaderboardData getLeaderboard() {
		return leaderboard;
	}

	private void teleportToLobby(PlayerHandle player, @Nullable BingoSession sessionInWorld) {
		// Teleport players always to the lobby if they haven't played before if the game is not running.
		if (sessionInWorld == null || !sessionInWorld.isRunning()) {
			BingoLobby lobby = lobbyData.getCreatedLobby();
			if (lobby != null && lobby.spawnPosition() != null) {
				player.setRespawnPoint(lobby.spawnPosition(), true);
				int spread = config.getOptionValue(BingoOptions.TELEPORT_TO_LOBBY_SPREAD);
				player.teleportAsync(BlockBuilder.getRandomPosWithinRange(lobby.spawnPosition(), spread, spread));
			}
		}
	}
}
