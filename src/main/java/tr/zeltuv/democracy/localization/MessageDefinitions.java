package tr.zeltuv.democracy.localization;

import net.kyori.adventure.text.Component;

import java.util.Map;

/**
 * Flattened message data loaded from {@code messages.yml} (dotted keys → values).
 */
public record MessageDefinitions(
        Map<String, Component> resolvedComponents,
        Map<String, String> rawMiniMessageSources
) {
}
