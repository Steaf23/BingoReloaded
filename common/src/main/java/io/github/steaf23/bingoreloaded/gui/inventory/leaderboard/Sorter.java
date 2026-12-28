package io.github.steaf23.bingoreloaded.gui.inventory.leaderboard;

import io.github.steaf23.bingoreloaded.data.record.GameRecord;

import java.util.Comparator;

public record Sorter(SortType type, boolean descending) {

	public enum SortType {
		CREATED_DATETIME
	}

	public Comparator<GameRecord> sort() {
		var base = switch (type) {
			case CREATED_DATETIME -> Comparator.comparing(GameRecord::timestamp);
		};
		if (descending) {
			return base.reversed();
		}
		return base;
	}
}
