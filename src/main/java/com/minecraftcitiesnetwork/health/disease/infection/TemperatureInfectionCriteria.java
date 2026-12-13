package com.minecraftcitiesnetwork.health.disease.infection;

import com.minecraftcitiesnetwork.health.utils.Utils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.TemperatureData;
import com.minecraftcitiesnetwork.health.utils.model.ComparisonOperator;


public class TemperatureInfectionCriteria implements InfectionCriteria {

    private final TemperatureData data;
    private final String operatorText;
    private final String tempText;

    public TemperatureInfectionCriteria(@NotNull TemperatureData data) {
        this.data = data;
        this.operatorText = data.comparisonOperator().operator();
        this.tempText = Utils.format(data.temperature());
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
    public Component buildInfectionMessage(@NotNull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.temperature",
                Placeholder.unparsed("operator", this.operatorText),
                Placeholder.unparsed("temp", this.tempText));
    }
}
