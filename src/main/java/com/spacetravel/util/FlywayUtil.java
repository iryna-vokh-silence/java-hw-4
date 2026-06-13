package com.spacetravel.util;

import org.flywaydb.core.Flyway;

public class FlywayUtil {

    private static final String URL      = "jdbc:h2:file:./spacetravel_db;DB_CLOSE_DELAY=-1";
    private static final String USER     = "sa";
    private static final String PASSWORD = "";

    public static void migrate() {
        Flyway flyway = Flyway.configure()
                .dataSource(URL, USER, PASSWORD)
                .load();
        flyway.migrate();
    }
}
