package io.github.steaf23.bingoreloaded.gui.inventory;

import io.github.steaf23.bingoreloaded.BingoReloaded;
import io.github.steaf23.bingoreloaded.data.BingoMessage;
import io.github.steaf23.bingoreloaded.gameloop.GameManager;
import io.github.steaf23.bingoreloaded.lib.api.item.ItemType;
import io.github.steaf23.bingoreloaded.lib.api.item.VanillaItems;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.inventory.MenuBoard;
import io.github.steaf23.bingoreloaded.lib.inventory.PaginatedDataMenu;
import io.github.steaf23.bingoreloaded.lib.inventory.UserInputMenu;
import io.github.steaf23.bingoreloaded.lib.inventory.action.MenuAction;
import io.github.steaf23.bingoreloaded.lib.item.ItemTemplate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public class SelectGameMenu extends PaginatedDataMenu.TextDataMenu {

	private final GameManager gameManager;

	private static final ItemTemplate CREATE_SESSION = new ItemTemplate(6, 5, VanillaItems.EMERALD.type(), BingoReloaded.applyTitleFormat("Create Game").color(NamedTextColor.GREEN));

	public SelectGameMenu(GameManager gameManager, MenuBoard manager) {
		super(manager, BingoMessage.SELECT_GAME_MENU.asPhrase(), gameManager.getSessionNames());
		this.gameManager = gameManager;
	}

	@Override
	public void beforeOpening(PlayerHandle player) {
		super.beforeOpening(player);

		if (BingoReloaded.isAdmin(player)) {
			addAction(CREATE_SESSION, args ->
					new UserInputMenu(args.menu().getMenuBoard(), Component.text("New Game name"), result -> {
						if (result.isBlank()) {
							return;
						}
						gameManager.createSession(result);
						setData(gameManager.getSessionNames());
					}, "bingo_world").open(args.player()));
		}
	}

	@Override
	public void onOptionClickedDelegate(MenuAction.ActionArguments arguments, String sessionName) {
		gameManager.getSession(sessionName).ifPresent(session -> {
			new TeamSelectionMenu(getMenuBoard(), session).open(arguments.player());
		});
	}

	@Override
	public ItemType itemType(String sessionName, boolean selected) {
		boolean isAvailable = gameManager.getSession(sessionName).map(session -> !session.isRunning()).orElse(false);
		return isAvailable ? VanillaItems.SLIME_BALL.type() : VanillaItems.MAGMA_CREAM.type();
	}

	@Override
	public Component displayName(String sessionName, boolean selected) {
		return Component.text(sessionName);
	}
}
