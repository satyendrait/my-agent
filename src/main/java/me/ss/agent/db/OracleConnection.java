package me.ss.agent.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class OracleConnection {
  private Connection connection;

  public OracleConnection(DatabaseConfig config) {
    try {
      Class.forName("oracle.jdbc.driver.OracleDriver");
      this.connection = DriverManager.getConnection(config.getUrl(), config.getUsername(), config.getPassword());
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }

  public Connection getConnection() {
    return connection;
  }

  public void close() throws SQLException {
    if (connection != null && !connection.isClosed()) {
      connection.close();
    }
  }
}
