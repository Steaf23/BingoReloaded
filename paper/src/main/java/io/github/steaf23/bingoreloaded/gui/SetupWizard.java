package io.github.steaf23.bingoreloaded.gui;

import io.github.steaf23.bingoreloaded.data.BingoMessage;
import io.github.steaf23.bingoreloaded.data.config.BingoOptions;
import io.github.steaf23.bingoreloaded.data.config.GameSetup;
import io.github.steaf23.bingoreloaded.gameloop.GameManager;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.protocol.message.MessageParser;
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
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SetupWizard {

	private final GameManager manager;
	private final Map<Key, SetupPage> pages = new HashMap<>();

	public SetupWizard(GameManager manager) {
		this.manager = manager;
	}

	public record SetupPage(
			Component leftText,
			Component rightText,
			Component leftTooltip,
			Component rightTooltip,
			List<Component> body,
			List<DialogInput> inputs,
			boolean addSecondButton
	) {
		public static Builder builder() {
			return new Builder();
		}

		public static class Builder {
			private Component leftText = Component.text("Yes");
			private Component rightText = Component.text("No");
			private Component leftTooltip = Component.empty();
			private Component rightTooltip = Component.empty();
			private List<Component> body = List.of();
			private List<DialogInput> inputs = List.of();
			private boolean addSecondButton = false;

			public Builder leftText(Component text, Component tooltip) {
				this.leftText = text;
				this.leftTooltip = tooltip;
				return this;
			}

			public Builder rightText(Component text, Component tooltip) {
				this.rightText = text;
				this.rightTooltip = tooltip;
				this.addSecondButton = true;
				return this;
			}

			public Builder body(List<Component> body) {
				this.body = body;
				return this;
			}

			public Builder addBody(Component component) {
				this.body = new ArrayList<>(this.body);
				this.body.add(component);
				return this;
			}

			public Builder inputs(List<DialogInput> inputs) {
				this.inputs = inputs;
				return this;
			}

			public Builder addInput(DialogInput input) {
				this.inputs = new ArrayList<>(this.inputs);
				this.inputs.add(input);
				return this;
			}

			public Builder addSecondButton(boolean addSecondButton) {
				this.addSecondButton = addSecondButton;
				return this;
			}

			public SetupPage build() {
				return new SetupPage(
						leftText,
						rightText,
						leftTooltip,
						rightTooltip,
						body,
						inputs,
						addSecondButton
				);
			}
		}
	}

	private static final SetupPage START_PAGE = SetupPage.builder()
			.leftText(Component.text("Start setup"), Component.empty())
			.body(List.of(
					Component.text("Let's set up ").append(BingoMessage.MESSAGE_PREFIX.asPhrase()).append(Component.text("\nYou are seeing this screen because this server installed or updated to at least Bingo Reloaded v3.7.0 and you are a bingo admin.")),
					MessageParser.MINI_BUILDER.deserialize("<gray><italic>Everything you choose here will only be used to set up the config internally. You can run <red>/bingo setup</red> or edit the options directly inside <red>config.yml</red> found in the plugin folder.</italic></gray>")
			))
			.build();

	private static final SetupPage EXCLUSIVE = SetupPage.builder()
			.body(List.of(
					Component.text("Will this server only be used to play Bingo (no SMP or other minigames)?")
			))
			.addSecondButton(true)
			.build();

	private static final SetupPage MULTIPLE_GAMES_PAGE = SetupPage.builder()
			.addSecondButton(true)
			.addBody(Component.text("Do you want the server to be able to play multiple games of Bingo at the same time?"))
			.build();

	private static final SetupPage PHYSICAL_LOBBY_PAGE = SetupPage.builder()
			.addSecondButton(true)
			.addBody(Component.text("Do you want to have a physical lobby world?"))
			.build();

	private static final SetupPage LIMIT_GAMES = SetupPage.builder()
			.addSecondButton(true)
			.addBody(Component.text("Do you want to limit the amount of games of Bingo that can be played at the same time?"))
			.addInput(DialogInput.numberRange("max_games", 200, Component.text("Concurrent games"), "options.generic_value", 1, 16, 1.0F, 1.0F))
			.build();

	private static final SetupPage WORLD_NAME_PAGE = SetupPage.builder()
			.leftText(Component.text("Next Step"), Component.empty())
			.addBody(Component.text("Please enter the name of an existing world/ dimension that will be used to play Bingo in."))
			.addInput(DialogInput.text("lobby_world", 200, Component.text("Name of the existing game world to use for Bingo (case sensitive)"), true, "overworld", 100, TextDialogInput.MultilineOptions.create(1, null)))
			.build();

	private static final SetupPage LOBBY_NAME_PAGE = SetupPage.builder()
			.leftText(Component.text("Next Step"), Component.empty())
			.addBody(Component.text("Please enter the name of an existing world/ dimension that will be used to host the Bingo lobby."))
			.addInput(DialogInput.text("lobby_world", 200, Component.text("Name of the existing lobby world to use for Bingo (case sensitive)"), true, "overworld", 100, TextDialogInput.MultilineOptions.create(1, null)))
			.build();

	private static final SetupPage FINISHED_PAGE = SetupPage.builder()
			.leftText(Component.text("Done"), Component.empty())
			.body(List.of(
					Component.text("Everything is set up!"),
					MessageParser.MINI_BUILDER.deserialize("<red>If you used <dark_red>/bingo setup</dark_red> to start this setup process, make sure to restart the server to apply all changes!<red>")
			))
			.build();

	public void startSetup(PlayerHandle player) {
		player.showDialog(createDialog(START_PAGE, GameSetup.builder()));
	}

	private Dialog createDialog(SetupPage page, GameSetup.Wizard setupBuilder) {
		return Dialog.create(builder -> {
			List<ActionButton> buttons = new ArrayList<>();
			buttons.add(ActionButton.builder(page.leftText)
					.tooltip(page.leftTooltip)
					.action(DialogAction.customClick((response, audience) -> {
						stepCompleted(page, audience, true, response, setupBuilder);
					}, ClickCallback.Options.builder().build()))
					.build());

			if (page.addSecondButton) {
				buttons.add(ActionButton.builder(page.rightText)
						.tooltip(page.rightTooltip)
						.action(DialogAction.customClick((response, audience) -> {
							stepCompleted(page, audience, false, response, setupBuilder);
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
							.exitAction(ActionButton.builder(Component.text("Cancel Setup"))
									.tooltip(Component.text("Setup will not be completed, before playing, complete the setup using /bingo setup"))
									.action(DialogAction.staticAction(ClickEvent.callback(Audience::closeDialog)))
									.build())
							.build());
			}
		);
	}

	private void stepCompleted(SetupPage page, Audience audience, boolean yesPressed, DialogResponseView response, GameSetup.Wizard setupBuilder) {
		if (page == START_PAGE) {
			audience.showDialog(createDialog(EXCLUSIVE, setupBuilder));
		} else if (page == EXCLUSIVE) {
			if (yesPressed) {
				audience.showDialog(createDialog(MULTIPLE_GAMES_PAGE, setupBuilder));
			} else {
				audience.showDialog(createDialog(PHYSICAL_LOBBY_PAGE, setupBuilder));
			}
		} else if (page == PHYSICAL_LOBBY_PAGE) {
			if (yesPressed) {
				audience.showDialog(createDialog(MULTIPLE_GAMES_PAGE, setupBuilder));
			} else {
				audience.showDialog(createDialog(MULTIPLE_GAMES_PAGE, setupBuilder.virtualLobby(true)));
			}
		} else if (page == MULTIPLE_GAMES_PAGE) {
			if (yesPressed) {
				audience.showDialog(createDialog(LIMIT_GAMES, setupBuilder)); // multiple games
			} else if (setupBuilder.getVirtualLobby()) {
				audience.showDialog(createDialog(FINISHED_PAGE, setupBuilder.maxConcurrentGames(1))); // single game
			} else {
				audience.showDialog(createDialog(WORLD_NAME_PAGE, setupBuilder.maxConcurrentGames(1))); // single game
			}
		} else if (page == LIMIT_GAMES) {

			int limits = 1;
			Float maxGames = response.getFloat("max_games");
			if (yesPressed && maxGames != null) {
				limits = (int)Math.floor(maxGames);
			}

			SetupPage nextPage = WORLD_NAME_PAGE;
			if (setupBuilder.getVirtualLobby()) {
				nextPage = FINISHED_PAGE;
			} else if (limits > 1) {
				nextPage = LOBBY_NAME_PAGE;
			}
			if (yesPressed) {
				setupBuilder = setupBuilder.maxConcurrentGames(limits);
			}
			audience.showDialog(createDialog(nextPage, setupBuilder));

		} else if (page == WORLD_NAME_PAGE || page == LOBBY_NAME_PAGE) {
			String name = response.getText("lobby_world");
			if (name != null) {
				setupBuilder.lobbyKey(name);
			}
			audience.showDialog(createDialog(FINISHED_PAGE, setupBuilder));
		} else if (page == FINISHED_PAGE) {
			manager.getGameConfig().set(BingoOptions.SETUP, setupBuilder.build());
			manager.setup();
			audience.closeDialog();
		}
	}
}
