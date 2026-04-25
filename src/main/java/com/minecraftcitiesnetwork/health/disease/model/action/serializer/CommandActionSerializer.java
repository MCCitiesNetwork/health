package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.ActionType;
import com.minecraftcitiesnetwork.health.disease.model.action.CommandAction;

import java.lang.reflect.Type;
import java.util.List;

public class CommandActionSerializer implements TypeSerializer<CommandAction> {

    private static final String KEY_COMMANDS = "commands";

    @Override
    public CommandAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
        ActionSerializer.ensureActionType(ActionType.COMMAND, node);
        List<String> commands = node.node(KEY_COMMANDS).getList(String.class);
        if (commands == null || commands.isEmpty()) {
            throw new SerializationException("Commands is empty!");
        }
        int interval = ActionSerializer.getInterval(node);
        return new CommandAction(interval, commands);
    }

    @Override
    public void serialize(Type type, @Nullable CommandAction obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            ActionSerializer.clear(node);
            return;
        }
        ActionSerializer.serialize(obj, node);
        node.node(KEY_COMMANDS).setList(String.class, obj.getCommands());
    }
}
