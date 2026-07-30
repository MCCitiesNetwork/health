package com.minecraftcitiesnetwork.health.localization;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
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

    /** Whether {@code key} is present, as opposed to present with an empty value. */
    public boolean has(@Nonnull String key) {
        return this.messages.containsKey(key);
    }

    /** Every loaded key, in no particular order. */
    @Nonnull
    public Set<String> keys() {
        return Collections.unmodifiableSet(this.messages.keySet());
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
        if (raw == null) {
            return messageFor(key);
        }
        if (resolvers.length == 0) {
            return MiniMessage.miniMessage().deserialize(raw);
        }
        return MiniMessage.miniMessage().deserialize(raw, TagResolver.resolver(resolvers));
    }

    /** {@link #template} rendered down to plain text, for surfaces that cannot carry formatting. */
    @Nonnull
    public String plaintextTemplate(@Nonnull String key, @Nonnull TagResolver... resolvers) {
        return PlainTextComponentSerializer.plainText().serialize(template(key, resolvers));
    }

    public void load(@Nonnull MessageDefinitions definitions) {
        this.messages.clear();
        this.rawMiniMessages.clear();
        this.messages.putAll(definitions.resolvedComponents());
        this.rawMiniMessages.putAll(definitions.rawMiniMessageSources());
    }
}
