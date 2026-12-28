package io.github.steaf23.bingoreloaded.api;

import io.github.steaf23.bingoreloaded.gameloop.BingoSession;
import io.github.steaf23.bingoreloaded.gameloop.GameManager;
import io.github.steaf23.bingoreloaded.lib.api.ActionUser;
import io.github.steaf23.bingoreloaded.lib.api.platform.GameContext;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.inventory.MenuBoard;

import java.util.Optional;

public record BingoCommandSource(GameContext context, ActionUser user) {

	public GameManager gameManager() {
		return context.gameManager();
	}

	public MenuBoard menuBoard() {
		return context.gameManager().getRuntime().getMenuBoard();
	}

	public Optional<BingoSession> getSession() {
		if (user instanceof PlayerHandle player) {
			return context.gameManager().getSessionFromWorld(player.world());
		}

		return Optional.empty();
	}

	public Optional<BingoSession> getSessionByName(String name) {
		return context.gameManager().getSession(name);
	}

}
