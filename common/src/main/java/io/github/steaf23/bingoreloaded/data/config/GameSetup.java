package io.github.steaf23.bingoreloaded.data.config;

import io.github.steaf23.bingoreloaded.BingoReloaded;
import io.github.steaf23.bingoreloaded.lib.data.core.DataStorageSerializer;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public record GameSetup(int maxConcurrentGames, LobbyMode lobbyMode, Optional<Key> lobbyWorldKey, boolean setupWizardCompleted)  {

	public enum LobbyMode {
		GAME_WORLD("GAME_WORLD"),
		SEPARATE_WORLD("SEPARATE_WORLD"),
		VIRTUAL("VIRTUAL"),
		;

		public final String configName;

		LobbyMode(String configName) {
			this.configName = configName;
		}
	}

	public static final DataStorageSerializer<GameSetup> SERIALIZER = DataStorageSerializer.of(
			(storage, value) -> {
				storage.setInt("maxConcurrentGames", value.maxConcurrentGames());
				storage.setString("lobbyMode", value.lobbyMode().configName);
				value.lobbyWorldKey().ifPresent(key -> storage.setResourceKey("lobbyWorldKey", key));
				storage.setBoolean("setupCompleted", value.setupWizardCompleted());
			}, storage -> {
				GameSetup.LobbyMode mode = GameSetup.LobbyMode.valueOf(storage.getString("lobbyMode", "GAME_WORLD").toUpperCase());
				Key lobbyWorld = mode == LobbyMode.VIRTUAL ? null : storage.getResourceKey("lobbyWorldKey");
				int maxGames = storage.getInt("maxConcurrentGames", 1);
				boolean setupComplete = storage.getBoolean("setupCompleted");
				return new GameSetup(maxGames, mode, Optional.ofNullable(lobbyWorld), setupComplete);
			});

	public GameSetup {
		if (maxConcurrentGames < 1) {
			throw new IllegalArgumentException("maxConcurrentGames must be positive");
		}
		switch (lobbyMode) {
			case VIRTUAL -> {
				if (lobbyWorldKey.isPresent()) {
					throw new IllegalArgumentException("Virtual lobby does not support a lobby world key");
				}
			}
			case GAME_WORLD -> {
				if (maxConcurrentGames > 1) {
					throw new IllegalArgumentException("Game world lobby cannot have more than 1 concurrent game");
				}
			}
			case SEPARATE_WORLD -> {
			}
		}
	}

	public boolean hasExistingLobbyWorld() {
		return lobbyWorldKey.isPresent();
	}

	public static Key getDefaultWorldKey() {
		return BingoReloaded.resourceKey("bingo");
	}

	public static Key getDefaultLobbyWorldKey() {
		return BingoReloaded.resourceKey("lobby");
	}

	public boolean canPlayMultipleGamesAtOnce() {
		return maxConcurrentGames() > 1;
	}

	public boolean hasPhysicalLobby() {
		return lobbyMode != LobbyMode.VIRTUAL;
	}

	public static Wizard builder() {
		return new Wizard();
	}

	public static class Wizard {
		private boolean careAboutData = true;
		private boolean useExistingWorld = true;
		private int maxConcurrentGames = 1;
		private boolean virtualLobby = false;
		private @Nullable Key lobbyKey = null;

		private Wizard() {}

		public GameSetup build() {
			LobbyMode mode;
			if (virtualLobby) {
				mode = LobbyMode.VIRTUAL;
			} else {
				// When only playing bingo on the server, it will always get a lobby world.
				if (maxConcurrentGames == 1) {
					mode = LobbyMode.GAME_WORLD;
				} else {
					mode = LobbyMode.SEPARATE_WORLD;
				}
			}

			return new GameSetup(maxConcurrentGames, mode, Optional.ofNullable(lobbyKey), true);
		}

		public Wizard virtualLobby(boolean virtualLobby) {
			this.virtualLobby = virtualLobby;
			return this;
		}

		public boolean getVirtualLobby() {
			return virtualLobby;
		}

		public Wizard useExistingWorld(boolean useExistingWorld) {
			this.useExistingWorld = useExistingWorld;
			return this;
		}

		public Wizard maxConcurrentGames(int maxConcurrentGames) {
			this.maxConcurrentGames = maxConcurrentGames;
			return this;
		}

		public Wizard lobbyKey(Key lobbyKey) {
			this.lobbyKey = lobbyKey;
			return this;
		}

		public Wizard lobbyKey(String lobbyKey) {
			this.lobbyKey = Key.key(lobbyKey);
			return this;
		}
	}
}