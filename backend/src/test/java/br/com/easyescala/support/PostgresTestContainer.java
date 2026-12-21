package br.com.easyescala.support;

import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

public final class PostgresTestContainer {

    public static final String OWNER_USER = "easyescala_owner";
    public static final String OWNER_PASSWORD = "owner-test";
    public static final String APP_USER = "easyescala_app";
    public static final String APP_PASSWORD = "app-test";

    private static final PostgreSQLContainer CONTAINER = start();

    private PostgresTestContainer() {
    }

    public static PostgreSQLContainer instance() {
        return CONTAINER;
    }

    private static PostgreSQLContainer start() {
        var container = new PostgreSQLContainer("postgres:18")
                .withDatabaseName("easyescala")
                .withEnv("DB_OWNER_USER", OWNER_USER)
                .withEnv("DB_OWNER_PASSWORD", OWNER_PASSWORD)
                .withEnv("DB_APP_USER", APP_USER)
                .withEnv("DB_APP_PASSWORD", APP_PASSWORD)
                .withCopyFileToContainer(
                        MountableFile.forHostPath("../infra/postgres/init/01-roles.sh", 0755),
                        "/docker-entrypoint-initdb.d/01-roles.sh");
        container.start();
        return container;
    }
}
