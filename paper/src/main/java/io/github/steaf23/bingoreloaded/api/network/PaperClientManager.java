package io.github.steaf23.bingoreloaded.api.network;

import io.github.steaf23.bingoreloaded.BingoReloaded;
import io.github.steaf23.bingoreloaded.api.BingoClientManager;
import io.github.steaf23.bingoreloaded.cards.TaskCard;
import io.github.steaf23.bingoreloaded.data.BingoCardData;
import io.github.steaf23.bingoreloaded.data.TaskFormatData;
import io.github.steaf23.bingoreloaded.data.TaskTagData;
import io.github.steaf23.bingoreloaded.lib.api.PlayerHandlePaper;
import io.github.steaf23.bingoreloaded.lib.api.platform.PlatformServer;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.util.ConsoleMessenger;
import io.github.steaf23.bingoreloaded.player.BingoParticipant;
import io.github.steaf23.bingoreloaded.protocol.data.BingoCard;
import io.github.steaf23.bingoreloaded.protocol.data.BingoGamemode;
import io.github.steaf23.bingoreloaded.protocol.data.ClientSettings;
import io.github.steaf23.bingoreloaded.protocol.data.CreatorContext;
import io.github.steaf23.bingoreloaded.protocol.data.CreatorTaskSupplier;
import io.github.steaf23.bingoreloaded.protocol.data.DataVersion;
import io.github.steaf23.bingoreloaded.protocol.data.ServerSettings;
import io.github.steaf23.bingoreloaded.protocol.data.TaskSlot;
import io.github.steaf23.bingoreloaded.protocol.data.card.CustomList;
import io.github.steaf23.bingoreloaded.protocol.payload.BingoReloadedPayloads;
import io.github.steaf23.bingoreloaded.protocol.payload.PayloadDefinition;
import io.github.steaf23.bingoreloaded.tasks.GameTask;
import io.github.steaf23.bingoreloaded.util.BingoPlayerSender;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.Messenger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class PaperClientManager implements BingoClientManager {

	private final JavaPlugin plugin;
	private final Map<UUID, ClientSettings> connectedPlayers = new HashMap<>();

	//FIXME: find a way to clean up the map when a player cancels editing the list.
	private final Map<String, OnListEdited> editingLists = new HashMap<>();

	private final BingoReloaded bingo;

	public PaperClientManager(JavaPlugin plugin, BingoReloaded bingo) {
		this.plugin = plugin;
		this.bingo = bingo;

		Messenger messenger = plugin.getServer().getMessenger();
		messenger.registerIncomingPluginChannel(plugin, BingoReloadedPayloads.CLIENT_HELLO.key().asString(), (channel, player, buf) -> {
			if (!channel.equals(BingoReloadedPayloads.CLIENT_HELLO.key().asString())) return;

			ClientSettings clientSettings = decodePayload(player, BingoReloadedPayloads.CLIENT_HELLO, buf);
			if (connectedPlayers.containsKey(player.getUniqueId())) {
				// Just update settings
				connectedPlayers.put(player.getUniqueId(), clientSettings);
				// send ACK back to the client with version info
				sendMessage(player, BingoReloadedPayloads.SERVER_ACK, new ServerSettings(DataVersion.MY_VERSION));
				return;
			}

			connectedPlayers.put(player.getUniqueId(), clientSettings);
			ConsoleMessenger.log("Player " + player.getName() + " connected using the companion mod, data version: " + clientSettings.dataVersion());
			// send ACK back to the client with version info
			sendMessage(player, BingoReloadedPayloads.SERVER_ACK, new ServerSettings(DataVersion.MY_VERSION));

			PlayerHandle handle = new PlayerHandlePaper(bingo.getGameManager().getServer(), player);
			Optional<BingoParticipant> participant = bingo.getGameManager()
					.getSessionOfPlayer(handle)
					.flatMap(session -> session.teamManager.getPlayerAsParticipant(handle));
			if (participant.isEmpty()) {
				return;
			}

			bingo.getGameManager().getServer().taskScheduler().runTask(20, t -> {
				updateCard(handle, participant.get().getCard().orElse(null));
			});
		});

		messenger.registerIncomingPluginChannel(plugin, BingoReloadedPayloads.CLIENT_GET_CREATOR_LIST.key().asString(), (channel, player, buf) -> {
			if (!channel.equals(BingoReloadedPayloads.CLIENT_GET_CREATOR_LIST.key().asString())) return;

			String list = decodePayload(player, BingoReloadedPayloads.CLIENT_GET_CREATOR_LIST, buf);
			if (list.isBlank()) {
				return;
			}

			PlatformServer server = bingo.getGameManager().getServer();
			PlayerHandle playerHandle = new PlayerHandlePaper(bingo.getGameManager().getServer(), player);
			if (!BingoReloaded.isAdmin(playerHandle)) {
				BingoPlayerSender.sendMessage(Component.text("You do not have permission to edit tasks!").color(NamedTextColor.RED), playerHandle);
				return;
			}

			sendCreatorList(playerHandle, new BingoCardData().lists().getList(server, list));
		});

		messenger.registerIncomingPluginChannel(plugin, BingoReloadedPayloads.CLIENT_UPSERT_CREATOR_LIST.key().asString(), (channel, player, buf) -> {
			if (!channel.equals(BingoReloadedPayloads.CLIENT_UPSERT_CREATOR_LIST.key().asString())) return;

			CustomList list = decodePayload(player, BingoReloadedPayloads.CLIENT_UPSERT_CREATOR_LIST, buf);

			PlatformServer server = bingo.getGameManager().getServer();
			PlayerHandle playerHandle = new PlayerHandlePaper(bingo.getGameManager().getServer(), player);
			if (!BingoReloaded.isAdmin(playerHandle)) {
				BingoPlayerSender.sendMessage(Component.text("You do not have permission to edit tasks!").color(NamedTextColor.RED), playerHandle);
				return;
			}

			if (editingLists.containsKey(list.name())) {
				editingLists.get(list.name()).onListEdited(list);
			}

			editingLists.remove(list.name());
		});

		messenger.registerOutgoingPluginChannel(plugin, BingoReloadedPayloads.SERVER_ACK.key().asString());
		messenger.registerOutgoingPluginChannel(plugin, BingoReloadedPayloads.UPDATE_CARD.key().asString());
		messenger.registerOutgoingPluginChannel(plugin, BingoReloadedPayloads.UPDATE_HOTSWAP_CARD.key().toString());
		messenger.registerOutgoingPluginChannel(plugin, BingoReloadedPayloads.OPEN_CREATOR.key().toString());
		messenger.registerOutgoingPluginChannel(plugin, BingoReloadedPayloads.CREATOR_LIST.key().toString());
	}

	@Override
	public boolean playerHasClient(PlayerHandle player) {
		return connectedPlayers.containsKey(player.uniqueId());
	}

	@Override
	public boolean playerUsesClientCreator(PlayerHandle player) {
		if (!connectedPlayers.containsKey(player.uniqueId())) {
			return false;
		}

		return connectedPlayers.get(player.uniqueId()).useClientCreator();
	}

	@Override
	public void updateCard(PlayerHandle player, @Nullable TaskCard card) {
		if (!playerHasClient(player)) {
			return;
		}

		if (card == null) {
			sendMessage(((PlayerHandlePaper) player).handle(), BingoReloadedPayloads.UPDATE_CARD, Optional.empty());
		} else {
			sendMessage(((PlayerHandlePaper) player).handle(), BingoReloadedPayloads.UPDATE_CARD, Optional.of(new BingoCard(
					BingoGamemode.fromIdentifier(Key.key("bingoreloaded", "gamemode/" + card.getMode().configName()), false),
					card.size.size,
					card.getTasks().stream()
							.map(GameTask::asProtocolTask)
							.toList(), false)));
		}
	}

	@Override
	public void setDeathmatchTask(PlayerHandle player, @Nullable TaskCard card, @Nullable GameTask task) {
		if (!playerHasClient(player)) {
			return;
		}

		if (card == null || task == null) {
			sendMessage(((PlayerHandlePaper)player).handle(), BingoReloadedPayloads.UPDATE_CARD, Optional.empty());
		} else {
			sendMessage(((PlayerHandlePaper)player).handle(), BingoReloadedPayloads.UPDATE_CARD, Optional.of(new BingoCard(
					BingoGamemode.fromIdentifier(Key.key("bingoreloaded", "gamemode/" + card.getMode().configName()), false),
					card.size.size,
					List.of(task.asProtocolTask()), true)));
		}
	}

	@Override
	public void updateHotswapContext(PlayerHandle player, @NotNull List<TaskSlot> holders) {
		sendMessage(((PlayerHandlePaper)player).handle(), BingoReloadedPayloads.UPDATE_HOTSWAP_CARD, holders);
	}

	@Override
	public void playerLeavesServer(PlayerHandle player) {
		connectedPlayers.remove(player.uniqueId());
	}

	@Override
	public void editListTasks(PlayerHandle player, @NotNull CreatorTaskSupplier tasks, String listName, OnListEdited onListEdited) {
		editingLists.put(listName, onListEdited);

		BingoCardData cardData = new BingoCardData();

		Map<String, TaskTagData.TaskTag> original = cardData.tags().getAllTags();
		Map<String, TextColor> tags = new HashMap<>();
		for (String tag : original.keySet()) {
			tags.put(tag, original.get(tag).color());
		}

		CreatorContext context = new CreatorContext(tasks, TaskFormatData.fromDataAccessor(), List.of(), tags);
		sendMessage(((PlayerHandlePaper)player).handle(), BingoReloadedPayloads.OPEN_CREATOR, context);
		sendCreatorList(player, cardData.lists().getList(player.server(), listName));
	}

	@Override
	public void sendCreatorList(PlayerHandle player, CustomList list) {
		sendMessage(((PlayerHandlePaper)player).handle(), BingoReloadedPayloads.CREATOR_LIST, list);
	}

	private <Data> void sendMessage(Player player, PayloadDefinition<Data> definition, Data data) {
		ByteArrayOutputStream stream = new ByteArrayOutputStream();
		DataOutputStream outputStream = new DataOutputStream(stream);

		try {
			if (!connectedPlayers.containsKey(player.getUniqueId())) {
				return;
			}
			int clientVersion = connectedPlayers.get(player.getUniqueId()).dataVersion();
			definition.codec(clientVersion).encode(outputStream, data);
			byte[] bytes = stream.toByteArray();
			player.sendPluginMessage(plugin, definition.key().asString(), bytes);
		} catch (IOException e) {
			ConsoleMessenger.bug("Cannot encode payload of type " + definition.key().asString() + ": " + e.getMessage(), this);
		}
	}

	public <T> T decodePayload(Player player, PayloadDefinition<T> definition, byte[] buf) {
		try {
			int clientVersion = 0;
			if (connectedPlayers.containsKey(player.getUniqueId())) {
				clientVersion = connectedPlayers.get(player.getUniqueId()).dataVersion();
			}
			return definition.codec(clientVersion).decode(new DataInputStream(new ByteArrayInputStream(buf)));
		} catch (IOException e) {
			ConsoleMessenger.bug("Cannot decode payload of type " + definition.key().asString() + " , received buffer size: " + buf.length, this);
			throw new RuntimeException(e);
		}
	}
}
