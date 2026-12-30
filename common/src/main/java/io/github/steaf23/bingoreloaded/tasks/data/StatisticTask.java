package io.github.steaf23.bingoreloaded.tasks.data;

import io.github.steaf23.bingoreloaded.api.CardDisplayInfo;
import io.github.steaf23.bingoreloaded.api.TaskDisplayMode;
import io.github.steaf23.bingoreloaded.data.BingoMessage;
import io.github.steaf23.bingoreloaded.lib.api.item.ItemType;
import io.github.steaf23.bingoreloaded.lib.api.statistics.StatisticHandle;
import io.github.steaf23.bingoreloaded.lib.api.statistics.VanillaStatistic;
import io.github.steaf23.bingoreloaded.lib.util.ComponentUtils;
import io.github.steaf23.bingoreloaded.protocol.data.task.TaskFormatting;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.object.ObjectContents;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public record StatisticTask(StatisticHandle statistic, int count, Set<String> tags) implements TaskData {

	public StatisticTask(StatisticHandle statistic) {
		this(statistic, 1);
	}

	public StatisticTask(StatisticHandle statistic, int count) {
        this(statistic, count, new HashSet<>());
	}

	public StatisticTask(StatisticHandle statistic, int count, Set<String> tags) {
		this.statistic = statistic;
		this.count = Math.clamp(count, 1, 64);
		this.tags = tags;
	}

	@Override
	public TaskType getType() {
		return TaskType.STATISTIC;
	}

	@Override
	public Component getName(TaskFormatting formatting) {
		VanillaStatistic stat = statistic.type();
		return switch (stat.category()) {
			case ENTITY_KILLED -> formatting.statisticKillEntityComponent(
					this::entityStatText,
					ComponentUtils.entityName(statistic.entityType()),
					count);
			case KILLED_BY -> formatting.statisticKilledByEntityComponent(
					this::entityStatText,
					ComponentUtils.entityName(statistic.entityType()),
					count);
			case TRAVEL -> formatting.statisticNameComponent(
					ComponentUtils.statistic(statistic),
					count,
					Component.text(" ").append(Component.translatable("soundCategory.block")),
					10);
			case DAMAGE -> formatting.statisticNameComponent(
					ComponentUtils.statistic(statistic),
					count,
					Component.object(ObjectContents.sprite(Key.key("gui"), Key.key("hud/heart/full"))), 1);
			default -> switch (stat.category().type) {
				case CUSTOM -> formatting.statisticNameComponent(
						ComponentUtils.statistic(statistic),
						count,
						Component.empty(),
						1);
				case ITEM, BLOCK -> formatting.statisticItemComponent(
						ComponentUtils.statistic(statistic),
						ComponentUtils.itemName(statistic.itemType()),
						count);
				case ENTITY -> throw new IllegalStateException("This code should not be reachable, please contact the developer!");
			};
		};
	}

	private Component entityStatText(Component... with) {
		return ComponentUtils.statistic(statistic, with);
	}

	@Override
	public Component[] getItemDescription(TaskFormatting formatting) {
		return BingoMessage.LORE_STATISTIC.asMultiline(NamedTextColor.DARK_AQUA);
	}

	@Override
	public Component getChatDescription(TaskFormatting formatting) {
		return Component.text().append(getItemDescription(formatting)).build();
	}

	@Override
	public boolean isTaskEqual(TaskData other) {
		if (!(other instanceof StatisticTask statisticTask))
			return false;

		return statistic.equals(statisticTask.statistic);
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		StatisticTask that = (StatisticTask) o;
		return statistic.equals(that.statistic);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(statistic);
	}

	@Override
	public boolean shouldItemGlow() {
		return true;
	}

	@Override
	public ItemType getDisplayMaterial(CardDisplayInfo context) {
		if (context.statisticDisplay() == TaskDisplayMode.GENERIC_TASK_ITEMS) {
			return ItemType.of("globe_banner_pattern");
		} else {
			return statistic().icon();
		}
	}

	@Override
	public int getRequiredAmount() {
		return count;
	}

	@Override
	public int countToProgressMultiplier() {
		return switch (statistic.type().category()) {
			case TRAVEL -> 1000;
			case DAMAGE -> 20; // statistics value shows in 1/10 of a damage point. 2 damage points == 1 heart.
			default -> 1;
		};
	}

	@Override
	public int presentationToProgressMultiplier() {
		return switch (statistic.type().category()) {
			case TRAVEL -> 100;
			case DAMAGE -> 20; // statistics value shows in 1/10 of a damage point. 2 damage points == 1 heart.
			default -> 1;
		};
	}

	@Override
	public Component progressSuffix() {
		return switch (statistic.type().category()) {
			case TRAVEL -> Component.text(" ").append(Component.translatable("soundCategory.block"));
			case DAMAGE -> Component.object(ObjectContents.sprite(Key.key("gui"), Key.key("hud/heart/full"))); // statistics value shows in 1/10 of a damage point. 2 damage points == 1 heart.
			default -> Component.empty();
		};
	}

	@Override
	public TaskData setRequiredAmount(int newAmount) {
		return new StatisticTask(statistic, newAmount, tags);
	}

}
