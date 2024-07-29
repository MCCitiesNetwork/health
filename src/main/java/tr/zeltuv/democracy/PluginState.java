package tr.zeltuv.democracy;

import org.spongepowered.configurate.ConfigurationNode;

import javax.annotation.Nonnull;

record PluginState(@Nonnull Settings settings, @Nonnull ConfigurationNode messagesRoot) {
}
