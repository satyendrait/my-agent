package me.ss.agent.db;

public class DatabaseConfig {
    private String url="jdbc:oracle:thin:@//shpdb01.wapi.test.ostk.com:1521/SHP_WAPI_TEST";
    private String username = "d2prod";
    private String password ="d2prod";

  public DatabaseConfig() {
  }

  public DatabaseConfig(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
