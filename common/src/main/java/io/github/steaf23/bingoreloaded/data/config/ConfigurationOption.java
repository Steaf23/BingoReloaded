package io.github.steaf23.bingoreloaded.data.config;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.github.steaf23.bingoreloaded.lib.data.core.DataStorage;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//TODO: implement DataStorageSerializer so options can convert from and to datastorage.
public abstract class ConfigurationOption<Data>
{
    public enum EditUpdateTime {
        IMMEDIATE,
        AFTER_GAME,
        AFTER_SERVER_RESTART,
        AFTER_SESSION,
        IMPOSSIBLE,
    }

    public static class StringList extends ArrayList<String>
    {
        public StringList(List<String> in)
        {
            this.addAll(in.stream().filter(s -> s != null && !s.isBlank()).toList());
        }
    }

    private final @NotNull String configName;
    private EditUpdateTime editUpdate = EditUpdateTime.IMMEDIATE;
    private boolean locked = false;

    public ConfigurationOption(@NotNull String configName) {
        this.configName = configName;
    }

    public abstract Optional<Data> fromArgument(CommandContext<?> context, String name);

    public abstract void toDataStorage(DataStorage storage, @NotNull Data value);

    public abstract ArgumentType<?> argumentType();

    public @NotNull String getConfigName() {
        return configName;
    }

    public EditUpdateTime getEditUpdateTime() {
        return editUpdate;
    }

    public ConfigurationOption<Data> withEditUpdate(EditUpdateTime editUpdate) {
        this.editUpdate = editUpdate;
        return this;
    }

    public ConfigurationOption<Data> lock() {
        locked = true;
        return this;
    }

    public boolean canBeEdited() {
        return getEditUpdateTime() != EditUpdateTime.IMPOSSIBLE && !isLocked();
    }

    public boolean isLocked() {
        return locked;
    }

    @Override
    public String toString() {
        return configName;
    }
}
