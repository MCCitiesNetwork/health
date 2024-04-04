package tr.zeltuv.democracy.utils.model;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

import javax.annotation.Nonnull;
import java.lang.reflect.Type;
import java.util.function.Function;
import java.util.function.Predicate;

public class ComponentSerializer extends ScalarSerializer<Component> {

    public static final ComponentSerializer MINI_MESSAGE = new ComponentSerializer(MiniMessage.miniMessage()::deserialize,
            MiniMessage.miniMessage()::serialize);

    public static final ComponentSerializer LEGACY_AMPERSAND = new ComponentSerializer(LegacyComponentSerializer.legacyAmpersand()::deserialize,
            LegacyComponentSerializer.legacyAmpersand()::serialize);


    private final Function<String, Component> deserializer;
    private final Function<Component, String> serializer;

    public ComponentSerializer(
            @Nonnull Function<String, Component> deserializer,
            @Nonnull Function<Component, String> serializer
    ) {
        super(Component.class);
        this.deserializer = deserializer;
        this.serializer = serializer;
    }

    @Override
    public Component deserialize(Type type, Object obj) throws SerializationException {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String s) {
            try {
                return this.deserializer.apply(s);
            } catch (Exception ex) {
                throw new SerializationException(ex);
            }
        }
        throw new SerializationException("Cannot deserialize type: " + obj.getClass());
    }

    @Override
    protected Object serialize(Component item, Predicate<Class<?>> typeSupported) {
        return this.serializer.apply(item);
    }

}
