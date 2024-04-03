package tr.zeltuv.democracy.utils;

import org.bukkit.Sound;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;

import javax.annotation.Nonnull;

@ConfigSerializable
public record SoundData(@Nonnull Sound sound, float yaw, float pitch, int intervalTicks) {
}
