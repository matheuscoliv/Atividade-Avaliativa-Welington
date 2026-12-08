package org.example;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionFactory {
    private static final HikariDataSource dataSource;
    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/sistema_vendas");
        config.setUsername("root");
        config.setPassword("root");
        config.setMaximumPoolSize(10);
        dataSource = new HikariDataSource(config);
    }
    private static ConnectionFactory instancia;
    private ConnectionFactory() { }

    public static synchronized ConnectionFactory getInstancia() {
        if (instancia == null) instancia = new ConnectionFactory();
        return instancia;
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
