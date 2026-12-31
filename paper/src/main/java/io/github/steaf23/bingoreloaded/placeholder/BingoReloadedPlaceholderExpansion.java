package io.github.steaf23.bingoreloaded.placeholder;

import io.github.steaf23.bingoreloaded.BingoReloaded;
import io.github.steaf23.bingoreloaded.data.BingoMessage;
import io.github.steaf23.bingoreloaded.data.BingoStatData;
import io.github.steaf23.bingoreloaded.data.BingoStatType;
import io.github.steaf23.bingoreloaded.gameloop.BingoSession;
import io.github.steaf23.bingoreloaded.gameloop.GameManager;
import io.github.steaf23.bingoreloaded.gameloop.phase.BingoGame;
import io.github.steaf23.bingoreloaded.lib.api.platform.PlatformServer;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.util.ConsoleMessenger;
import io.github.steaf23.bingoreloaded.player.BingoParticipant;
import io.github.steaf23.bingoreloaded.player.EffectOptionFlags;
import io.github.steaf23.bingoreloaded.player.team.BingoTeam;
import io.github.steaf23.bingoreloaded.settings.BingoSettings;
import io.github.steaf23.bingoreloaded.settings.gamemode.GamemodeFeature;
import io.github.steaf23.bingoreloaded.util.timer.GameTimer;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.OfflinePlayer;
import org.codehaus.plexus.util.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Predicate;

public class BingoReloadedPlaceholderExpansion extends PlaceholderExpansion {

	private final BingoReloaded bingo;
	private final BingoPlaceholderFormatter formatter;
	private final PlatformServer server;

	public BingoReloadedPlaceholderExpansion(PlatformServer server, BingoReloaded bingo) {
		this.server = server;
		this.bingo = bingo;
		this.formatter = new BingoPlaceholderFormatter();
	}

	@Override
	public @NotNull String getIdentifier() {
		return "bingoreloaded";
	}

	@Override
	public @NotNull String getAuthor() {
		return String.join(", ", BingoReloaded.getMetaInfo().authors());
	}

	@Override
	public @NotNull String getVersion() {
		return BingoReloaded.getMetaInfo().version();
	}

	@Override
	public boolean persist() {
		return true;
	}

	@Override
	public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
		BingoReloadedPlaceholder placeholder = BingoReloadedPlaceholder.fromString(params);
		if (placeholder == null) {
			ConsoleMessenger.error("unexpected placeholder '" + params + "' not found in bingo reloaded.");
			return null;
		}

		TextComponent defaultComponent = Component.text("-");

