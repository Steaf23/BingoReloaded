package io.github.steaf23.bingoreloaded.player;

import io.github.steaf23.bingoreloaded.cards.TaskCard;
import io.github.steaf23.bingoreloaded.gameloop.BingoSession;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.player.team.BingoTeam;
import io.github.steaf23.bingoreloaded.settings.PlayerKit;
import io.github.steaf23.bingoreloaded.tasks.data.ItemTask;
import net.kyori.adventure.audience.ForwardingAudience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

public interface BingoParticipant extends ForwardingAudience.Single {

	BingoSession getSession();

	Optional<BingoTeam> getTeam();

	void setTeam(@Nullable BingoTeam team);

	UUID getId();

	Optional<PlayerHandle> sessionPlayer();
	Optional<PlayerHandle> onlinePlayer();

	default boolean inSession() {
		return sessionPlayer().isPresent();
	}

	default boolean isOffline() {
		return onlinePlayer().isEmpty();
	}

	String getName();

	Component getDisplayName();

	void showDeathMatchTask(ItemTask task);

	void showCard(ItemTask deathMatchTask);

	boolean alwaysActive();

	default int getAmountOfTaskCompleted() {
		return getTeam().flatMap(BingoTeam::getCard)
				.map(taskCard -> taskCard.getCompleteCount(this))
				.orElse(0);
	}

	default Optional<TaskCard> getCard() {
		return getTeam().flatMap(BingoTeam::getCard);
	}

	void giveEffects(EnumSet<EffectOptionFlags> effects, int gracePeriod);

	void takeEffects(boolean force);

	void giveKit(PlayerKit kit);
}
