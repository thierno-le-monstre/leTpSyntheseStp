package cal.info.donnees;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
public class ConnectionPool {
    private static HikariDataSource dataSource;

    public static void initialiserPool() {
        HikariConfig config = new HikariConfig();

        // Configuration de la base de données H2
        config.setJdbcUrl("jdbc:h2:./data/hautlesbasDB");
        config.setUsername("sa");
        config.setPassword("");
        config.setDriverClassName("org.h2.Driver");

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);

        config.setPoolName("PoolH2");

        dataSource = new HikariDataSource(config);

        System.out.println("Pool de connexions initialisé");
    }

    public static void initialiserTables() throws SQLException {
        try (Connection conn = getConnection();
        Statement stmt = conn.createStatement()) {
            VenteDAO.initialiserTable(stmt);
            ChaussetteDAO.initialiserTable(stmt);
        }
    }

    public static DataSource obtenirDataSource() {
        if (dataSource == null)
            throw new IllegalStateException("Le pool n'est pas initialisé");
        return dataSource;
    }

    public static Connection getConnection() throws SQLException {
        return obtenirDataSource().getConnection();
    }



}
