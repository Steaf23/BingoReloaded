package io.github.steaf23.bingoreloaded.gameloop.spawn;

import io.github.steaf23.bingoreloaded.gameloop.BingoSession;
import io.github.steaf23.bingoreloaded.gameloop.phase.BingoGame;
import io.github.steaf23.bingoreloaded.gameloop.spawn.strategy.SpawnStrategy;
import io.github.steaf23.bingoreloaded.lib.api.GlobalPosition;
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

	public void teleportPlayersToStart(BingoSession session, TeamContainer teams, int platformLifetime) {
		sites = strategy.getSpawnSites(new SpawnStrategy.Context(session, maxTeleportDistance, new Random()), teams);
		for (SpawnStrategy.SpawnSite site : sites) {
			site.players().forEach(p -> {
				teleportPlayerToStart(p, site.position(), 4);
			});
			BingoGame.spawnPlatform(server.getWorld(site.position().dimension()), site.position(), 5, true);
			server.taskScheduler().runTask(platformLifetime, _ ->
					BingoGame.removePlatform(server.getWorld(site.position().dimension()), site.position(), 5));
		}
	}

	public void teleportPlayerToSpawn(BingoParticipant participant) {
		getPlayerStartPosition(participant).ifPresent(position ->
				teleportPlayerToStart(participant, position, 4));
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
		playerLocation.moveYBlocks(5);
		player.teleportBlocking(playerLocation);

		GlobalPosition spawnLocation = to.clone().moveYBlocks(2);
		player.setRespawnPoint(spawnLocation, true);
	}
}
