package com.minecraftcitiesnetwork.health.database.sqlite;

import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.apache.ibatis.type.JdbcType;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.Database;
import com.minecraftcitiesnetwork.health.database.SqlSessionWrapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteBlockPositionMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqlitePlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqlitePlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqlitePlayerTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteSymptomMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteVaccinationRecordMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteVaccineMapper;

import javax.sql.DataSource;
import java.time.Instant;
import java.util.Properties;
import java.util.UUID;

public class SqliteDatabase implements Database {

    private static final String DRIVER_CLASS = "org.sqlite.JDBC";

    private final PooledDataSource dataSource;
    private final SqlSessionFactory sessionFactory;

    public SqliteDatabase(@NotNull String jdbcUrl) {
        Properties props = new Properties();
        props.setProperty("foreign_keys", "on");
        props.setProperty("journal_mode", "WAL");
        this.dataSource = new PooledDataSource(DRIVER_CLASS, jdbcUrl, props);
        this.dataSource.setDefaultAutoCommit(false);
        this.sessionFactory = buildSessionFactory(this.dataSource);
    }

    @NotNull
    private static SqlSessionFactory buildSessionFactory(@NotNull DataSource dataSource) {
        Environment environment = new Environment(
                "sqlite",
                new JdbcTransactionFactory(),
                dataSource
        );
        Configuration configuration = new Configuration(environment);
        configuration.getTypeHandlerRegistry().register(
                UUID.class,
                JdbcType.BLOB,
                UUIDAsBlobHandler.class
        );
        configuration.getTypeHandlerRegistry().register(
                Instant.class,
                InstantAsTextHandler.class
        );
        configuration.addMapper(SqliteBlockPositionMapper.class);
        configuration.addMapper(SqliteDiseaseMapper.class);
        configuration.addMapper(SqliteSymptomMapper.class);
        configuration.addMapper(SqliteTreatmentMapper.class);
        configuration.addMapper(SqliteVaccineMapper.class);
        configuration.addMapper(SqliteVaccinationRecordMapper.class);
        configuration.addMapper(SqlitePlayerDiseaseMapper.class);
        configuration.addMapper(SqlitePlayerTreatmentMapper.class);
        configuration.addMapper(SqlitePlayerBloodstreamMapper.class);
        return new SqlSessionFactoryBuilder().build(configuration);
    }

    @Override
    public @NotNull SqlSessionWrapper openSession() {
        return new SqliteSqlSession(this.sessionFactory.openSession());
    }

    @Override
    public @NotNull SqlSessionWrapper openSession(boolean autoCommit) {
        return new SqliteSqlSession(this.sessionFactory.openSession(autoCommit));
    }

    @Override
    public @NotNull SqlSessionWrapper openSession(@NotNull ExecutorType executorType, boolean autoCommit) {
        return new SqliteSqlSession(this.sessionFactory.openSession(executorType, autoCommit));
    }

    @Override
    public void close() {
        this.dataSource.forceCloseAll();
    }
}
