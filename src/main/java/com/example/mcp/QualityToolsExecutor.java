package com.example.mcp;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Executor for running various Java quality analysis tools as subprocesses.
 * Supports Checkstyle, PMD, and SpotBugs.
 */
public final class QualityToolsExecutor {

  private QualityToolsExecutor() {
    // Utility class
  }

  private static void validatePath(final String path) throws IOException {
    if (path == null || path.isBlank()) {
      throw new IOException("Target path cannot be empty");
    }
    final File file = new File(path);
    if (!file.exists()) {
      throw new IOException("Target path does not exist: " + path);
    }
    // Basic check to ensure the path doesn't try to escape the filesystem root
    // in a way that might be malicious, though we trust the local user.
    if (path.contains("\0")) {
      throw new IOException("Invalid characters in path");
    }
  }

  private static String executeSubProcess(final List<String> command, final File workingDir)
      throws IOException, InterruptedException {
    // CHECKSTYLE:OFF: LineLength
    final ProcessBuilder processBuilder = new ProcessBuilder(command); // nosemgrep: java.lang.security.audit.command-injection-process-builder.command-injection-process-builder
    // CHECKSTYLE:ON: LineLength
    if (workingDir != null) {
      processBuilder.directory(workingDir);
    }
    processBuilder.redirectErrorStream(true);
    final Process process = processBuilder.start();

    try (BufferedReader reader = new BufferedReader(
        new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
      final String output = reader.lines().collect(Collectors.joining("\n"));
      process.waitFor();
      return output;
    }
  }

  private static List<String> buildJavaCommand(final String mainClass) {
    final String javaHome = System.getProperty("java.home");
    final String javaBin = javaHome + File.separator + "bin" + File.separator + "java";
    final String classpath = System.getProperty("java.class.path");

    final List<String> command = new ArrayList<>();
    command.add(javaBin);
    command.add("-cp");
    command.add(classpath);
    command.add(mainClass);
    return command;
  }

  /**
   * Runs Checkstyle analysis on the specified target path using Google Checks.
   *
   * @param targetPath Path to the Java source file or directory.
   * @return XML output from Checkstyle.
   * @throws IOException If an I/O error occurs.
   * @throws InterruptedException If the process is interrupted.
   */
  public static String runCheckstyle(final String targetPath)
      throws IOException, InterruptedException {
    validatePath(targetPath);
    final List<String> command = buildJavaCommand("com.puppycrawl.tools.checkstyle.Main");
    command.add("-c");
    command.add("/google_checks.xml");
    command.add("-f");
    command.add("xml");
    command.add(targetPath);

    return executeSubProcess(command, null);
  }

  /**
   * Runs PMD static analysis on the specified target path.
   * Includes Security, Error Prone, and Best Practices categories.
   *
   * @param targetPath Path to the Java source file or directory.
   * @return JSON output from PMD.
   * @throws IOException If an I/O error occurs.
   * @throws InterruptedException If the process is interrupted.
   */
  public static String runPmd(final String targetPath) throws IOException, InterruptedException {
    validatePath(targetPath);
    final List<String> command = buildJavaCommand("net.sourceforge.pmd.cli.PmdCli");
    command.add("check");
    command.add("-d");
    command.add(targetPath);
    command.add("-R");

    final String rulesets = String.join(",",
        "category/java/bestpractices.xml",
        "category/java/codestyle.xml",
        "category/java/design.xml",
        "category/java/errorprone.xml",
        "category/java/multithreading.xml",
        "category/java/performance.xml",
        "category/java/security.xml"
    );
    command.add(rulesets);

    command.add("-f");
    command.add("json");

    return executeSubProcess(command, null);
  }

  /**
   * Runs SpotBugs analysis on the specified compiled classes path.
   *
   * @param targetPath Path to the compiled .class files or directory (e.g., target/classes).
   * @return SARIF JSON output from SpotBugs.
   * @throws IOException If an I/O error occurs.
   * @throws InterruptedException If the process is interrupted.
   */
  public static String runSpotbugs(final String targetPath)
      throws IOException, InterruptedException {
    validatePath(targetPath);
    final List<String> command = buildJavaCommand("edu.umd.cs.findbugs.FindBugs2");
    command.add("-sarif");
    command.add(targetPath);

    return executeSubProcess(command, null);
  }
}
