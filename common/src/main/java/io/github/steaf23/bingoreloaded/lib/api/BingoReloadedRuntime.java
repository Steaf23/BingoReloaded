package io.github.steaf23.bingoreloaded.lib.api;

import io.github.steaf23.bingoreloaded.api.BingoClientManager;
import io.github.steaf23.bingoreloaded.api.TeamDisplay;
import io.github.steaf23.bingoreloaded.data.config.BingoConfigurationData;
import io.github.steaf23.bingoreloaded.gameloop.BingoSession;
import io.github.steaf23.bingoreloaded.lib.api.inventory.CapacityInventoryProvider;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.data.core.DataAccessor;
import io.github.steaf23.bingoreloaded.lib.inventory.BasicMenu;
import io.github.steaf23.bingoreloaded.lib.inventory.MenuBoard;
import io.github.steaf23.bingoreloaded.player.BingoParticipant;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Set;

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

	CapacityInventoryProvider getPouchInventoryProvider();

	MenuBoard getMenuBoard();
	void openSetupWizard(PlayerHandle player);
	void openTeamSelector(PlayerHandle player);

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
