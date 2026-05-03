# Java Quality MCP Plugin for Claude Code

This is a Model Context Protocol (MCP) server that provides Java static analysis tools as MCP tools to Claude Code.

## Included Tools

This plugin exposes three powerful Java quality tools:
1. **`run_checkstyle`**: Runs Checkstyle using Google Java Style checks and returns XML output.
2. **`run_pmd`**: Runs PMD static analysis (Security, Design, Error Prone, etc.) and returns JSON output.
3. **`run_spotbugs`**: Runs SpotBugs on compiled Java classes/jars and returns SARIF (JSON) output.

*Note: Spotbugs analyzes Java bytecode, so you must pass the path to the compiled `.class` files or `.jar` files, not `.java` source files.*

## Prerequisites
- **Java 21** or higher must be installed and available in your system's `PATH`.
- **Maven** 3.8+ must be installed.

## Installation

### From Marketplace (Recommended)

To install this plugin directly via the Claude Code marketplace mechanism:

1. Add the marketplace:
   ```bash
   /plugin marketplace add your-username/claude-java-quality-plugin
   ```
2. Install the plugin:
   ```bash
   /plugin install java-quality@java-quality-plugins
   ```

Claude Code will automatically clone the repository, run the `install.sh` script to build the project, and register the MCP tools.

### Manual Build & Installation

If you prefer to build it manually:

This will generate an executable JAR file located at:
`target/claude-java-quality-plugin-1.0.0-SNAPSHOT-jar-with-dependencies.jar`

## Installing in Claude Code

To install the MCP server into your local Claude Code environment, use the `claude mcp add` command and point it to the built JAR file.

```bash
claude mcp add java-quality -- java -jar /absolute/path/to/claude-java-quality-plugin/target/claude-java-quality-plugin-1.0.0-SNAPSHOT-jar-with-dependencies.jar
```

*(Ensure you replace `/absolute/path/to/...` with the actual absolute path on your filesystem).*

## Installing in Claude Desktop

If you also wish to use this with Claude Desktop, add the following to your `claude_desktop_config.json`:

```json
{
  "mcpServers": {
    "java-quality": {
      "command": "java",
      "args": [
        "-jar",
        "/absolute/path/to/claude-java-quality-plugin/target/claude-java-quality-plugin-1.0.0-SNAPSHOT-jar-with-dependencies.jar"
      ]
    }
  }
}
```

## Installing in OpenCode

If you are using [OpenCode](https://opencode.ai), add the following to your `opencode.json` configuration file (usually located at `~/.config/opencode/opencode.json`):

```json
{
  "mcp": {
    "java-quality": {
      "type": "local",
      "command": [
        "java",
        "-jar",
        "/absolute/path/to/claude-java-quality-plugin/target/claude-java-quality-plugin-1.0.0-SNAPSHOT-jar-with-dependencies.jar"
      ],
      "enabled": true
    }
  }
}
```

## Usage in Claude Code

Once the plugin is installed, you can use the following prompts to analyze your code:

### 1. Check Style (Checkstyle)
> "Run checkstyle on src/main/java/com/example/MyFile.java"

### 2. Static Analysis & Security (PMD)
> "Analyze src/main/java/com/example/MyFile.java using PMD"
> "Check for security issues in the current project"

### 3. Deep Bug Detection (SpotBugs)
SpotBugs operates on **compiled bytecode**. You must compile your project before running it:
> "Run mvn compile then run spotbugs on target/classes"

## How It Works
The plugin runs the native CLIs of Checkstyle, PMD, and Spotbugs internally by spawning a local JVM sub-process using the provided fat jar's classpath. This means you do not need to manually install these CLI tools on your system—they are bundled automatically via Maven!
