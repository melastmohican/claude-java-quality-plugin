package com.example.mcp;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import org.junit.jupiter.api.Test;

class QualityToolsTest {

  private static final String BAD_CODE_FIXTURE = "src/test/resources/fixtures/BadCodeSample.java";

  @Test
  void testCheckstyle() throws Exception {
    String output = QualityToolsExecutor.runCheckstyle(BAD_CODE_FIXTURE);
    
    assertAll(
        () -> assertNotNull(output),
        () -> assertTrue(output.contains("BadCodeSample.java"), "Output should contain the filename"),
        () -> assertTrue(output.contains("error") || output.contains("warning"), 
            "Should find some issues")
    );
  }

  @Test
  void testPmd() throws Exception {
    String output = QualityToolsExecutor.runPmd(BAD_CODE_FIXTURE);
    
    assertAll(
        () -> assertNotNull(output),
        () -> assertTrue(output.contains("violations"), "Output should contain violations JSON key"),
        () -> assertTrue(output.contains("UnnecessaryImport"), "Should find unused import")
    );
  }

  @Test
  void testSpotBugs() throws Exception {
    // Note: Requires compiled classes. We assume 'mvn compile' was run.
    File classesDir = new File("target/classes");
    if (!classesDir.exists()) {
      return; // Skip if not compiled
    }
    
    String output = QualityToolsExecutor.runSpotbugs("target/classes");
    assertAll(
        () -> assertNotNull(output),
        () -> assertTrue(output.contains("sarif"), "Output should be in SARIF format")
    );
  }
}
