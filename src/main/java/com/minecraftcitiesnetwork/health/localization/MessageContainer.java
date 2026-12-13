package com.minecraftcitiesnetwork.health.localization;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class MessageContainer {

    private final Map<String, Component> messages = new ConcurrentHashMap<>();
    /** Raw MiniMessage source for scalar keys (for runtime {@code MiniMessage.deserialize} with {@link net.kyori.adventure.text.minimessage.tag.resolver.TagResolver}s). */
    private final Map<String, String> rawMiniMessages = new ConcurrentHashMap<>();

    public String plaintextMessageFor(@NotNull String key) {
        return PlainTextComponentSerializer.plainText().serialize(messageFor(key));
    }

    public String prefixedPlaintextMessageFor(@NotNull String key) {
        return plaintextMessageFor("prefix") + " " + plaintextMessageFor(key);
    }

    public Component prefix() {
        return this.messages.getOrDefault("prefix", Component.empty());
    }

    /** Whether {@code key} is present, as opposed to present with an empty value. */
    public boolean has(@NotNull String key) {
        return this.messages.containsKey(key);
    }

    /** Every loaded key, in no particular order. */
    @NotNull
    public Set<String> keys() {
        return Collections.unmodifiableSet(this.messages.keySet());
    }

    @NotNull
    public Component messageFor(@NotNull String key) {
        return this.messages.getOrDefault(key, Component.text(key));
    }

    @NotNull
    public Component prefixedMessageFor(@NotNull String key) {
        return prefix().appendSpace().append(messageFor(key));
    }

    /** {@link #prefix()}, a space, then {@link #template(String, TagResolver[])}. */
    @NotNull
    public Component prefixedTemplate(@NotNull String key, @NotNull TagResolver... resolvers) {
        return prefix().appendSpace().append(template(key, resolvers));
    }

    @NotNull
    public String miniMessageFormattedFor(@NotNull String key) {
        return MiniMessage.miniMessage().serialize(messageFor(key));
    }

    public void setMessage(@NotNull String key, @NotNull Component message) {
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
    public String rawMiniMessageFor(@NotNull String key) {
        return this.rawMiniMessages.get(key);
    }

    /**
     * Deserialize raw MiniMessage for {@code key} with Kyori {@link net.kyori.adventure.text.minimessage.tag.resolver.Placeholder} tags
     * ({@code <name>}, etc.). Prefer over {@link #messageFor} when the string contains dynamic placeholders.
     */
    @NotNull
    public Component template(@NotNull String key, @NotNull TagResolver... resolvers) {
        String raw = rawMiniMessageFor(key);
        if (raw == null) {
            return messageFor(key);
        }
        if (resolvers.length == 0) {
            return MiniMessage.miniMessage().deserialize(raw);
        }
        return MiniMessage.miniMessage().deserialize(raw, TagResolver.resolver(resolvers));
    }

    /** {@link #template} rendered down to plain text, for surfaces that cannot carry formatting. */
    @NotNull
    public String plaintextTemplate(@NotNull String key, @NotNull TagResolver... resolvers) {
        return PlainTextComponentSerializer.plainText().serialize(template(key, resolvers));
    }

    public void load(@NotNull MessageDefinitions definitions) {
        this.messages.clear();
        this.rawMiniMessages.clear();
        this.messages.putAll(definitions.resolvedComponents());
        this.rawMiniMessages.putAll(definitions.rawMiniMessageSources());
    }
}
