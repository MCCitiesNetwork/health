package tr.zeltuv.democracy.disease.model.infection;

public record ContagionProximityCriteria(double spreadChancePercent, int radius) implements InfectionCriteria {
}
