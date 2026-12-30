package io.github.steaf23.bingoreloaded.lib.api;

import io.github.steaf23.bingoreloaded.lib.api.item.ItemType;
import io.github.steaf23.bingoreloaded.lib.api.item.ItemTypePaper;
import io.github.steaf23.bingoreloaded.lib.api.item.StackHandle;
import io.github.steaf23.bingoreloaded.lib.api.item.StackHandlePaper;
import io.github.steaf23.bingoreloaded.lib.api.platform.PlatformServer;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.util.DebugLogger;
import io.papermc.paper.persistence.PersistentDataKey;
import net.kyori.adventure.key.Key;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.persistence.PersistentDataType;

import java.util.Collection;
import java.util.Optional;

public class WorldHandlePaper implements WorldHandle {

	private final World world;
	private final PlatformServer server;

	public WorldHandlePaper(PlatformServer server, World world) {
		this.world = world;
		this.server = server;
	}

	@Override
	public Key key() {
		return world.key();
	}

	@Override
	public Collection<? extends PlayerHandle> players() {
		return world.getPlayers().stream().map(p -> new PlayerHandlePaper(server, p)).toList();
	}

	@Override
	public GlobalPosition spawnPoint() {
		DebugLogger.addLog("Spawn point of " + key() + ": " + world.getSpawnLocation());
		return PaperApiHelper.worldPosFromLocation(world.getSpawnLocation());
	}

	@Override
	public DimensionType dimensionType() {
		return switch (world.getEnvironment()) {
			case NETHER -> DimensionType.NETHER;
			case THE_END -> DimensionType.THE_END;
			default -> DimensionType.OVERWORLD;
		};
	}

	@Override
	public void spawnEntity(EntityType type, GlobalPosition pos) {
		world.spawnEntity(PaperApiHelper.locationFromWorldPos(this, pos), ((EntityTypePaper)type).handle());
	}

	@Override
	public void setStorming(boolean storm) {
		world.setStorm(storm);
	}

	@Override
	public void setTimeOfDay(long time) {
		world.setTime(time);
	}

	@Override
	public boolean isOceanBiome(GlobalPosition pos) {
		Biome biome = world.getBiome(PaperApiHelper.locationFromWorldPos(this, pos));
		return biome == Biome.DEEP_COLD_OCEAN ||
				biome == Biome.DEEP_LUKEWARM_OCEAN ||
				biome == Biome.DEEP_FROZEN_OCEAN ||
				biome == Biome.DEEP_OCEAN ||
				biome == Biome.COLD_OCEAN ||
				biome == Biome.FROZEN_OCEAN ||
				biome == Biome.LUKEWARM_OCEAN ||
				biome == Biome.OCEAN ||
				biome == Biome.WARM_OCEAN;
	}

	@Override
	public boolean isRiverBiome(GlobalPosition pos) {
		Biome biome = world.getBiome(PaperApiHelper.locationFromWorldPos(this, pos));
		return biome == Biome.RIVER ||
				biome == Biome.FROZEN_RIVER;
	}

	@Override
	public ItemType typeAtPos(GlobalPosition pos) {
		return ItemType.of(world.getType(pos.blockX(), pos.blockY(), pos.blockZ()).key());
	}

	@Override
	public void setTypeAtPos(GlobalPosition pos, ItemType type) {
		world.setType(PaperApiHelper.locationFromWorldPos(this, pos), ((ItemTypePaper)type).handle());
	}

	@Override
	public GlobalPosition highestBlockAt(GlobalPosition pos) {
		return PaperApiHelper.worldPosFromLocation(world.getHighestBlockAt(pos.blockX(), pos.blockZ()).getLocation());
	}

	@Override
	public void dropItem(StackHandle item, GlobalPosition location) {
		world.dropItem(PaperApiHelper.locationFromWorldPos(this, location), ((StackHandlePaper)item).handle());
	}

	@SuppressWarnings("PatternValidation")
	@Override
	public Optional<GlobalPosition> getSavedPosition(Key nameKey) {
		var container = world.getPersistentDataContainer().get(PersistentDataKey.of(nameKey, PersistentDataType.TAG_CONTAINER));
		if (container == null) {
			return Optional.empty();
		}
		Double x = container.get(PersistentDataKey.of(Key.key("x"), PersistentDataType.DOUBLE));
		Double y = container.get(PersistentDataKey.of(Key.key("y"), PersistentDataType.DOUBLE));
		Double z = container.get(PersistentDataKey.of(Key.key("z"), PersistentDataType.DOUBLE));
		String dimension = container.get(PersistentDataKey.of(Key.key("dimension"), PersistentDataType.STRING));
		Double pitch = container.get(PersistentDataKey.of(Key.key("pitch"), PersistentDataType.DOUBLE));
		Double yaw = container.get(PersistentDataKey.of(Key.key("yaw"), PersistentDataType.DOUBLE));

		if (x == null || y == null || z == null || dimension == null || pitch == null || yaw == null) {
			return Optional.empty();
		}
		return Optional.of(new GlobalPosition(Key.key(dimension), x, y, z, pitch, yaw));
	}

	@Override
	public void savePosition(Key nameKey, GlobalPosition pos) {
		var container = world.getPersistentDataContainer().getAdapterContext().newPersistentDataContainer();
		container.set(PersistentDataKey.of(Key.key("x"), PersistentDataType.DOUBLE), pos.x());
		container.set(PersistentDataKey.of(Key.key("y"), PersistentDataType.DOUBLE), pos.y());
		container.set(PersistentDataKey.of(Key.key("z"), PersistentDataType.DOUBLE), pos.z());
		container.set(PersistentDataKey.of(Key.key("dimension"), PersistentDataType.STRING), pos.dimension().asString());
		container.set(PersistentDataKey.of(Key.key("pitch"), PersistentDataType.DOUBLE), pos.pitch());
		container.set(PersistentDataKey.of(Key.key("yaw"), PersistentDataType.DOUBLE), pos.yaw());
		world.getPersistentDataContainer().set(PersistentDataKey.of(nameKey, PersistentDataType.TAG_CONTAINER), container);
	}

	@Override
	public void removeSavedPosition(Key nameKey) {
		world.getPersistentDataContainer().remove(PersistentDataKey.of(nameKey, PersistentDataType.TAG_CONTAINER));
	}

	public World handle() {
		return world;
	}
}
