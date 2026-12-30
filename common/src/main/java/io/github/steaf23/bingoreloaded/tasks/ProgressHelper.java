package io.github.steaf23.bingoreloaded.tasks;

import io.github.steaf23.bingoreloaded.tasks.data.TaskData;

public class ProgressHelper {
	public static int countToProgress(TaskData data, int count) {
		return count * data.countToProgressMultiplier();
	}

	public static int countToPresentation(TaskData data, int count) {
		return count * data.countToProgressMultiplier() / data.presentationToProgressMultiplier();
	}

	public static int getRequiredProgress(TaskData data) {
		return countToProgress(data, data.getRequiredAmount());
	}

	public static int progressToPresentation(TaskData data, int progress) {
		return progress / data.presentationToProgressMultiplier();
	}

	public static int progressToCount(TaskData data, int progress) {
		return progress / data.countToProgressMultiplier();
	}
}