		Component placeholderComponent = switch (placeholder) {
			case CREATED_SESSION -> {
				String sessionName = params.replace(BingoReloadedPlaceholder.CREATED_SESSION.getName(), "");

				yield bingo.getGameManager().getSession(sessionName)
						.map(_ -> Component.text(sessionName))
						.orElse(Component.empty());
			}
			case COUNT_SESSION_PLAYERS -> {
				String sessionName = params.replace(BingoReloadedPlaceholder.COUNT_SESSION_PLAYERS.getName(), "");

				yield bingo.getGameManager().getSession(sessionName)
						.map(session -> Component.text(session.teamManager.getParticipants().size()))
						.orElse(Component.empty());
			}
			case COUNT_SESSION_TEAMS -> {
				String sessionName = params.replace(BingoReloadedPlaceholder.COUNT_SESSION_TEAMS.getName(), "");

				yield bingo.getGameManager().getSession(sessionName)
						.map(session -> Component.text(session.teamManager.getTeamCount()))
						.orElse(Component.empty());
			}
			case TEAM_FULL -> getPlayerTeamPlaceholder(player, true, true);
			case TEAM_COLOR -> getPlayerTeamPlaceholder(player, false, true);
			case TEAM_NAME -> getPlayerTeamPlaceholder(player, true, false);
			case CURRENT_TASKS_TEAM -> getPlayerTeam(player)
					.map(team -> Component.text(team.getCompleteCount()))
					.orElse(defaultComponent);
			case CURRENT_TASKS_PLAYER -> getParticipant(player)
					.map(participant -> Component.text(participant.getAmountOfTaskCompleted()))
					.orElse(defaultComponent);
			case CURRENT_TIME -> getSession(player).map(session -> {
				if (session.phase() instanceof BingoGame game) {
					return GameTimer.getTimeAsComponent(game.getGameTime());
				} else {
					return defaultComponent;
				}
			}).orElse(defaultComponent);
			case GAME_STATUS -> getSession(player)
					.map(session -> Component.text(session.gameStatusString()))
					.orElse(defaultComponent);
			case SETTING_GAMEMODE -> getSettings(player)
					.map(settings -> settings.mode().asComponent())
					.orElse(defaultComponent);
			case SETTING_CARDSIZE -> getSettings(player)
					.map(settings -> settings.size().asComponent())
					.orElse(defaultComponent);
			case SETTING_CARDNAME -> getSettings(player)
					.map(settings -> Component.text(settings.cardName()))
					.orElse(defaultComponent);
			case SETTING_KIT -> getSettings(player)
					.map(settings -> settings.kit().getDisplayName())
					.orElse(defaultComponent);
			case SETTING_TEAMCOUNT -> getSettings(player)
					.map(settings -> Component.text(settings.maxTeamCount()))
					.orElse(defaultComponent);
			case SETTING_COUNTDOWN_TYPE -> getSettings(player)
					.map(settings -> Component.text(settings.countdownType().toString()))
					.orElse(defaultComponent);
			case SETTING_DURATION -> getSettings(player)
					.filter(BingoSettings::useCountdown)
					.map(settings -> Component.text(settings.countdownDuration()))
					.orElse(defaultComponent);
			case SETTING_EFFECT_COUNT -> getSettings(player)
					.map(settings -> Component.text(settings.effects().size()))
					.orElse(defaultComponent);
			case SETTING_EFFECT -> {
				String effectIdx = params.replace(BingoReloadedPlaceholder.SETTING_EFFECT.getName(), "");
				if (!StringUtils.isNumeric(effectIdx)) {
					yield defaultComponent;
				}
				int idx = Integer.parseInt(effectIdx) - 1;

				yield getSettings(player)
						.filter(settings -> settings.effects().size() < idx)
						.map(settings -> settings.effects().toArray(EffectOptionFlags[]::new)[idx].name)
						.orElse(defaultComponent);
			}
			case SETTING_HOTSWAP_WINSCORE -> getSettings(player)
					.filter(hasFeature(GamemodeFeature.HOTSWAP_WIN_GOAL).and(BingoSettings::useScoreAsWinCondition))
					.map(settings -> Component.text(settings.hotswapGoal()))
					.orElse(defaultComponent);
			case SETTING_HOTSWAP_EXPIRE -> getSettings(player)
					.filter(hasFeature(GamemodeFeature.TASK_EXPIRATION))
					.map(settings -> Component.text(settings.expireHotswapTasks()))
					.orElse(defaultComponent);
			case SETTING_COMPLETE_WINSCORE -> getSettings(player)
					.filter(hasFeature(GamemodeFeature.COMPLETE_WIN_GOAL).and(BingoSettings::useScoreAsWinCondition))
					.map(settings -> Component.text(settings.completeGoal()))
					.orElse(defaultComponent);
			case SETTING_SEED -> getSettings(player)
					.map(settings -> Component.text(settings.seed()))
					.orElse(defaultComponent);
			case SETTING_TEAMSIZE -> getSettings(player)
					.map(settings -> Component.text(settings.maxTeamSize()))
					.orElse(defaultComponent);
			case SETTING_SEPARATE_CARDS -> getSettings(player)
					.map(settings -> Component.text(settings.differentCardPerTeam()))
					.orElse(defaultComponent);
			case SETTING_BLITZ_START_DURATION -> getSettings(player)
					.filter(settings -> settings.mode().hasFeature(GamemodeFeature.BLITZ_TIMER))
					.map(settings -> Component.text(settings.blitzStartDuration() * 10))
					.orElse(defaultComponent);
			case SETTING_BLITZ_BONUS_DURATION -> getSettings(player)
					.filter(settings -> settings.mode().hasFeature(GamemodeFeature.BLITZ_TIMER))
					.map(settings -> Component.text(settings.blitzBonusDuration() * 10))
					.orElse(defaultComponent);
			case SETTING_BLITZ_RECOVERY_DELAY -> getSettings(player)
					.filter(settings -> settings.mode().hasFeature(GamemodeFeature.BLITZ_TIMER))
					.map(settings -> Component.text(settings.blitzRecoveryDelay()))
					.orElse(defaultComponent);
			case SESSION_NAME -> getPlayerSessionPlaceholder(player);
			case GAMES_WINS -> getPlayerStatPlaceholder(player, BingoStatType.WINS);
			case GAMES_LOSSES -> getPlayerStatPlaceholder(player, BingoStatType.LOSSES);
			case GAMES_PLAYED -> getPlayerStatPlaceholder(player, BingoStatType.PLAYED);
			case TASKS_COMPLETED -> getPlayerStatPlaceholder(player, BingoStatType.TASKS);
			case TASK_COMPLETED_RECORD -> getPlayerStatPlaceholder(player, BingoStatType.RECORD_TASKS);
			case ITEM_USES -> getPlayerStatPlaceholder(player, BingoStatType.ITEM_USES);
			case WAND_USES -> getPlayerStatPlaceholder(player, BingoStatType.WAND_USES);
			case PEARL_USES -> getPlayerStatPlaceholder(player, BingoStatType.PEARL_USES);
			case POUCH_USES -> getPlayerStatPlaceholder(player, BingoStatType.POUCH_USES);
			case TELEPORTER_USES -> getPlayerStatPlaceholder(player, BingoStatType.TELEPORTER_USES);
		};

