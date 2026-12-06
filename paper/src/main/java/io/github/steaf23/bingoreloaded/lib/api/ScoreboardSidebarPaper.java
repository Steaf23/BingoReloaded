package io.github.steaf23.bingoreloaded.lib.api;

import io.github.steaf23.bingoreloaded.lib.util.ConsoleMessenger;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ScoreboardSidebarPaper implements ScoreboardSidebar {

	private final Scoreboard board;
	private final Objective sidebar;

	public ScoreboardSidebarPaper() {
		this.board = Bukkit.getScoreboardManager().getNewScoreboard();
		this.sidebar = board.registerNewObjective("info", Criteria.DUMMY, Component.text("Test"));
		sidebar.setDisplaySlot(DisplaySlot.SIDEBAR);
		sidebar.numberFormat(NumberFormat.blank());

		for (int i = 0; i < 15; i++) {
			Team team = board.registerNewTeam("LINE_" + i);
			team.addEntry(getEntry(i));
			setText(i, null);
		}
	}

	@Override
	public void setTitle(Component text) {
		sidebar.displayName(text);
	}

	@Override
	public void setText(int lineNumber, @Nullable Component text) {
		if (lineNumber < 0 || lineNumber > 14)
		{
			ConsoleMessenger.warn("Line index " + lineNumber + " out of range for text display (use 0-14)");
			return;
		}

		Team team = board.getTeam("LINE_" + lineNumber);
		team.prefix(text);
		if (text == null)
			board.resetScores(getEntry(lineNumber));
		else
			sidebar.getScore(getEntry(lineNumber)).setScore(0);
	}

	@Override
	public void applyToPlayer(UUID playerId) {
		Player player = Bukkit.getPlayer(playerId);
		if (player != null) {
			player.setScoreboard(board);
		}
	}

	@Override
	public void removeFromPlayer(UUID playerId) {
		Player player = Bukkit.getPlayer(playerId);
		if (player != null) {
			player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
		}
	}

	private String getEntry(int lineNumber) {
		if (lineNumber < 0 || lineNumber > 14) {
			return "";
		}
		return ChatColor.values()[lineNumber].toString();
	}
}
