package io.github.steaf23.bingoreloaded.data.config;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.steaf23.bingoreloaded.lib.data.core.DataStorage;
import io.github.steaf23.bingoreloaded.lib.data.core.DataStorageSerializer;
import io.github.steaf23.bingoreloaded.lib.util.ConsoleMessenger;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public class NonEditableOption<Data> extends ConfigurationOption<Data> {

	private final DataStorageSerializer<Data> serializer;

	public NonEditableOption(String configName, DataStorageSerializer<Data> serializer) {
		super(configName);
		this.serializer = serializer;
		withEditUpdate(EditUpdateTime.IMPOSSIBLE);
	}

	@Override
	public ConfigurationOption<Data> withEditUpdate(EditUpdateTime editUpdate) {
		if (editUpdate != EditUpdateTime.IMPOSSIBLE) {
			ConsoleMessenger.bug("Cannot edit config option " + getConfigName(), NonSerializableOption.class);
			return this;
		}
		return super.withEditUpdate(editUpdate);
	}

	@Override
	public Optional<Data> fromArgument(CommandContext<?> context, String name) {
		return Optional.empty();
	}

	@Override
	public void toDataStorage(DataStorage storage, @NonNull Data value) {
		serializer.toDataStorage(storage.getStorage(getConfigName()), value);
	}

	@Override
	public ArgumentType<?> argumentType() {
		return null;
	}
}
