package com.minecraftcitiesnetwork.health.localization;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import javax.annotation.Nonnull;
import java.time.Duration;
import java.util.StringJoiner;

/**
 * Renders a {@link Duration} for display, e.g. {@code "2 hours 30 minutes"}. Zero units are
 * omitted, and durations under a second fall back to milliseconds. Unit names come from the
 * {@code duration.*} keys in {@code messages.yml}.
 */
public final class DurationFormatter {

    private DurationFormatter() {
    }

    @Nonnull
    public static String format(@Nonnull MessageContainer messageContainer, @Nonnull Duration duration) {
        if (duration.isZero() || duration.isNegative()) {
            return messageContainer.plaintextMessageFor("duration.zero");
        }
        StringJoiner joiner = new StringJoiner(" ");
        append(joiner, messageContainer, duration.toDays(), "day");
        append(joiner, messageContainer, duration.toHoursPart(), "hour");
        append(joiner, messageContainer, duration.toMinutesPart(), "minute");
        append(joiner, messageContainer, duration.toSecondsPart(), "second");
        if (joiner.length() == 0) {
            append(joiner, messageContainer, duration.toMillisPart(), "millisecond");
        }
        return joiner.toString();
    }

    private static void append(
            @Nonnull StringJoiner joiner,
            @Nonnull MessageContainer messageContainer,
            long amount,
            @Nonnull String unitName
    ) {
        if (amount == 0) {
            return;
        }
        String key = "duration." + unitName + (amount == 1 ? "-one" : "-other");
        joiner.add(messageContainer.plaintextTemplate(key,
                Placeholder.unparsed("amount", Long.toString(amount))));
    }
}
