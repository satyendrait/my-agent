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

  public static final String CUSTOMER_ID_WITH_INVOICE = "Customer id with invoice";

  static OracleConnection oracleConnection = new OracleConnection(new DatabaseConfig());

  public static BaseAgent ROOT_AGENT = initAgent();

  private static BaseAgent initAgent() {
    return LlmAgent
        .builder()
        .name("Summarize Beyond Customer Agent")
        .description("Check if the customer exist in the beyond system")
        .instruction("""
            You are a helpful assistant that checks if the customer exist or not with the given email or customer id and summarize the customer information.
            Use the 'getCustomerInformation' tool to check the customer and getCustomerInvoices to get the customer invoices information. then summerize customer information
            """)
        .model("gemini-2.5-flash")
        .tools(FunctionTool.create(SummarizeCustomerAgent.class, "getCustomerInformation"),
            FunctionTool.create(SummarizeCustomerAgent.class, "getCustomerInvoices"))
        .build();
  }

  /**
   * Mock tool implementation
   */
  @Annotations.Schema(description = "Get the the information for a given email")
  public static Map<String, String> getCustomerInformation(@Annotations.Schema(name = "email", description = "Email of the customer") String email) {
    Map customer = new HashMap<>();
    String sql = "SELECT  cst_id, cst_email, cst_fname,cst_lname FROM dd_customer WHERE cst_email = ?";
    try (
        // Create a PreparedStatement
        PreparedStatement preparedStatement = oracleConnection
            .getConnection()
            .prepareStatement(sql)) {
      // Set the parameter for the placeholder.
      preparedStatement.setString(1, email);

      //  Execute the query and get the results.
      try (ResultSet resultSet = preparedStatement.executeQuery()) {

        //  Iterate through the ResultSet.
        while (resultSet.next()) {
          customer.put("customer id", resultSet.getString("cst_id"));
          customer.put("Customer email", resultSet.getString("cst_email"));
          customer.put("customer First name", resultSet.getString("cst_fname"));
          customer.put("Customer Last name", resultSet.getString("cst_lname"));
          customer.put("Customer Type", resultSet.getString("cst_type"));
        }
      }
    }
    catch (SQLException e) {
      e.printStackTrace();
    }
    return customer;
  }

  /**
   * tool implementation
   */
  @Annotations.Schema(description = "Get the the customer information for a given customer id")
  public static Map<String, String> getCustomerInformation(@Annotations.Schema(name = "customerId", description = "customer id for the customer") long customerId) {
    Map customer = new HashMap<>();
    String sql = "SELECT  cst_id, cst_email, cst_fname,cst_lname,cst_type FROM dd_customer WHERE cst_id = ?";
    try (
        // Create a PreparedStatement
        PreparedStatement preparedStatement = oracleConnection
            .getConnection()
            .prepareStatement(sql)) {
      // Set the parameter for the placeholder.
      preparedStatement.setLong(1, customerId);

      //  Execute the query and get the results.
      try (ResultSet resultSet = preparedStatement.executeQuery()) {

        //  Iterate through the ResultSet.
        while (resultSet.next()) {
          customer.put("customer id", resultSet.getString("cst_id"));
          customer.put("Customer email", resultSet.getString("cst_email"));
          customer.put("customer First name", resultSet.getString("cst_fname"));
          customer.put("Customer Last name", resultSet.getString("cst_lname"));
          customer.put("Customer Type", resultSet.getString("cst_type"));
        }
      }
    }
    catch (SQLException e) {
      e.printStackTrace();
    }
    return customer;
  }

  /**
   * tool implementation
   */
  @Annotations.Schema(description = "Get the the customer invoices information for a given customer id")
  public static Map<String, String> getCustomerInvoices(@Annotations.Schema(name = "customerId", description = "customer id for the customer") long customerId) {
    Map customer = new HashMap<>();
    //SQL
    String sql =
        "SELECT inv_id,inv_cst_id, inv_status, inv_date,INV_TENANCY FROM DD_INVOICE di WHERE di.INV_CST_ID  = ? ORDER BY inv_id DESC";
    try (
        // Create a PreparedStatement
        PreparedStatement preparedStatement = oracleConnection
            .getConnection()
            .prepareStatement(sql)) {
      // Set the parameter for the placeholder.
      preparedStatement.setLong(1, customerId);

      //  Execute the query and get the results.
      try (ResultSet resultSet = preparedStatement.executeQuery()) {

        //  Iterate through the ResultSet.
        while (resultSet.next()) {
          customer.put("Customer invoice id", resultSet.getString("inv_id"));
          customer.put(CUSTOMER_ID_WITH_INVOICE, resultSet.getString("inv_cst_id"));
          customer.put("Customer invoice status", resultSet.getString("inv_status"));
          customer.put("Customer invoice creation date", resultSet.getString("inv_date"));
          customer.put("Customer invoice store", resultSet.getString("INV_TENANCY"));
        }
      }
    }
    catch (SQLException e) {
      e.printStackTrace();
    }
    return customer;
  }
}
