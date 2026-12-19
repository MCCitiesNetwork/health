package com.minecraftcitiesnetwork.health.localization;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import com.minecraftcitiesnetwork.health.configuration.BundledFiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Guards the bundled {@code messages.yml}. A key renamed or removed there fails silently at
 * runtime, rendering as its own key name, so these assertions make it a build failure instead.
 */
class BundledMessagesTest {

    private static final Path SOURCE_ROOT = Path.of("src", "main", "java");

    /** A dotted lowercase literal, which is the shape every message key has. */
    private static final Pattern KEY_LITERAL = Pattern.compile("\"([a-z][a-z0-9-]*(?:\\.[a-z0-9_-]+)+)\"");

    /**
     * Keys the source cannot be scanned for because they are assembled at runtime — currently only
     * {@link DurationFormatter}, which builds {@code duration.<unit>-<one|other>} from five units.
     */
    private static final List<String> CONCATENATED_KEYS = List.of(
            "duration.zero",
            "duration.day-one", "duration.day-other",
            "duration.hour-one", "duration.hour-other",
            "duration.minute-one", "duration.minute-other",
            "duration.second-one", "duration.second-other",
            "duration.millisecond-one", "duration.millisecond-other");

    /** Names paths in configuration.yml, some under a section messages.yml also has. Sends no messages. */
    private static final String SETTINGS_SOURCE = "PluginConfiguration.java";

    @TempDir
    private static Path folder;

    private static MessageContainer messages;
    private static Set<String> namespaces;

    @BeforeAll
    static void loadBundledMessages() throws IOException {
        messages = load("");
        namespaces = new TreeSet<>();
        for (String key : messages.keys()) {
            int dot = key.indexOf('.');
            namespaces.add(dot < 0 ? key : key.substring(0, dot));
        }
    }

    /** Loads an operator's file with this content, as the plugin does. */
    private static MessageContainer load(String yaml) throws IOException {
        Files.writeString(folder.resolve("messages.yml"), yaml);
        MessageContainer container = new MessageContainer();
        container.load(MessagesYamlLoader.load(new BundledFiles(folder, Logger.getLogger("test"))
                .read("messages.yml", Set.of(), TypeSerializerCollection.defaults())));
        return container;
    }

    /**
     * Every message key written in the plugin source, found by scanning for dotted literals that
     * start with one of {@code messages.yml}'s own top-level sections. Derived rather than listed
     * so it cannot fall behind the code.
     */
    private static Set<String> keysUsedInSource() throws IOException {
        Set<String> found = new TreeSet<>();
        try (Stream<Path> files = Files.walk(SOURCE_ROOT)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                if (file.endsWith(SETTINGS_SOURCE)) {
                    continue;
                }
                Matcher matcher = KEY_LITERAL.matcher(Files.readString(file));
                while (matcher.find()) {
                    String literal = matcher.group(1);
                    if (literal.endsWith(".yml")) {
                        continue;
                    }
                    if (namespaces.contains(literal.substring(0, literal.indexOf('.')))) {
                        found.add(literal);
                    }
                }
            }
        }
        return found;
    }

    @Test
    void definesEveryKeyTheSourceLooksUp() throws IOException {
        Set<String> used = keysUsedInSource();
        Assertions.assertFalse(used.isEmpty(), "key scan found nothing — the scan itself is broken");
        List<String> missing = Stream.concat(used.stream(), CONCATENATED_KEYS.stream())
                .filter(key -> !messages.keys().contains(key))
                .sorted()
                .toList();
        Assertions.assertTrue(missing.isEmpty(), "messages.yml is missing keys used by code: " + missing);
    }

    @Test
    void noMessageRendersAsItsOwnKeyName() throws IOException {
        for (String key : keysUsedInSource()) {
            Assertions.assertNotEquals(key, messages.plaintextMessageFor(key),
                    "message '" + key + "' resolved to its own key name");
        }
    }

    @Test
    void noMessageLeaksAnUnparsedPrefixTag() {
        // The sending code prepends the prefix, and the loader strips any <prefix> an operator's
        // file still carries, so none should survive into a loaded message.
        for (String key : messages.keys()) {
            String raw = messages.rawMiniMessageFor(key);
            Assertions.assertFalse(raw != null && raw.contains("<prefix>"),
                    "message '" + key + "' still carries <prefix>; the plugin prepends it");
        }
    }

    @Test
    void durationUnitsComeFromTheMessageFile() {
        Assertions.assertEquals("1 day", DurationFormatter.format(messages, Duration.ofDays(1)));
        Assertions.assertEquals("7 days", DurationFormatter.format(messages, Duration.ofDays(7)));
        Assertions.assertEquals("2 hours 30 minutes",
                DurationFormatter.format(messages, Duration.ofMinutes(150)));
        Assertions.assertEquals("1 day 4 seconds",
                DurationFormatter.format(messages, Duration.ofDays(1).plusSeconds(4)));
        Assertions.assertEquals("500 milliseconds",
                DurationFormatter.format(messages, Duration.ofMillis(500)));
        Assertions.assertEquals("0 seconds", DurationFormatter.format(messages, Duration.ZERO));
        Assertions.assertEquals("0 seconds", DurationFormatter.format(messages, Duration.ofSeconds(-5)));
    }

    @Test
    void blankMessageRendersEmptyRatherThanItsKeyName() throws IOException {
        // Setting a key to "" is how an operator switches a message off, so it has to survive
        // loading as a present-but-empty key rather than an absent one.
        MessageContainer container = load("sample:\n  blank: \"\"\n");

        Assertions.assertTrue(container.keys().contains("sample.blank"));
        Assertions.assertEquals("", container.plaintextTemplate("sample.blank"));
    }

    @Test
    void legacyPrefixTagIsStrippedFromOperatorFiles() throws IOException {
        // Every pre-4.1 messages.yml writes <prefix> into its messages; the prefix is now prepended
        // by the sending code, so the tag has to be dropped rather than shown literally.
        MessageContainer container = load("sample:\n  line: \"<prefix> <grey>Reloaded.\"\n");

        Assertions.assertEquals("Reloaded.", container.plaintextMessageFor("sample.line"));
    }

    @Test
    void operatorFileOverridesBundledDefaultsPerKey() throws IOException {
        MessageContainer container = load("reload:\n  complete: \"done\"\n");

        Assertions.assertEquals("done", container.plaintextMessageFor("reload.complete"));
        Assertions.assertEquals(messages.plaintextMessageFor("reload.commencing"),
                container.plaintextMessageFor("reload.commencing"));
    }

    @Test
    void aKeyWithNoValueTakesTheBundledMessage() throws IOException {
        MessageContainer container = load("reload:\n  complete:\n");

        Assertions.assertEquals(messages.plaintextMessageFor("reload.complete"),
                container.plaintextMessageFor("reload.complete"));
    }
}
