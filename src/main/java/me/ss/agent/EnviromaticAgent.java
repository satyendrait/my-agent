package me.ss.agent;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations.Schema;
import com.google.adk.tools.FunctionTool;

public class EnviromaticAgent {
  private static RestTemplate restTemplate = new RestTemplate();

  private static ObjectMapper objectMapper = new ObjectMapper();

  public static BaseAgent ROOT_AGENT = initAgent();

  private static BaseAgent initAgent() {
    return LlmAgent
        .builder()
        .name("beyond-enviromatic-agent")
        .description("Tells the test environment database information for a given test environment")
        .instruction("""
            You are a helpful assistant that tells the database information for a given test environment.
            Use the 'getDatabaseInformation' tool for this purpose.
            """)
        .model("gemini-2.5-flash")
        .tools(FunctionTool.create(EnviromaticAgent.class, "getDatabaseInformation"))
        .build();
  }

  @Schema(description = "Get the test environment database information")
  public static Map<String, DatabaseInformation> getDatabaseInformation(@Schema(name = "testEnvironment", description = "Name of the test environment to get the database information for") String testEnvironment) {
    String url = "https://envadmin.overstock.com/api/db/get_info/environment/" + testEnvironment;
    try {
      ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, null, Map.class);

      return response.getBody();

    }
    catch (Exception e) {
      System.out.printf("errr", e);
    }
    return new HashMap<>();
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  static class DatabaseInformation {

    private String hostname;

    private String service_name;

    private String status;
  }
}