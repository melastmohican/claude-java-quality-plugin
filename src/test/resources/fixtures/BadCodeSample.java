package com.example.mcp;

import java.util.ArrayList;
import java.util.List;
import java.util.Map; // Unused import (PMD)

public class BadCodeSample {
    
    public void testMethod(String input) {
        // Bad indentation (Checkstyle)
          int x = 10;
        
        // Potential Null Pointer (SpotBugs)
        if (input.length() > 0) {
            System.out.println("Input is not empty");
        }

        // Using == for String comparison (PMD/SpotBugs)
        if (input == "test") {
            System.out.println("Match!");
        }
        
        // Empty if block (PMD)
        if (x > 100) {
        }
        
        // System.out usage (Checkstyle/PMD)
        System.out.println("Done");
    }
}
