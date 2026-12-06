package io.github.steaf23.bingoreloaded.data.record;

import io.github.steaf23.bingoreloaded.data.TeamData;
import io.github.steaf23.bingoreloaded.lib.data.core.DataStorage;
import io.github.steaf23.bingoreloaded.lib.data.core.DataStorageSerializer;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record GameRecord(String settingsId, SettingsType settingsType, Map<String, TeamRecord> teams,
                         String winningTeam, Date timestamp, long playTime) {

	public record TeamRecord(int score, TeamData.TeamTemplate team, List<ParticipantRecord> participants) {

	}

	public record ParticipantRecord(int contribution, String displayName, UUID id) {

	}

	public enum SettingsType {
		PRESET("preset"),
		CUSTOM("custom"),
		;

		public final String configName;

		SettingsType(String configName) {
			this.configName = configName;
		}

		public static SettingsType fromString(String str) {
			return switch (str) {
				case "preset" -> PRESET;
				default -> CUSTOM;
			};
		}
	}

	public static final DataStorageSerializer<GameRecord> SERIALIZER = DataStorageSerializer.of(
			(storage, value) -> {
				storage.setString("settings", value.settingsId());
				storage.setString("settings_type", value.settingsType().configName);
				storage.setString("winning_team", value.winningTeam());
				storage.setLong("timestamp", value.timestamp().getTime());
				storage.setLong("game_time", value.playTime());

				for (String teamId : value.teams().keySet()) {
					GameRecord.TeamRecord team = value.teams().get(teamId);
					DataStorage teamStore = storage.createNew();
					writeTeam(teamStore, team);
					storage.setStorage("teams." + teamId, teamStore);
				}
			}, storage -> {
				String settings = storage.getString("settings", "");
				if (settings.isEmpty()) {
					UUID oldId = storage.getUUID("settings");
					if (oldId != null) {
						settings = oldId.toString();
					}
				}
				GameRecord.SettingsType settingsType = GameRecord.SettingsType.fromString(storage.getString("settings_type", "custom"));
				String winningTeam = storage.getString("winning_team", "");
				long time = storage.getLong("timestamp", 0);
				Date date = new Date(time);
				long gameTime = storage.getLong("game_time", 0);

				Map<String, GameRecord.TeamRecord> teams = new HashMap<>();
				if (storage.contains("teams")) {
					for (String teamId : storage.getStorage("teams").getKeys()) {
						GameRecord.TeamRecord team = readTeam(storage.getStorage("teams." + teamId));
						teams.put(teamId, team);
					}
				}

				return new GameRecord(settings, settingsType, teams, winningTeam, date, gameTime);
			});

	private static GameRecord.TeamRecord readTeam(DataStorage storage) {
		int score = storage.getInt("score", 0);
		TeamData.TeamTemplate team = storage.getSerializable("team", TeamData.TeamTemplate.SERIALIZER);

		List<GameRecord.ParticipantRecord> participants = new ArrayList<>();
		for (DataStorage participant : storage.getList("participants")) {
			int contribution = participant.getInt("contribution", 0);
			String displayName = participant.getString("name", "");
			UUID playerId = participant.getUUID("uuid");

			GameRecord.ParticipantRecord playerRecord = new GameRecord.ParticipantRecord(contribution, displayName, playerId);
			participants.add(playerRecord);
		}

		return new GameRecord.TeamRecord(score, team, participants);
	}

	private static void writeTeam(DataStorage storage, GameRecord.TeamRecord team) {
		storage.setInt("score", team.score());
		storage.setSerializable("team", TeamData.TeamTemplate.SERIALIZER, team.team());


		List<DataStorage> participants = new ArrayList<>();
		for (GameRecord.ParticipantRecord participant : team.participants()) {
			DataStorage wrapper = storage.createNew();
			wrapper.setInt("contribution", participant.contribution());
			wrapper.setString("name", participant.displayName());
			wrapper.setUUID("uuid", participant.id());
			participants.add(wrapper);
		}

		storage.setList("participants", participants);
	}
}


