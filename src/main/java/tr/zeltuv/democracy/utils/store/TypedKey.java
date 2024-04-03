package tr.zeltuv.democracy.utils.store;

import net.kyori.adventure.key.Key;

import javax.annotation.Nonnull;

public record TypedKey<T>(@Nonnull Class<T> type, @Nonnull Key key) {


}
