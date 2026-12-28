package io.github.steaf23.bingoreloaded.gui.inventory.leaderboard;

import io.github.steaf23.bingoreloaded.BingoReloaded;
import io.github.steaf23.bingoreloaded.data.BingoSettingsData;
import io.github.steaf23.bingoreloaded.data.record.GameRecord;
import io.github.steaf23.bingoreloaded.data.record.LeaderboardData;
import io.github.steaf23.bingoreloaded.lib.api.item.ItemType;
import io.github.steaf23.bingoreloaded.lib.api.item.VanillaItems;
import io.github.steaf23.bingoreloaded.lib.inventory.FilterType;
import io.github.steaf23.bingoreloaded.lib.inventory.MenuBoard;
import io.github.steaf23.bingoreloaded.lib.inventory.PaginatedDataMenu;
import io.github.steaf23.bingoreloaded.lib.inventory.action.ComboBoxButtonAction;
import io.github.steaf23.bingoreloaded.lib.inventory.action.MenuAction;
import io.github.steaf23.bingoreloaded.lib.item.ItemTemplate;
import io.github.steaf23.bingoreloaded.settings.BingoSettings;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.List;
import java.util.Map;

public class LeaderboardManageMenu extends PaginatedDataMenu<GameRecord> {

	private final LeaderboardData leaderboard;
	private Sorter sorter;

	private static final ItemTemplate ORDER_DESCENDING = new ItemTemplate(VanillaItems.ELYTRA.type(),
			BingoReloaded.applyTitleFormat("Ordered by oldest"));
	private static final ItemTemplate ORDER_ASCENDING = new ItemTemplate(VanillaItems.ELYTRA.type(),
			BingoReloaded.applyTitleFormat("Ordered by most recent"));

	private final Map<String, BingoSettings> allSettings;

	public LeaderboardManageMenu(MenuBoard board, LeaderboardData leaderboard) {
		super(board, Component.text("Manage Leaderboard"), createOptions(leaderboard, new Sorter(Sorter.SortType.CREATED_DATETIME, false)), FilterType.NONE);
		this.leaderboard = leaderboard;

		this.allSettings = leaderboard.getSettings(new BingoSettingsData());
		this.sorter = new Sorter(Sorter.SortType.CREATED_DATETIME, false);

		addAction(new ComboBoxButtonAction.Builder("descending", ORDER_DESCENDING)
				.addOption("ascending", ORDER_ASCENDING)
				.setCallback((currentValue, newValue, arguments) -> {
					sorter = new Sorter(sorter.type(), !sorter.descending());
					setData(createOptions(leaderboard, sorter));
					return true;
				})
				.buildAction(ItemTemplate.slotFromXY(2, 5)));
	}

	@Override
	public void onOptionClickedDelegate(MenuAction.ActionArguments arguments, GameRecord clickedOption) {
		if (arguments.isRightClick()) {
			leaderboard.purgeFilteredRecords(gameRecord -> gameRecord.equals(clickedOption));
			setData(createOptions(leaderboard, sorter));
		}
	}

	@Override
	public ItemType itemType(GameRecord gameRecord, boolean selected) {
		return VanillaItems.IRON_INGOT.type();
	}

	@Override
	public Component displayName(GameRecord gameRecord, boolean selected) {
		return Component.text(gameRecord.timestamp().toString());
	}

	@Override
	public ItemTemplate editItem(ItemTemplate item, GameRecord gameRecord, boolean selected) {
		item.addDescription("input",10, INPUT_RIGHT_CLICK.append(Component.text("Remove record").color(NamedTextColor.RED)));

		if (!allSettings.containsKey(gameRecord.settingsId())) {
			return item;
		}

		Component winningTeam = Component.text("-- Not Finished --");
		if (!gameRecord.winningTeam().isBlank()) {
			GameRecord.TeamRecord team = gameRecord.teams().get(gameRecord.winningTeam());
			winningTeam = team.team().coloredName().decorate(TextDecoration.BOLD);
		}
		BingoSettings settings = allSettings.get(gameRecord.settingsId());
		item.setLore(Component.text("Gamemode: ").append(settings.mode().asComponent()).append(Component.text(" ")).append(settings.size().asComponent()),
				Component.text("Kit: ").append(settings.kit().getDisplayName()),
				Component.text("Winning Team: ").append(winningTeam)
		);
		return item;
	}

	public static List<GameRecord> createOptions(LeaderboardData leaderboard, Sorter sorter) {
		return leaderboard.getAllRecords().stream()
				.sorted(sorter.sort())
				.toList();
	}
}
