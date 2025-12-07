package me.ss.agent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.modelcontextprotocol.client.transport.ServerParameters;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.mcp.McpToolset;
import com.google.adk.tools.mcp.SseServerParameters;

public class McpAgent {

  public static BaseAgent ROOT_AGENT = initAgent();

  private static BaseAgent initAgent() {
    /*Map<String, String> envVariables = new HashMap<>();
    envVariables.put("GOOGLE_MAPS_API_KEY", googleMapsApiKey);
    ServerParameters connectionParams = ServerParameters
        .builder("npx")
        .args(List.of(
            "-y",
            "@modelcontextprotocol/server-google-maps"))
        .env(envVariables)
        .build();*/
    SseServerParameters connectionParams = SseServerParameters
        .builder()
        .url("http://localhost:8080/sse")
        .sseReadTimeout(java.time.Duration.ofSeconds(120))
        .timeout(java.time.Duration.ofSeconds(120))
        .build();
    McpToolset mcpToolset = new McpToolset(connectionParams);

    return LlmAgent
        .builder()
        .model("gemini-2.0-flash")
        .name("currency-rate-agent")
        .description("You are helpful agent to get the current currency rate for a given currency")
        .instruction("use tool to get the currency rate")
        .tools(mcpToolset)
        .build();
  }
}