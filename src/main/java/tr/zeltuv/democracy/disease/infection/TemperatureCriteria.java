package tr.zeltuv.democracy.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.model.infection.TemperatureCriteriaData;
import tr.zeltuv.democracy.utils.ComparisonOperator;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.text.NumberFormat;

public class TemperatureCriteria implements InfectionCriteria {

    private static final NumberFormat TEMPERATURE_FORMAT = new DecimalFormat("##.##");

    private final TemperatureCriteriaData data;
    private final TextReplacementConfig replacements;

    public TemperatureCriteria(@Nonnull TemperatureCriteriaData data) {
        this.data = data;
        this.replacements = replacementsFor(data);
    }

    private static TextReplacementConfig replacementsFor(@Nonnull TemperatureCriteriaData data) {
        ComparisonOperator operator = data.comparisonOperator();
        String temp = TEMPERATURE_FORMAT.format(data.temperature());
        return TextReplacementConfig.builder()
                .matchLiteral("%operator%").replacement(operator.operator())
                .matchLiteral("%temp%").replacement(temp)
                .build();
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        double statedTemp = this.data.temperature();
        double actualTemp = subject.getTemperature();
        ComparisonOperator operator = this.data.comparisonOperator();
        return switch (operator) {
            case EQUAL -> actualTemp == statedTemp;
            case LESS_THAN -> actualTemp < statedTemp;
            case GREATER_THAN -> actualTemp > statedTemp;
            case LESS_THAN_OR_EQUAL -> actualTemp <= statedTemp;
            case GREATER_THAN_OR_EQUAL -> actualTemp >= statedTemp;
        };
    }

    @NotNull
    @Override
    public Component buildInfectionMessage() {
        return Configuration.message("temperature-method-info", false).replaceText(this.replacements);
    }
}
