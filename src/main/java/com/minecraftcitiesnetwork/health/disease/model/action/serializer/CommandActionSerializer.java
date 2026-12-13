package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.action.CommandAction;

import java.lang.reflect.Type;
import java.util.List;

public class CommandActionSerializer extends ReadOnlySerializer<CommandAction> {

    private static final String KEY_COMMANDS = "commands";

    @Override
    public CommandAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
        List<String> commands = node.node(KEY_COMMANDS).getList(String.class);
        if (commands == null || commands.isEmpty()) {
            throw new SerializationException("Commands is empty!");
        }
        int interval = ActionSerializer.getInterval(node);
        return new CommandAction(interval, commands);
    }
}
