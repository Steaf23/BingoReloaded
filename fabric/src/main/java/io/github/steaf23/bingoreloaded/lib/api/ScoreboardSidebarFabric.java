package io.github.steaf23.bingoreloaded.lib.api;

import io.github.steaf23.bingoreloaded.lib.api.platform.FabricServer;
import io.github.steaf23.bingoreloaded.lib.util.ConsoleMessenger;
import io.github.steaf23.bingoreloaded.scoreboard.ScoreboardManager;
import io.github.steaf23.bingoreloaded.util.FabricTypes;
import net.kyori.adventure.text.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ScoreboardSidebarFabric implements ScoreboardSidebar {

	private final Objective sidebar;
	private final Scoreboard board;
	private final FabricServer server;

	public ScoreboardSidebarFabric(FabricServer server) {
		this.server = server;
		this.board = new Scoreboard();
		this.sidebar = board.addObjective(
				"info", ObjectiveCriteria.DUMMY, net.minecraft.network.chat.Component.literal("Test"),
				ObjectiveCriteria.RenderType.INTEGER, true, BlankFormat.INSTANCE);
		board.setDisplayObjective(DisplaySlot.SIDEBAR, sidebar);

		for (int i = 0; i < 15; i++) {
			PlayerTeam team = sidebar.getScoreboard().addPlayerTeam("LINE_" + i);
			sidebar.getScoreboard().addPlayerToTeam(getEntry(i), team);
			setText(i, null);
		}
	}

	@Override
	public void setTitle(Component text) {
		sidebar.setDisplayName(FabricTypes.toNativeComponent(server, text));
	}

	@Override
	public void setText(int lineNumber, @Nullable Component text) {
		if (lineNumber < 0 || lineNumber > 14)
		{
			ConsoleMessenger.warn("Line index " + lineNumber + " out of range for text display (use 0-14)");
			return;
		}

		PlayerTeam team = board.getPlayerTeam("LINE_" + lineNumber);
		team.setPlayerPrefix(FabricTypes.toNativeComponent(server, text));
		if (text == null)
			board.resetAllPlayerScores(ScoreHolder.forNameOnly(getEntry(lineNumber)));
		else
			board.getOrCreatePlayerScore(ScoreHolder.forNameOnly(getEntry(lineNumber)), sidebar).set(0);
	}

	@Override
	public void applyToPlayer(UUID playerId) {
		PlayerList list = server.handle().getPlayerList();
		ServerPlayer player = list.getPlayer(playerId);
		if (player != null) {
			ScoreboardManager.applyToPlayer(board, player);
		}
	}

	@Override
	public void removeFromPlayer(UUID playerId) {
		PlayerList list = server.handle().getPlayerList();
		ServerPlayer player = list.getPlayer(playerId);
		if (player != null) {
			ScoreboardManager.removeFromPlayer(board, player);
		}
	}

	private String getEntry(int lineNumber) {
		if (lineNumber < 0 || lineNumber > 14) {
			return "";
		}
		return ChatFormatting.values()[lineNumber].toString();
	}
}
