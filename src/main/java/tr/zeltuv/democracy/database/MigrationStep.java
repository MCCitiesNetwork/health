package tr.zeltuv.democracy.database;

public record MigrationStep(int version, String description, String resourcePath) {

}
