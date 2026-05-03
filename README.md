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

### Option 1: Marketplace (Recommended - Full Experience)

To get the full experience, including specialized **Skills** (Advisors) and **Agents** (Reviewers), install via the Claude Code marketplace mechanism:

1. Add the marketplace:
   ```bash
   /plugin marketplace add melastmohican/claude-java-quality-plugin
   ```
2. Install the plugin:
   ```bash
   /plugin install java-quality@java-quality-plugins
   ```

Claude Code will automatically clone the repository, run the `install.sh` script to build the project, and register the MCP tools, skills, and agents.

---

### Option 2: Local Development Installation (Full Experience)

If you are developing this plugin or want to install it from your local source code while still getting the full Skills and Agents experience:

1. **Add the local directory as a marketplace**:
   You can use a relative path (if you are in the plugin folder) or a full absolute path:
   ```bash
   # Relative path
   /plugin marketplace add ./

   # OR Absolute path
   /plugin marketplace add /absolute/path/to/claude-java-quality-plugin
   ```
2. **Install the plugin**:
   ```bash
   /plugin install java-quality@java-quality-plugins
   ```

This method is recommended for local testing because it correctly registers all components in the `.claude-plugin/` directory, including the specialized advisor skills and reviewer agents.

---

## Additional Integration Options

### Claude Desktop
Add the following to your `claude_desktop_config.json`:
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

### OpenCode
Add the following to your `opencode.json` configuration file:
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

### Specialized Skills & Agents (Plugin Only)
If you installed via the Marketplace (Option 1), you have access to:
- **Skills**: `/java-quality:checkstyle-advisor`, `/java-quality:pmd-advisor`, `/java-quality:spotbugs-advisor`.
- **Agents**: Use `@java-quality-reviewer` for an autonomous review.
- **Reporting**: Use `/java-quality:java-quality-report` for a full cross-tool summary.

### Raw Tool Usage
You can also call the tools directly:
- **Checkstyle**: "Run checkstyle on src/main/java/com/example/MyFile.java"
- **PMD**: "Analyze src/main/java/com/example/MyFile.java using PMD"
- **SpotBugs**: "Run mvn compile then run spotbugs on target/classes"

## How It Works
The plugin runs the native CLIs of Checkstyle, PMD, and Spotbugs internally by spawning a local JVM sub-process using the provided fat jar's classpath. This means you do not need to manually install these CLI tools on your system—they are bundled automatically via Maven!
