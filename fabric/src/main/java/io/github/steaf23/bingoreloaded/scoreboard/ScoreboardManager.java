package io.github.steaf23.bingoreloaded.scoreboard;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetDisplayObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket;
import net.minecraft.network.protocol.game.ClientboundSetScorePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ScoreboardManager {

	public static void applyToPlayer(Scoreboard board, ServerPlayer player) {
		Set<Objective> objectives = new HashSet();

		for (DisplaySlot slot : DisplaySlot.values()) {
			Objective objective = board.getDisplayObjective(slot);
			if (objective != null && !objectives.contains(objective)) {
				for (Packet<?> packet : getStartTrackingPackets(board, objective)) {
					player.connection.send(packet);
				}

				objectives.add(objective);
			}
		}
	}

	public static void removeFromPlayer(Scoreboard board, ServerPlayer player) {
		Set<Objective> objectives = new HashSet();

		for (DisplaySlot slot : DisplaySlot.values()) {
			Objective objective = board.getDisplayObjective(slot);
			if (objective != null && !objectives.contains(objective)) {
				for (Packet<?> packet : getStopTrackingPackets(board, objective)) {
					player.connection.send(packet);
				}

				objectives.add(objective);
			}
		}
	}

	// Copied from vanilla
	private static List<Packet<?>> getStartTrackingPackets(Scoreboard board, final Objective objective) {
		List<Packet<?>> packets = new ArrayList();
		packets.add(new ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_ADD));

		for (DisplaySlot slot : DisplaySlot.values()) {
			if (board.getDisplayObjective(slot) == objective) {
				packets.add(new ClientboundSetDisplayObjectivePacket(slot, objective));
			}
		}

		for (PlayerScoreEntry score : board.listPlayerScores(objective)) {
			packets.add(
					new ClientboundSetScorePacket(
							score.owner(),
							objective.getName(),
							score.value(),
							Optional.ofNullable(score.display()),
							Optional.ofNullable(score.numberFormatOverride())
					)
			);
		}

		return packets;
	}

	public static List<Packet<?>> getStopTrackingPackets(Scoreboard scoreboard, final Objective objective) {
		List<Packet<?>> packets = new ArrayList();
		packets.add(new ClientboundSetObjectivePacket(objective, ClientboundSetObjectivePacket.METHOD_REMOVE));

		for (DisplaySlot slot : DisplaySlot.values()) {
			if (scoreboard.getDisplayObjective(slot) == objective) {
				packets.add(new ClientboundSetDisplayObjectivePacket(slot, objective));
			}
		}

		return packets;
	}

}
