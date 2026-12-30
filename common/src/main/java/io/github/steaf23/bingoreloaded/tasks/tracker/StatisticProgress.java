package io.github.steaf23.bingoreloaded.tasks.tracker;

import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.api.statistics.StatisticHandle;
import io.github.steaf23.bingoreloaded.player.BingoParticipant;

import java.util.function.Consumer;

public class StatisticProgress
{
    private final StatisticHandle statistic;
    private final BingoParticipant player;
    private int progressLeft;

	private int previousGlobalProgress;

	private final Consumer<StatisticProgress> progressUpdatedCallback;

	public StatisticProgress(StatisticHandle statistic, int progressMultiplier, BingoParticipant player, int targetScore, Consumer<StatisticProgress> progressUpdatedCallback) {
		this.statistic = statistic;
		this.player = player;
		this.progressLeft = targetScore;
		this.progressUpdatedCallback = progressUpdatedCallback;
		progressLeft *= progressMultiplier;

		this.previousGlobalProgress = 0;

//        setPlayerTotalScore(0);
	}

	public boolean done() {
		return progressLeft <= 0;
	}

	/**
	 * Updates the progress for statistics that don't get updated with the default Increment event
	 */
	public void updatePeriodicProgress() {
		if (!statistic.type().getsUpdatedOften())
			return;

		int newProgress = getParticipantTotalScore();
		setProgress(newProgress);
	}

	public void setProgress(int newProgress) {
		int progressDelta = newProgress - previousGlobalProgress;

		progressLeft -= Math.max(0, progressDelta);

		previousGlobalProgress = newProgress;

		if (progressDelta != 0) {
			// If there is actual progress, update the consumer
			progressUpdatedCallback.accept(this);
		}
	}

	public int getParticipantTotalScore() {
		PlayerHandle gamePlayer = player.sessionPlayer().orElse(null);
		if (gamePlayer == null) {
			return 0;
		}

        return gamePlayer.getStatisticValue(statistic);
    }

	public StatisticHandle getStatistic() {
		return statistic;
	}

	public int getProgressLeft() {
		return progressLeft;
	}

	public BingoParticipant getParticipant() {
		return player;
	}
}
