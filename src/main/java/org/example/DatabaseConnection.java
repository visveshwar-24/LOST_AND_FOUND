package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/lost_found_portal?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DEFAULT_USERNAME = "root";
    private static final String DEFAULT_PASSWORD = "2007@Visveshwar";

    public static String getUrl() {
        String env = System.getenv("DB_URL");
        if (env != null && !env.trim().isEmpty()) return cleanJdbcUrl(env.trim());

        String springEnv = System.getenv("SPRING_DATASOURCE_URL");
        if (springEnv != null && !springEnv.trim().isEmpty()) return cleanJdbcUrl(springEnv.trim());

        // Automatically detect Railway native MySQL environment variables
        if (System.getenv("MYSQLHOST") != null && !System.getenv("MYSQLHOST").trim().isEmpty()) {
            String host = System.getenv("MYSQLHOST").trim();
            String port = System.getenv("MYSQLPORT") != null ? System.getenv("MYSQLPORT").trim() : "3306";
            String db = System.getenv("MYSQLDATABASE") != null ? System.getenv("MYSQLDATABASE").trim() : "railway";
            return "jdbc:mysql://" + host + ":" + port + "/" + db + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
        }

        if (System.getenv("MYSQL_URL") != null && !System.getenv("MYSQL_URL").trim().isEmpty()) {
            return cleanJdbcUrl(System.getenv("MYSQL_URL").trim());
        }

        return DEFAULT_URL;
    }

    private static String cleanJdbcUrl(String url) {
        if (url.startsWith("mysql://")) {
            url = "jdbc:" + url;
        }
        if (!url.contains("createDatabaseIfNotExist")) {
            url += (url.contains("?") ? "&" : "?") + "createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
        }
        return url;
    }

    public static String getUsername() {
        String env = System.getenv("DB_USERNAME");
        if (env != null && !env.trim().isEmpty()) return env.trim();

        String springEnv = System.getenv("SPRING_DATASOURCE_USERNAME");
        if (springEnv != null && !springEnv.trim().isEmpty()) return springEnv.trim();

        if (System.getenv("MYSQLUSER") != null && !System.getenv("MYSQLUSER").trim().isEmpty()) {
            return System.getenv("MYSQLUSER").trim();
        }

        return DEFAULT_USERNAME;
    }

    public static String getPassword() {
        String env = System.getenv("DB_PASSWORD");
        if (env != null && !env.trim().isEmpty()) return env.trim();

        String springEnv = System.getenv("SPRING_DATASOURCE_PASSWORD");
        if (springEnv != null && !springEnv.trim().isEmpty()) return springEnv.trim();

        if (System.getenv("MYSQLPASSWORD") != null && !System.getenv("MYSQLPASSWORD").trim().isEmpty()) {
            return System.getenv("MYSQLPASSWORD").trim();
        }

        return DEFAULT_PASSWORD;
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(getUrl(), getUsername(), getPassword());
        } catch (SQLException e) {
            System.err.println("Database connection failed for URL [" + getUrl() + "]: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
