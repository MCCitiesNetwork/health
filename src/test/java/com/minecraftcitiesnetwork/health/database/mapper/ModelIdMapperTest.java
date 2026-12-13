package com.minecraftcitiesnetwork.health.database.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import com.minecraftcitiesnetwork.health.database.SqlSessionWrapper;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

class ModelIdMapperTest extends AbstractMapperTest {

    @TempDir
    static Path sharedDir;

    @BeforeAll
    static void init() throws SQLException {
        prepareDatabase(sharedDir);
    }

    static Stream<Named<Function<SqlSessionWrapper, ModelIdMapper>>> mappers() {
        return Stream.of(
                Named.of("disease", SqlSessionWrapper::diseaseMapper),
                Named.of("symptom", SqlSessionWrapper::symptomMapper),
                Named.of("treatment", SqlSessionWrapper::treatmentMapper),
                Named.of("vaccine", SqlSessionWrapper::vaccineMapper));
    }

    @ParameterizedTest
    @MethodSource("mappers")
    void insertedIdsAreReadBackUntilDeleted(Function<SqlSessionWrapper, ModelIdMapper> mapper) {
        Assertions.assertEquals(List.of(), inSessionReturning(session -> mapper.apply(session).selectAllIds()));

        inSession(session -> {
            mapper.apply(session).insert("one");
            mapper.apply(session).insert("two");
        });
        Assertions.assertEquals(Set.of("one", "two"),
                Set.copyOf(inSessionReturning(session -> mapper.apply(session).selectAllIds())));

        inSession(session -> mapper.apply(session).deleteById("one"));
        Assertions.assertEquals(List.of("two"), inSessionReturning(session -> mapper.apply(session).selectAllIds()));
    }
}
