package io.github.steaf23.bingoreloaded.gui.inventory.item;

import io.github.steaf23.bingoreloaded.BingoReloaded;
import io.github.steaf23.bingoreloaded.data.BingoMessage;
import io.github.steaf23.bingoreloaded.data.config.BingoOptions;
import io.github.steaf23.bingoreloaded.gameloop.BingoSession;
import io.github.steaf23.bingoreloaded.gameloop.GameManager;
import io.github.steaf23.bingoreloaded.gui.inventory.TeamCardSelectMenu;
import io.github.steaf23.bingoreloaded.lib.api.item.VanillaItems;
import io.github.steaf23.bingoreloaded.lib.inventory.MenuBoard;
import io.github.steaf23.bingoreloaded.lib.inventory.action.MenuAction;
import io.github.steaf23.bingoreloaded.lib.item.ItemTemplate;

import java.util.Optional;

public class OpenCardSelectAction extends MenuAction {

	private final GameManager gameManager;

	public OpenCardSelectAction(GameManager manager) {
		this.gameManager = manager;
	}

	public static OpenCardSelectAction createItem(GameManager gameManager, int slot) {
		OpenCardSelectAction action = new OpenCardSelectAction(gameManager);
		action.setItem(new ItemTemplate(VanillaItems.BUNDLE.type(), BingoReloaded.applyTitleFormat(BingoMessage.SHOW_TEAM_CARD_TITLE.asPhrase())).setSlot(slot));
		return action;
	}

	@Override
	public void use(ActionArguments arguments) {
		// The reason to not use getSessionOfPlayer is that not all players that execute this command have to be active bingo players.
		Optional<BingoSession> session = gameManager.getSessionFromWorld(arguments.player().world());
		if (session.isEmpty()) {
			return;
		}

		if (!gameManager.getGameConfig().getOptionValue(BingoOptions.ALLOW_VIEWING_ALL_CARDS)) {
			return;
		}

		arguments.menu().setOpenOnce(true);

		MenuBoard board = arguments.menu().getMenuBoard();
		new TeamCardSelectMenu(board, session.get()).open(arguments.player());
	}
}
