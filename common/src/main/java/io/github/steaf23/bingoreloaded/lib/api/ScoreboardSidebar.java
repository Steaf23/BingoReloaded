package io.github.steaf23.bingoreloaded.lib.api;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface ScoreboardSidebar {

	default void clearText() {
		for (int i = 0; i < 15; i++) {
			setText(i, null);
		}
	}

	void setTitle(Component text);

	void setText(int lineNumber, @Nullable Component text);

	void applyToPlayer(UUID playerId);

	void removeFromPlayer(UUID playerId);

}
