package io.github.steaf23.bingoreloaded.lib.api;

import io.github.steaf23.bingoreloaded.lib.api.item.ItemType;
import io.github.steaf23.bingoreloaded.lib.api.item.StackHandle;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import net.kyori.adventure.key.Key;

import java.util.Collection;
import java.util.Optional;

public interface WorldHandle {

	Key key();
	Collection<? extends PlayerHandle> players();
	GlobalPosition spawnPoint();
	DimensionType dimensionType();

	void spawnEntity(EntityType type, GlobalPosition pos);

	void setStorming(boolean storm);
	void setTimeOfDay(long time);
	boolean isOceanBiome(GlobalPosition pos);
	boolean isRiverBiome(GlobalPosition pos);

	ItemType typeAtPos(GlobalPosition pos);
	void setTypeAtPos(GlobalPosition pos, ItemType type);
	GlobalPosition highestBlockAt(GlobalPosition pos);

	default GlobalPosition highestBlockAt(int x, int z) {
		GlobalPosition pos = new GlobalPosition(this, x, 0.0D, z);
		return highestBlockAt(pos);
	}

	void dropItem(StackHandle item, GlobalPosition location);

	Optional<GlobalPosition> getSavedPosition(Key nameKey);
	void savePosition(Key nameKey, GlobalPosition pos);
	void removeSavedPosition(Key nameKey);
}
