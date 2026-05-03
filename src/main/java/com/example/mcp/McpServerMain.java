package com.example.mcp;

import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import io.modelcontextprotocol.spec.McpSchema.Tool;
import java.io.IOException;
import java.util.List;

/**
 * Main entry point for the Java Quality MCP Server.
 * Exposes tools for Checkstyle, PMD, and SpotBugs analysis.
 */
public final class McpServerMain {

  private McpServerMain() {
    // Utility class
  }

  /**
   * Starts the MCP server and registers the quality tools.
   *
   * @param args Command line arguments (not used).
   */
  @SuppressWarnings({ "PMD.DoNotUseThreads", "PMD.SystemPrintln" })
  public static void main(final String[] args) {
    final String inputSchemaJson = """
        {
          "type": "object",
          "properties": {
            "target_path": {
              "type": "string",
              "description": "The absolute or relative path to the Java source directory or file."
            }
          },
          "required": ["target_path"]
        }
        """;

    final McpSyncServer syncServer = McpServer.sync(
        new StdioServerTransportProvider(McpJsonDefaults.getMapper()))
        .serverInfo("claude-java-quality-plugin", "1.0.0")
        .tools(
            new SyncToolSpecification(
                Tool.builder()
                    .name("run_checkstyle")
                    .description("Run Checkstyle analysis (Google Style) and return XML output.")
                    .inputSchema(McpJsonDefaults.getMapper(), inputSchemaJson)
                    .build(),
                (exchange, request) -> {
                  try {
                    final String targetPath = request.arguments().get("target_path").toString();
                    final String output = QualityToolsExecutor.runCheckstyle(targetPath);
                    return CallToolResult.builder()
                        .content(List.of(new TextContent(output)))
                        .isError(false)
                        .build();
                  } catch (IOException | InterruptedException e) {
                    return CallToolResult.builder()
                        .content(List.of(new TextContent("Checkstyle Error: " + e.getMessage())))
                        .isError(true)
                        .build();
                  }
                }),
            new SyncToolSpecification(
                Tool.builder()
                    .name("run_pmd")
                    .description("Run PMD analysis and return JSON output.")
                    .inputSchema(McpJsonDefaults.getMapper(), inputSchemaJson)
                    .build(),
                (exchange, request) -> {
                  try {
                    final String targetPath = request.arguments().get("target_path").toString();
                    final String output = QualityToolsExecutor.runPmd(targetPath);
                    return CallToolResult.builder()
                        .content(List.of(new TextContent(output)))
                        .isError(false)
                        .build();
                  } catch (IOException | InterruptedException e) {
                    return CallToolResult.builder()
                        .content(List.of(new TextContent("PMD Error: " + e.getMessage())))
                        .isError(true)
                        .build();
                  }
                }),
            new SyncToolSpecification(
                Tool.builder()
                    .name("run_spotbugs")
                    .description("Run SpotBugs bytecode analysis and return SARIF JSON output.")
                    .inputSchema(McpJsonDefaults.getMapper(), inputSchemaJson)
                    .build(),
                (exchange, request) -> {
                  try {
                    final String targetPath = request.arguments().get("target_path").toString();
                    final String output = QualityToolsExecutor.runSpotbugs(targetPath);
                    return CallToolResult.builder()
                        .content(List.of(new TextContent(output)))
                        .isError(false)
                        .build();
                  } catch (IOException | InterruptedException e) {
                    return CallToolResult.builder()
                        .content(List.of(new TextContent("SpotBugs Error: " + e.getMessage())))
                        .isError(true)
                        .build();
                  }
                }))
        .build();

    final Thread shutdownHook = new Thread(() -> {
      syncServer.closeGracefully();
    });
    Runtime.getRuntime().addShutdownHook(shutdownHook);

    try {
      Thread.currentThread().join();
    } catch (InterruptedException e) {
      System.err.println("Server interrupted: " + e.getMessage());
      Thread.currentThread().interrupt();
    }
  }
}
