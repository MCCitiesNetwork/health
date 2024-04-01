package tr.zeltuv.democracy.utils;

import org.bukkit.Sound;

import javax.annotation.Nonnull;

public record SoundData(@Nonnull Sound sound, int yaw, int pitch, int delay) {
}
