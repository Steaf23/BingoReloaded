package io.github.steaf23.bingoreloaded.tasks.data;

import io.github.steaf23.bingoreloaded.api.CardDisplayInfo;
import io.github.steaf23.bingoreloaded.lib.api.AdvancementHandle;
import io.github.steaf23.bingoreloaded.lib.api.item.ItemType;
import io.github.steaf23.bingoreloaded.lib.api.platform.PlatformServer;
import io.github.steaf23.bingoreloaded.lib.api.statistics.StatisticHandle;
import io.github.steaf23.bingoreloaded.lib.data.core.DataStorageSerializer;
import io.github.steaf23.bingoreloaded.lib.data.core.tag.TagDataType;
import io.github.steaf23.bingoreloaded.protocol.data.task.TaskFormatting;
import net.kyori.adventure.text.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public interface TaskData {

	DataStorageSerializer<TaskData> SERIALIZER = DataStorageSerializer.of(
			(storage, value) -> {
				storage.setList("tags", TagDataType.STRING, value.tags().stream().toList());
				switch (value) {
					case ItemTask itemTask -> {
						storage.setResourceKey("item", itemTask.itemType().key());
						storage.setInt("count", itemTask.getRequiredAmount());
					}
					case AdvancementTask advancementTask -> {
						if (advancementTask.advancement() != null) {
							storage.setResourceKey("advancement", advancementTask.advancement().key());
						}
					}
					case StatisticTask statisticTask -> {
						storage.setSerializable("statistic", StatisticHandle.SERIALIZER, statisticTask.statistic());
						storage.setInt("count", statisticTask.getRequiredAmount());
					}
					default -> {
					}
				}
			}, storage -> {
				Set<String> tags = new HashSet<>(storage.getList("tags", TagDataType.STRING));

				if (storage.contains("item")) {
					return new ItemTask(ItemType.of(
							storage.getResourceKey("item")),
							storage.getInt("count", 1),
							tags);
				} else if (storage.contains("advancement")) {
					PlatformServer server = storage.serverContext();
					if (server == null) {
						throw new IllegalStateException("Data storage does not have server context when it is required for deserializing advancements.");
					}
					return new AdvancementTask(AdvancementHandle.of(server,
							storage.getResourceKey("advancement")),
							tags);
				} else if (storage.contains("statistic")) {
					return new StatisticTask(
							storage.getSerializable("statistic", StatisticHandle.SERIALIZER),
							storage.getInt("count", 1),
							tags);
				}

				throw new IllegalArgumentException("Task type not found while reading game task from file!");
			});

	enum TaskType {
		ITEM("item"),
		STATISTIC("statistic"),
		ADVANCEMENT("advancement"),
		;

		public final String id;

		TaskType(String id) {
			this.id = id;
		}
	}

	TaskType getType();

	Component getName(TaskFormatting formatData);

	Component getChatDescription(TaskFormatting formatData);

	Component[] getItemDescription(TaskFormatting formatData);

	boolean isTaskEqual(TaskData other);

	boolean shouldItemGlow();

	Set<String> tags();

	ItemType getDisplayMaterial(CardDisplayInfo context);

	/**
	 * @return pre-multiplied required count to complete this task. Use the progress multiplier to estimate the actual required amount.
	 */
	int getRequiredAmount();

	default int countToProgressMultiplier() {
		return 1;
	}

	default int presentationToProgressMultiplier() {
		return 1;
	}

	default Component progressSuffix() {
		return Component.empty();
	}

	/**
	 * @return Copy with the new amount.
	 */
	TaskData setRequiredAmount(int newAmount);

	default boolean hasAnyTag(Set<String> tagsToCheck) {
		return !Collections.disjoint(tagsToCheck, tags());
	}
}
