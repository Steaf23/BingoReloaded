package io.github.steaf23.bingoreloaded.data;

import io.github.steaf23.bingoreloaded.BingoReloaded;
import io.github.steaf23.bingoreloaded.lib.api.GlobalPosition;
import io.github.steaf23.bingoreloaded.lib.api.WorldHandle;
import io.github.steaf23.bingoreloaded.lib.api.platform.PlatformServer;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class BingoLobby {

	private static final Key LOBBY_KEY = BingoReloaded.resourceKey("lobby");

	private final PlatformServer server;
	private final @Nullable WorldHandle lobbyWorld;

	public BingoLobby(@Nullable WorldHandle lobbyWorld, PlatformServer server) {
		this.lobbyWorld = lobbyWorld;
		this.server = server;
	}

	public boolean isEnabled() {
		return lobbyWorld != null && lobbyWorld.getSavedPosition(LOBBY_KEY).isPresent();
	}

	public void create(GlobalPosition location) {
		if (lobbyWorld != null && lobbyWorld.key().equals(location.dimension())) {
			lobbyWorld.savePosition(LOBBY_KEY, location);
		}
	}

	public void remove() {
		if (!isEnabled() || lobbyWorld == null) {
			return;
		}

		lobbyWorld.removeSavedPosition(LOBBY_KEY);
	}

	public Optional<GlobalPosition> getCreatedLobby() {
		if (!isEnabled() || lobbyWorld == null) {
			return Optional.empty();
		}

		return lobbyWorld.getSavedPosition(LOBBY_KEY);
	}
}
