package io.github.steaf23.bingoreloaded.gui;

import io.github.steaf23.bingoreloaded.data.config.BingoOptions;
import io.github.steaf23.bingoreloaded.data.config.GameSetup;
import io.github.steaf23.bingoreloaded.gameloop.GameManager;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;

import java.util.List;

public class SetupWizard {

	private final GameManager manager;

	public SetupWizard(GameManager manager) {
		this.manager = manager;
	}

	public record SetupPage(Step step, Component yesText, Component noText, List<Component> body,
	                        List<DialogInput> inputs) {

		public SetupPage(Step step, Component yesText, Component noText, List<Component> body) {
			this(step, yesText, noText, body, List.of());
		}
	}

	public enum Step {
		EXCLUSIVE,
		MULTIPLE_GAMES,
		PHYSICAL_LOBBY,
		EXISTING_WORLD,
		FINISHED,
		WORLD_NAME,
		;
	}

	private static final SetupPage START_PAGE = new SetupPage(
			Step.EXCLUSIVE,
			Component.text(""),
			Component.text(""),
			List.of(
					Component.text("Let's set up Bingo Reloaded! \nYou are seeing this screen because this server installed or updated to at least BingoReloaded v3.7.0 and are a bingo admin."),
					Component.text("--------------------------------------------"),
					Component.text("Is this server only used for Bingo?")));

	private static final SetupPage MULTIPLE_GAMES_PAGE = new SetupPage(
			Step.MULTIPLE_GAMES,
			Component.text(""),
			Component.text(""),
			List.of(Component.text("Do you want to the server to be able to play multiple games of Bingo at the same time?")));

	private static final SetupPage VIRTUAL_PAGE = new SetupPage(
			Step.PHYSICAL_LOBBY,
			Component.text(""),
			Component.text(""),
			List.of(Component.text("Do you want to have a physical lobby?")));

	private static final SetupPage FINISHED_PAGE = new SetupPage(
			Step.FINISHED,
			Component.text(""),
			Component.text(""),
			List.of(Component.text("Do you want to the server to be able to play multiple games of Bingo at the same time?")));

	private static final SetupPage WORLD_PAGE = new SetupPage(
			Step.WORLD_NAME,
			Component.text(""),
			Component.text(""),
			List.of(Component.text("Do you want to the server to be able to play multiple games of Bingo at the same time?")),
			List.of(DialogInput.text("lobby_world", 200, Component.text("Name of the lobby world (case sensitive)"), true, "overworld", 100, TextDialogInput.MultilineOptions.create(1, 20))));


	public void startSetup(PlayerHandle player) {
		player.showDialog(createDialog(START_PAGE, GameSetup.builder()));
	}

	private Dialog createDialog(SetupPage page, GameSetup.Wizard setupBuilder) {
		return Dialog.create(builder -> {
			List<ActionButton> buttons;
			if (page.step == Step.FINISHED) {
				buttons = List.of(ActionButton.builder(Component.text("Done"))
						.action(DialogAction.customClick((response, audience) -> {
							stepCompleted(page.step, audience, false, response, setupBuilder);
							audience.closeDialog();
						}, ClickCallback.Options.builder().build()))
						.build());
			} else {
				buttons = List.of(
						ActionButton.builder(Component.text("Yes"))
								.tooltip(page.yesText)
								.action(DialogAction.customClick((response, audience) -> {
									stepCompleted(page.step, audience, true, response, setupBuilder);
								}, ClickCallback.Options.builder().build()))
								.build(),
						ActionButton.builder(Component.text("No"))
								.tooltip(page.noText)
								.action(DialogAction.customClick((response, audience) -> {
									stepCompleted(page.step, audience, false, response, setupBuilder);
								}, ClickCallback.Options.builder().build()))
								.build());
			}

			builder.empty()
					.base(DialogBase.builder(Component.text("Bingo Setup"))
							.canCloseWithEscape(false)
							.body(page.body.stream().map(m -> DialogBody.plainMessage(m, 300)).toList())
							.inputs(page.inputs)
							.afterAction(DialogBase.DialogAfterAction.NONE)
							.pause(false)
							.build())
					.type(DialogType.multiAction(buttons)
							.columns(2)
							.build());
			}
		);
	}

	private void stepCompleted(Step step, Audience audience, boolean yesPressed, DialogResponseView response, GameSetup.Wizard setupBuilder) {
		switch (step) {
			case EXCLUSIVE -> {
				if (yesPressed) {
					audience.showDialog(createDialog(MULTIPLE_GAMES_PAGE, setupBuilder));
				} else {
					audience.showDialog(createDialog(VIRTUAL_PAGE, setupBuilder));
				}
			}
			case PHYSICAL_LOBBY -> {
				if (yesPressed) {
					audience.showDialog(createDialog(MULTIPLE_GAMES_PAGE, setupBuilder));
				} else {
					audience.showDialog(createDialog(MULTIPLE_GAMES_PAGE, setupBuilder.virtualLobby(true)));
				}
			}
			case MULTIPLE_GAMES -> {
				SetupPage nextPage = WORLD_PAGE;
				if (setupBuilder.getVirtualLobby()) {
					nextPage = FINISHED_PAGE;
				}
				if (yesPressed) {
					audience.showDialog(createDialog(nextPage, setupBuilder.maxConcurrentGames(Integer.MAX_VALUE)));
				} else {
					audience.showDialog(createDialog(nextPage, setupBuilder.maxConcurrentGames(1)));
				}
			}
			case WORLD_NAME -> {
				String name = response.getText("lobby_world");
				if (name != null) {
					setupBuilder.lobbyKey(name);
				}
				audience.showDialog(createDialog(FINISHED_PAGE, setupBuilder));
			}
			case FINISHED -> {
				manager.getGameConfig().setOptionValue(BingoOptions.SETUP, setupBuilder.build());
				manager.setup();
			}
		}
	}
}
