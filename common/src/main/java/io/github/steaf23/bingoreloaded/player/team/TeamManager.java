package io.github.steaf23.bingoreloaded.player.team;

import io.github.steaf23.bingoreloaded.data.TeamData;
import io.github.steaf23.bingoreloaded.gameloop.BingoSession;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.player.BingoParticipant;
import io.github.steaf23.bingoreloaded.settings.BingoSettings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TeamManager
{
    void setup();
    void reset();

    default int getParticipantCount() {
        return getParticipants().size();
    }

    default Set<BingoParticipant> getParticipants() {
        return getActiveTeams().getAllParticipants();
    }

    /**
     * @return map of team identifiers and templates for all teams can be joined by the player when trying to join the game.
     * Used by the team selection menu.
     */
    Map<String, TeamData.TeamTemplate> getJoinableTeams();

    TeamContainer getActiveTeams();

    /**
     * Attempts to retrieve the given player as a BingoParticipant.
     * Player does not have to be in the correct session world for this to work.
     * If this player is not (yet) participating, an empty optional will be returned instead
     */
    default Optional<BingoParticipant> getPlayerAsParticipant(@NotNull PlayerHandle player) {
        return getPlayerAsParticipant(player.uniqueId());
    }

    default Optional<BingoParticipant> getPlayerAsParticipant(@NotNull UUID playerId) {
        for (BingoParticipant participant : getParticipants()) {
            if (participant.getId().equals(playerId)) {
                return Optional.of(participant);
            }
        }
        return Optional.empty();
    }

    default int getTeamCount() {
        return getActiveTeams().teamCount();
    }

    /**
     * @return true if the player could be added to the team successfully
     */
    boolean addMemberToTeam(BingoParticipant player, String teamId);

    /**
     * @return true if the player could be removed from all teams successfully
     */
    boolean removeMemberFromTeam(@Nullable BingoParticipant member);

    int getMaxTeamSize();

    int getTotalParticipantCapacity();


    default void handleSettingsUpdated(final BingoSettings newSettings) {
    }

    default void handlePlayerJoinedSessionWorld(PlayerHandle player) {
    }

    default void handlePlayerLeftSessionWorld(PlayerHandle player) {
    }

    default void removeMemberFromOtherSessions(BingoSession thisSession, UUID playerId) {
        thisSession.getGameManager().getSessions().stream()
                .filter(s -> s != thisSession)
                .forEach(otherSession -> otherSession.teamManager.getPlayerAsParticipant(playerId)
                        .ifPresent(otherSession.teamManager::removeMemberFromTeam));
    }

}
