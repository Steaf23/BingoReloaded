package io.github.steaf23.bingoreloaded.gameloop.spawn;

import io.github.steaf23.bingoreloaded.gameloop.BingoSession;
import io.github.steaf23.bingoreloaded.gameloop.phase.BingoGame;
import io.github.steaf23.bingoreloaded.gameloop.spawn.strategy.SpawnStrategy;
import io.github.steaf23.bingoreloaded.lib.api.GlobalPosition;
import io.github.steaf23.bingoreloaded.lib.api.Position;
import io.github.steaf23.bingoreloaded.lib.api.platform.PlatformServer;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.world.BlockBuilder;
import io.github.steaf23.bingoreloaded.player.BingoParticipant;
import io.github.steaf23.bingoreloaded.player.team.TeamContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class PlayerSpawnCoordinator {

	private final SpawnStrategy strategy;
	private final PlatformServer server;
	private final int maxTeleportDistance;

	private List<SpawnStrategy.SpawnSite> sites = new ArrayList<>();

	public PlayerSpawnCoordinator(PlatformServer server, SpawnStrategy strategy, int maxTeleportDistance) {
		this.strategy = strategy;
		this.server = server;
		this.maxTeleportDistance = maxTeleportDistance;
	}

	public void teleportPlayersToStart(BingoSession session, TeamContainer teams, int platformLifetime, int platformSize, int platformSpread) {
		sites = strategy.getSpawnSites(new SpawnStrategy.Context(session, maxTeleportDistance, new Random()), teams);
		for (SpawnStrategy.SpawnSite site : sites) {
			site.players().forEach(p -> {
				teleportPlayerToStart(p, site.position(), platformSpread);
			});
			BingoGame.spawnPlatform(server.getWorld(site.position().dimension()), site.position(), platformSize, true);
			server.taskScheduler().runTask(platformLifetime, _ ->
					BingoGame.removePlatform(server.getWorld(site.position().dimension()), site.position(), platformSize));
		}
	}

	public void teleportPlayerToSpawn(BingoParticipant participant, int platformSpread) {
		getPlayerStartPosition(participant).ifPresent(position ->
				teleportPlayerToStart(participant, position, platformSpread));
	}

	public Optional<GlobalPosition> getPlayerStartPosition(BingoParticipant participant) {
		for (SpawnStrategy.SpawnSite site : sites) {
			if (site.players().contains(participant)) {
				return Optional.of(site.position());
			}
		}
		return Optional.empty();
	}

	private void teleportPlayerToStart(BingoParticipant participant, GlobalPosition to, int spread) {
		if (participant.onlinePlayer().isEmpty())
			return;
		PlayerHandle player = participant.onlinePlayer().get();

		GlobalPosition playerLocation = BlockBuilder.getRandomPosWithinRange(to, spread, spread);
		player.teleportBlocking(playerLocation.add(new Position(0.5, 5.0, 0.5)));

		GlobalPosition spawnLocation = to.clone().moveYBlocks(2);
		player.setRespawnPoint(spawnLocation, true);
	}
}
