package com.minecraftcitiesnetwork.health.disease;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class TreatmentDamageAttribution {

    @SuppressWarnings("unchecked")
    private static final TypedKey<Map<String, UUID>> KEY_APPLICATORS =
            new TypedKey<>((Class<Map<String, UUID>>) (Class<?>) Map.class, Keys.create("treatment-damage-applicators"));

    private TreatmentDamageAttribution() {
        throw new IllegalStateException("Cannot instantiate static utility class");
    }

    public static void setApplicator(
            @NotNull OnlinePlayer target,
            @NotNull Treatment treatment,
            @NotNull OnlinePlayer applicator
    ) {
        if (!treatment.sideEffectDamageFromApplicator() || target.equals(applicator)) {
            return;
        }
        Map<String, UUID> applicators = target.keyValueStore()
                .getOrCreate(KEY_APPLICATORS, HashMap::new);
        applicators.put(treatment.id(), applicator.getPlayer().getUniqueId());
    }

    public static void clearApplicator(@NotNull OnlinePlayer target, @NotNull String treatmentId) {
        Optional<Map<String, UUID>> optional = target.keyValueStore().value(KEY_APPLICATORS);
        if (optional.isEmpty()) {
            return;
        }
        Map<String, UUID> applicators = optional.get();
        applicators.remove(treatmentId);
        if (applicators.isEmpty()) {
            target.keyValueStore().remove(KEY_APPLICATORS);
        }
    }

    public static void applyDamage(
            @NotNull OnlinePlayer victim,
            @NotNull SymptomHolder holder,
            double amount
    ) {
        Player player = victim.getPlayer();
        resolveDamageSource(victim, holder).ifPresentOrElse(
                source -> player.damage(amount, source),
                () -> player.damage(amount)
        );
    }

    public static boolean isInstantHarm(@NotNull PotionEffectType type) {
        return type.equals(PotionEffectType.INSTANT_DAMAGE);
    }

    public static double instantHarmAmount(int amplifier) {
        return 3.0D * (1 << amplifier);
    }

    public static boolean shouldApplyInstantHarmDirectly(@NotNull Player player) {
        return true;
    }

    @NotNull
    private static Optional<Player> resolveDamageSource(
            @NotNull OnlinePlayer victim,
            @NotNull SymptomHolder holder
    ) {
        if (!(holder instanceof Treatment treatment) || !treatment.sideEffectDamageFromApplicator()) {
            return Optional.empty();
        }
        Optional<Map<String, UUID>> optional = victim.keyValueStore().value(KEY_APPLICATORS);
        if (optional.isEmpty()) {
            return Optional.empty();
        }
        UUID applicatorId = optional.get().get(treatment.id());
        if (applicatorId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(Bukkit.getPlayer(applicatorId));
    }
}
