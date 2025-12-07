package me.ss.agent;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import me.ss.agent.db.DatabaseConfig;
import me.ss.agent.db.OracleConnection;
import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations;
import com.google.adk.tools.FunctionTool;

public class SummarizeCustomerAgent {

  static OracleConnection oracleConnection = new OracleConnection(new DatabaseConfig());

  private static String sql = "SELECT  cst_id FROM dd_customer WHERE cst_email = ?";

  public static BaseAgent ROOT_AGENT = initAgent();

  private static BaseAgent initAgent() {
    return LlmAgent
        .builder()
        .name("Summarize Customer Agent")
        .description("Check if the customer exist in the beyond system")
        .instruction("""
            You are a helpful assistant that tells the customer exist or not with the given email.
            Use the 'getCustomerInformation' tool for this purpose.
            """)
        .model("gemini-2.5-flash")
        .tools(FunctionTool.create(SummarizeCustomerAgent.class, "getCustomerInformation"))
        .build();
  }

  /**
   * Mock tool implementation
   */
  @Annotations.Schema(description = "Get the the customer id for a given email")
  public static Map<String, String> getCustomerInformation(@Annotations.Schema(name = "email", description = "Email of the customer") String email) {
    Map customer = new HashMap<>();
    try (
        // Create a PreparedStatement
        PreparedStatement preparedStatement = oracleConnection
            .getConnection()
            .prepareStatement(sql)) {
      // 3. Set the parameter for the placeholder.
      preparedStatement.setString(1, email);

      // 4. Execute the query and get the results.
      try (ResultSet resultSet = preparedStatement.executeQuery()) {

        // 5. Iterate through the ResultSet.
        while (resultSet.next()) {
          customer.put(email, resultSet.getString("cst_id"));
        }
      }
    }
    catch (SQLException e) {
      System.err.println("Database query failed: " + e.getMessage());
      e.printStackTrace();
    }
    return customer;
  }
}
