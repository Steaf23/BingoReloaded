package io.github.steaf23.bingoreloaded.api;

import io.github.steaf23.bingoreloaded.cards.TaskCard;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.protocol.data.CreatorTaskSupplier;
import io.github.steaf23.bingoreloaded.protocol.data.card.CustomList;
import io.github.steaf23.bingoreloaded.tasks.GameTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface BingoClientManager {

	boolean playerHasClient(PlayerHandle player);

	boolean playerUsesClientCreator(PlayerHandle player);

	void updateCard(PlayerHandle player, @Nullable TaskCard card);

	void setDeathmatchTask(PlayerHandle player, @Nullable TaskCard card, @Nullable GameTask task);

	void updateHotswapContext(PlayerHandle player, @NotNull List<io.github.steaf23.bingoreloaded.protocol.data.TaskSlot> holders);

	void playerLeavesServer(PlayerHandle player);

	void editListTasks(PlayerHandle player, @NotNull CreatorTaskSupplier tasks, String listName, OnListEdited onListEdited);

	void sendCreatorList(PlayerHandle player, CustomList list);

	class DisabledClientManager implements BingoClientManager {

		@Override
		public boolean playerHasClient(PlayerHandle player) {
			return false;
		}

		@Override
		public boolean playerUsesClientCreator(PlayerHandle player) {
			return false;
		}

		@Override
		public void updateCard(PlayerHandle player, @Nullable TaskCard card) {

		}

		@Override
		public void setDeathmatchTask(PlayerHandle player, @Nullable TaskCard card, @Nullable GameTask task) {

		}

		@Override
		public void updateHotswapContext(PlayerHandle player, @NotNull List<io.github.steaf23.bingoreloaded.protocol.data.TaskSlot> holders) {

		}

		@Override
		public void playerLeavesServer(PlayerHandle player) {

		}

		@Override
		public void editListTasks(PlayerHandle player, @NotNull CreatorTaskSupplier tasks, String listName, OnListEdited onListEdited) {

		}

		@Override
		public void sendCreatorList(PlayerHandle player, CustomList list) {

		}
	}

	@FunctionalInterface
	interface OnListEdited {
		void onListEdited(CustomList list);
	}
}
