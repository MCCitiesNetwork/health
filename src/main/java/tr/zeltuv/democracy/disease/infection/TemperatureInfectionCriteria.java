package tr.zeltuv.democracy.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.model.infection.TemperatureData;
import tr.zeltuv.democracy.utils.model.ComparisonOperator;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.text.NumberFormat;

public class TemperatureInfectionCriteria implements InfectionCriteria {

    private static final NumberFormat TEMPERATURE_FORMAT = new DecimalFormat("##.##");

    private final TemperatureData data;
    private final String operatorText;
    private final String tempText;

    public TemperatureInfectionCriteria(@Nonnull TemperatureData data) {
        this.data = data;
        this.operatorText = data.comparisonOperator().operator();
        this.tempText = TEMPERATURE_FORMAT.format(data.temperature());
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
    public Component buildInfectionMessage(@Nonnull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.temperature",
                Placeholder.unparsed("operator", this.operatorText),
                Placeholder.unparsed("temp", this.tempText));
    }
}