		if (placeholder == BingoReloadedPlaceholder.TEAM_FULL) {
			return LegacyComponentSerializer.legacySection().serialize(placeholderComponent) + "§r";
		}
		return LegacyComponentSerializer.legacySection().serialize(BingoMessage.createPhrase(getPlaceholderFormat(placeholder), placeholderComponent)) + "§r";
	}

	private Component getPlayerTeamPlaceholder(OfflinePlayer player, boolean getName, boolean getColor) {
		GameManager gameManager = bingo.getGameManager();
		Component noTeamPlaceholder = Component.empty();

		// If a player is online, we can the team from the participant object
		PlayerHandle onlinePlayer = server.getPlayerFromUniqueId(player.getUniqueId());
		if (onlinePlayer != null) {
			return gameManager.getSessionFromWorld(onlinePlayer.world())
					.flatMap(session -> session.teamManager.getPlayerAsParticipant(onlinePlayer))
					.flatMap(BingoParticipant::getTeam)
					.map(team -> placeholderFromTeam(team, getName, getColor))
					.orElse(noTeamPlaceholder);
		}

		// When a player is either not online or in the auto team, we have to get the team manually.
		for (String sessionName : gameManager.getSessionNames()) {
			BingoSession session = gameManager.getSession(sessionName).orElseThrow();

			for (BingoParticipant participant : session.teamManager.getParticipants()) {
				if (participant.getId().equals(player.getUniqueId()) && participant.getTeam().isPresent()) {
					return placeholderFromTeam(participant.getTeam().get(), getName, getColor);
				}
			}
		}

		return noTeamPlaceholder;
	}

	private Component getPlayerStatPlaceholder(OfflinePlayer player, BingoStatType statType) {
		BingoStatData statData = new BingoStatData(server);
		return Component.text(statData.getPlayerStat(player.getUniqueId(), statType));
	}

	private Component placeholderFromTeam(@NotNull BingoTeam team, boolean getName, boolean getColor) {
		if (getColor && getName) {
			//FIXME: weird manual argument shifting is required because of how the color argument works, as we cannot easily get a standalone color...
			return BingoMessage.createPhrase(getPlaceholderFormat(BingoReloadedPlaceholder.TEAM_FULL).replace("{0}", "<" + team.getColor().toString() + ">").replace("{1}", "<0>"),
					placeholderFromTeam(team, true, false));
		}

		if (getColor) {
			return Component.empty();
		}
		if (getName) {
			return BingoMessage.createPhrase(getPlaceholderFormat(BingoReloadedPlaceholder.TEAM_NAME), team.getName());
		}
		return Component.empty();
	}

	private Component getPlayerSessionPlaceholder(OfflinePlayer player) {
		Component noSessionPlaceholder = Component.empty();

		return getSession(player)
				.map(session -> {
					return BingoMessage.createPhrase(getPlaceholderFormat(BingoReloadedPlaceholder.SESSION_NAME), Component.text(bingo.getGameManager().getNameOfSession(session)));
				}).orElse(noSessionPlaceholder);
	}

	private String getPlaceholderFormat(BingoReloadedPlaceholder placeholder) {
		return formatter.format(placeholder);
	}

	private Optional<BingoSession> getSession(OfflinePlayer player) {
		GameManager gameManager = bingo.getGameManager();

		// If a player is online, we can the team from the participant object
		PlayerHandle onlinePlayer = server.getPlayerFromUniqueId(player.getUniqueId());
		if (onlinePlayer != null) {
			return gameManager.getSessionFromWorld(onlinePlayer.world());
		}

		// When a player is either not online or in the auto team, we have to get the team manually.
		for (String sessionName : gameManager.getSessionNames()) {
			BingoSession session = gameManager.getSession(sessionName).orElseThrow();

			for (BingoParticipant participant : session.teamManager.getParticipants()) {
				if (participant.getId().equals(player.getUniqueId()) && participant.getTeam().isPresent()) {
					return Optional.of(session);
				}
			}
		}
		return Optional.empty();
	}

	private Optional<BingoParticipant> getParticipant(OfflinePlayer player) {
		GameManager gameManager = bingo.getGameManager();

		// If a player is online, we can get the team from the participant object
		PlayerHandle onlinePlayer = server.getPlayerFromUniqueId(player.getUniqueId());
		if (onlinePlayer != null) {
			return gameManager.getSessionFromWorld(onlinePlayer.world())
					.flatMap(session -> session.teamManager.getPlayerAsParticipant(onlinePlayer));
		}

		// When a player is either not online or in the auto team, we have to get the team manually.
		for (String sessionName : gameManager.getSessionNames()) {
			BingoSession session = gameManager.getSession(sessionName).orElseThrow();

			for (BingoParticipant participant : session.teamManager.getParticipants()) {
				if (participant.getId().equals(player.getUniqueId()) && participant.getTeam().isPresent()) {
					return Optional.of(participant);
				}
			}
		}
		return Optional.empty();
	}

	private Optional<BingoTeam> getPlayerTeam(OfflinePlayer player) {
		return getParticipant(player).flatMap(BingoParticipant::getTeam);
	}

	private Optional<BingoSettings> getSettings(OfflinePlayer player) {
		return getSession(player).map(session -> session.settingsBuilder.view());
	}

	private Predicate<BingoSettings> hasFeature(GamemodeFeature feature) {
		return settings -> settings.mode().hasFeature(feature);
	}
}
