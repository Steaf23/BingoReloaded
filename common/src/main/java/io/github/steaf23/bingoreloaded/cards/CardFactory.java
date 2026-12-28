package io.github.steaf23.bingoreloaded.cards;

import io.github.steaf23.bingoreloaded.BingoReloaded;
import io.github.steaf23.bingoreloaded.api.CardDisplayInfo;
import io.github.steaf23.bingoreloaded.api.CardMenu;
import io.github.steaf23.bingoreloaded.api.TaskDisplayMode;
import io.github.steaf23.bingoreloaded.data.BingoMessage;
import io.github.steaf23.bingoreloaded.data.config.BingoOptions;
import io.github.steaf23.bingoreloaded.gameloop.GameManager;
import io.github.steaf23.bingoreloaded.gameloop.phase.BingoGame;
import io.github.steaf23.bingoreloaded.gui.inventory.card.GenericCardMenu;
import io.github.steaf23.bingoreloaded.gui.inventory.card.HotswapGenericCardMenu;
import io.github.steaf23.bingoreloaded.lib.api.BingoReloadedRuntime;
import io.github.steaf23.bingoreloaded.lib.api.platform.PlatformServer;
import io.github.steaf23.bingoreloaded.lib.inventory.MenuBoard;
import io.github.steaf23.bingoreloaded.settings.BingoSettings;
import io.github.steaf23.bingoreloaded.settings.gamemode.BingoGamemodes;
import io.github.steaf23.bingoreloaded.tasks.TaskGenerator;

import java.util.HashSet;
import java.util.Set;

public class CardFactory
{
    public static TaskCard fromGame(BingoReloadedRuntime runtime, BingoGame game, boolean texturedMenu) {
        BingoSettings settings = game.getSettings();
        CardSize size = settings.size();

        boolean allowViewingAllCards = game.getConfig().getOptionValue(BingoOptions.ALLOW_VIEWING_ALL_CARDS);
        CardDisplayInfo displayInfo = new CardDisplayInfo(
                settings.mode(),
                size,
                game.getConfig().getOptionValue(BingoOptions.SHOW_UNIQUE_ADVANCEMENT_ITEMS) ? TaskDisplayMode.UNIQUE_TASK_ITEMS : TaskDisplayMode.GENERIC_TASK_ITEMS,
                game.getConfig().getOptionValue(BingoOptions.SHOW_UNIQUE_STATISTIC_ITEMS) ? TaskDisplayMode.UNIQUE_TASK_ITEMS : TaskDisplayMode.GENERIC_TASK_ITEMS,
                allowViewingAllCards,
                game.taskFormatting);

        CardMenu menu = createMenu(runtime.getMenuBoard(), game.getSession().getGameManager(), displayInfo);
        return settings.mode().createTaskCard(menu, game);
    }

    private static CardMenu createMenu(MenuBoard menuBoard, GameManager manager, CardDisplayInfo displayInfo) {
        boolean useHotswapMenu = displayInfo.mode() == BingoGamemodes.HOTSWAP || displayInfo.mode() == BingoGamemodes.BLITZ;
        if (useHotswapMenu) {
            return new HotswapGenericCardMenu(manager, menuBoard, displayInfo, null);
        }

        return new GenericCardMenu(manager, menuBoard, displayInfo, null);
    }


    public static Set<TaskCard> generateCardsForGame(BingoGame game) {
        Set<TaskCard> uniqueCards = new HashSet<>();

        PlatformServer server = game.getSession().getGameManager().getServer();
        BingoReloadedRuntime runtime = game.getSession().getGameManager().getRuntime();

        var generatorSettings = TaskGenerator.generatorSettingsFromGame(game);

        TaskCard masterCard = CardFactory.fromGame(runtime, game, BingoReloaded.useResourcePack());
        if (game.getSettings().differentCardPerTeam() && masterCard.canGenerateSeparateCards()) {
            // Generate a new card for each team.
            game.getTeamManager().getActiveTeams().forEach(t -> {
                TaskCard card = masterCard.copy(BingoMessage.SHOW_TEAM_CARD_NAME.asPhrase(t.getColoredName()));
                card.generateCard(server, generatorSettings);
                t.setup(card, game.getConfig());
                uniqueCards.add(card);
            });
        } else {
            // Otherwise generate the card only once and copy it for all teams
            masterCard.generateCard(server, generatorSettings);
            game.getTeamManager().getActiveTeams().forEach(t -> {
                TaskCard card = masterCard.copy(BingoMessage.SHOW_TEAM_CARD_NAME.asPhrase(t.getColoredName()));
                t.setup(card, game.getConfig());
                uniqueCards.add(card);
            });
        }
        return uniqueCards;
    }
}
