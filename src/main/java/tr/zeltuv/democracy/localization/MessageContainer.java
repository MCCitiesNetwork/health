package tr.zeltuv.democracy.localization;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MessageContainer {

    private final Map<String, Component> messages = new ConcurrentHashMap<>();
    /** Raw MiniMessage source for scalar keys (for runtime {@code MiniMessage.deserialize} with {@link net.kyori.adventure.text.minimessage.tag.resolver.TagResolver}s). */
    private final Map<String, String> rawMiniMessages = new ConcurrentHashMap<>();

    public String plaintextMessageFor(@Nonnull String key) {
        return PlainTextComponentSerializer.plainText().serialize(messageFor(key));
    }

    public String prefixedPlaintextMessageFor(@Nonnull String key) {
        return plaintextMessageFor("prefix") + " " + plaintextMessageFor(key);
    }

    public Component prefix() {
        return this.messages.getOrDefault("prefix", Component.empty());
    }

    @Nonnull
    public Component messageFor(@Nonnull String key) {
        return this.messages.getOrDefault(key, Component.text(key));
    }

    @Nonnull
    public Component prefixedMessageFor(@Nonnull String key) {
        return prefix().appendSpace().append(messageFor(key));
    }

    /** {@link #prefix()}, a space, then {@link #template(String, TagResolver[])}. */
    @Nonnull
    public Component prefixedTemplate(@Nonnull String key, @Nonnull TagResolver... resolvers) {
        return prefix().appendSpace().append(template(key, resolvers));
    }

    @Nonnull
    public String miniMessageFormattedFor(@Nonnull String key) {
        return MiniMessage.miniMessage().serialize(messageFor(key));
    }

    public void setMessage(@Nonnull String key, @Nonnull Component message) {
        this.messages.put(key, message);
    }

    public void clear() {
        this.messages.clear();
        this.rawMiniMessages.clear();
    }

    /**
     * Raw MiniMessage string as loaded from config (for templates using {@code <hover>}, {@code Placeholder}, etc.).
     *
     * @return {@code null} if this key was not a scalar MiniMessage string (e.g. list-only node)
     */
    @Nullable
    public String rawMiniMessageFor(@Nonnull String key) {
        return this.rawMiniMessages.get(key);
    }

    /**
     * Deserialize raw MiniMessage for {@code key} with Kyori {@link net.kyori.adventure.text.minimessage.tag.resolver.Placeholder} tags
     * ({@code <name>}, etc.). Prefer over {@link #messageFor} when the string contains dynamic placeholders.
     */
    @Nonnull
    public Component template(@Nonnull String key, @Nonnull TagResolver... resolvers) {
        String raw = rawMiniMessageFor(key);
        if (raw == null || raw.isEmpty()) {
            return Component.text(key);
        }
        if (resolvers.length == 0) {
            return MiniMessage.miniMessage().deserialize(raw);
        }
        return MiniMessage.miniMessage().deserialize(raw, TagResolver.resolver(resolvers));
    }

    public void load(@Nonnull ConfigurationNode root) throws ConfigurateException {
        Map<String, Component> temp = new HashMap<>();
        Map<String, String> rawTemp = new HashMap<>();
        loadInto("", root, temp, rawTemp);
        this.messages.clear();
        this.rawMiniMessages.clear();
        this.messages.putAll(temp);
        this.rawMiniMessages.putAll(rawTemp);
    }

    public void save(@Nonnull ConfigurationNode root) throws ConfigurateException {
        for (Map.Entry<String, Component> entry : this.messages.entrySet()) {
            root.node((Object[]) entry.getKey().split("\\.")).set(entry.getValue());
        }
    }

    private void loadInto(String path,
                          ConfigurationNode root,
                          Map<String, Component> temp,
                          Map<String, String> rawTemp) throws ConfigurateException {
        if (!root.empty()) {
            if (root.isList()) {
                List<String> strings = root.getList(String.class, Collections.emptyList());
                TextComponent.Builder builder = Component.text();
                var iterator = strings.iterator();
                while (iterator.hasNext()) {
                    String line = iterator.next().trim();
                    if (line.isEmpty()) {
                        continue;
                    }
                    builder.append(MiniMessage.miniMessage().deserialize(line));
                    if (iterator.hasNext()) {
                        builder.appendNewline();
                    }
                }
                temp.put(path, builder.build());
            } else {
                String raw = root.getString();
                if (raw != null) {
                    String trimmed = raw.trim();
                    rawTemp.put(path, trimmed);
                    Component component = MiniMessage.miniMessage().deserialize(trimmed);
                    temp.put(path, component);
                }
            }
        }
        for (Map.Entry<Object, ? extends ConfigurationNode> entry : root.childrenMap().entrySet()) {
            String key = entry.getKey().toString();
            ConfigurationNode node = entry.getValue();
            String newPath = path.isEmpty() ? key : path + "." + key;
            loadInto(newPath, node, temp, rawTemp);
        }
    }

}
