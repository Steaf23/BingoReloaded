package io.github.steaf23.bingoreloaded.lib.api;

import io.github.steaf23.bingoreloaded.api.BingoClientManager;
import io.github.steaf23.bingoreloaded.api.CardDisplayInfo;
import io.github.steaf23.bingoreloaded.api.CardMenu;
import io.github.steaf23.bingoreloaded.api.TeamDisplay;
import io.github.steaf23.bingoreloaded.data.config.BingoConfigurationData;
import io.github.steaf23.bingoreloaded.data.record.LeaderboardData;
import io.github.steaf23.bingoreloaded.gameloop.BingoSession;
import io.github.steaf23.bingoreloaded.gameloop.phase.BingoGame;
import io.github.steaf23.bingoreloaded.gameloop.phase.PregameLobby;
import io.github.steaf23.bingoreloaded.lib.api.inventory.CapacityInventoryProvider;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.data.core.DataAccessor;
import io.github.steaf23.bingoreloaded.lib.inventory.BasicMenu;
import io.github.steaf23.bingoreloaded.player.BingoParticipant;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Used by BingoReloaded to set up features that are implemented by each platform separately.
 */
public interface BingoReloadedRuntime {

	DataAccessor getConfigData();
	Collection<DataAccessor> getDataToRegister();
	void setupConfig();

	Set<EntityType> getValidEntityTypesForStatistics();

	record LanguageData(DataAccessor selectedLanguage, DataAccessor backupLanguage){};
	LanguageData getLanguageData(String language);
	void onLanguageUpdated();
	void onConfigReloaded(BingoConfigurationData config);

	void registerCommands();

	@Nullable WorldHandle createBingoOverworld(Key worldKey, Key generationOptions);

	CardMenu createMenu(boolean textured, CardDisplayInfo displayInfo);

	CapacityInventoryProvider getPouchInventoryProvider();

	void openSetupWizard(PlayerHandle player);
	void openBingoMenu(PlayerHandle player, BingoSession session);
	void openTeamEditor(PlayerHandle player);
	void openBingoCreator(PlayerHandle player);
	void openTeamCardSelect(PlayerHandle player, BingoSession session);
	void openTeamSelector(PlayerHandle player);
	void openVoteMenu(PlayerHandle player, PregameLobby lobby);
	void openLeaderboard(PlayerHandle player, LeaderboardData historyData, boolean categorizeByPresets);
	void openTeamTeleporter(BingoParticipant player, BingoGame game, Consumer<PlayerHandle> callback);

	void editCardDescription(PlayerHandle playerHandle, String currentName, String currentDescription, BasicMenu parentMenu, CardDescriptionEditor callback);
	void givePlayerCardItem(@NotNull BingoParticipant player, int cardSlot);

	TeamDisplay createTeamDisplay(BingoSession session);

	BingoClientManager getClientManager();

	@FunctionalInterface
	interface CardDescriptionEditor
	{
		void edit(PlayerHandle player, BasicMenu parentMenu, String oldName, String newName, String newDescription);
	}
}
