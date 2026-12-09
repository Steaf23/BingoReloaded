package io.github.steaf23.bingoreloaded.gui.hud;

import io.github.steaf23.bingoreloaded.data.ScoreboardData;
import io.github.steaf23.bingoreloaded.lib.api.ScoreboardSidebar;
import io.github.steaf23.bingoreloaded.lib.api.platform.PlatformServer;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.menu.InfoMenu;
import net.kyori.adventure.text.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Adapt a scoreboard (mainly sidebar) to a shared display for displaying plugin information in the server.
 */
public class ScoreboardDisplay implements SharedDisplay {

	private final String templateKey;
	protected InfoMenu data;
	protected final ScoreboardSidebar sidebar;

	Set<UUID> players = new HashSet<>();

	public ScoreboardDisplay(String templateKey, ScoreboardSidebar sidebar) {
		this.templateKey = templateKey;
		this.sidebar = sidebar;
	}

	@Override
	public void update(PlatformServer server, InfoMenu info) {
		this.data = info;

		ScoreboardData.SidebarTemplate template = new ScoreboardData().loadTemplate(templateKey, data.registeredFields);

		for (UUID id: players) {
			PlayerHandle player = server.getPlayerFromUniqueId(id);
			if (player == null) {
				continue;
			}

			this.sidebar.clearText();
			this.sidebar.setTitle(SidebarTemplater.title(template, player));

			List<Component> lines = SidebarTemplater.sidebarComponents(template, player);
			for (int i = 0; i < Math.min(15, lines.size()); i++) {
				this.sidebar.setText(i, lines.get(i));
			}

			this.sidebar.applyToPlayer(id);
		}
	}

	@Override
	public void addPlayer(PlayerHandle player) {
		players.add(player.uniqueId());
		update(player.server(), data);
	}

	@Override
	public void removePlayer(PlayerHandle player) {
		this.sidebar.removeFromPlayer(player.uniqueId());
		players.remove(player.uniqueId());
	}

	@Override
	public void clearPlayers() {
		for (UUID id : players) {
			sidebar.removeFromPlayer(id);
		}
		players.clear();
	}
}
