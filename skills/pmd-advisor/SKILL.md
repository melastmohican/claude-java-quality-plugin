---
name: pmd-advisor
description: Interpret PMD violations and suggest precise fixes. Invoked automatically when PMD output is present in context, or manually with /java-quality:pmd-advisor.
---

# PMD advisor

When PMD violations are present, apply this knowledge to explain and fix them.

## Common rule groups and how to fix them

### Best Practices
- `UnusedImports` — Remove imports not used in the code.
- `AvoidReassigningParameters` — Treat parameters as `final`. Use a local variable if you need to modify a value.
- `SystemPrintln` — Replace with a proper logging framework (e.g., SLF4J).
- **Fix pattern**: Clean up unused code; enforce immutability where possible.

### Error Prone
- `EmptyCatchBlock` — At least log the exception or add a comment explaining why it's ignored.
- `AvoidDecimalLiteralsInBigDecimalConstructor` — Use `BigDecimal.valueOf(0.1)` or `new BigDecimal("0.1")` instead of `new BigDecimal(0.1)`.
- `ProperCloneImplementation` — Ensure `clone()` calls `super.clone()`.
- **Fix pattern**: Address potential runtime bugs and precision issues.

### Design
- `AvoidDeeplyNestedIfStmts` — Use guard clauses or extract logic into smaller methods.
- `CyclomaticComplexity` — Simplify complex methods by breaking them down.
- `SingularField` — If a field is only used in one method, move it to a local variable.
- **Fix pattern**: Refactor for better maintainability and readability.

### Performance
- `AvoidArrayLoops` — Use `System.arraycopy` or `Arrays.copyOf`.
- `UseArrayListInsteadOfVector` — `Vector` is synchronized and slower; use `ArrayList` unless thread-safety is required.
- `StringInstantiation` — Avoid `new String("literal")`; use literals directly.
- **Fix pattern**: Use modern, efficient Java APIs.

### Security
- `HardCodedCryptoKey` — Move keys to environment variables or a secure vault.
- `InsecureCryptoIv` — Use a secure random source for Initialization Vectors.
- **Fix pattern**: Remove sensitive data from source code.

## Advice on Priority
PMD uses priority levels 1 (highest) to 5 (lowest):
- **Priority 1-2 (High)**: Critical issues, potential bugs, or security vulnerabilities. Fix these immediately.
- **Priority 3 (Medium)**: Significant style or design issues that impact maintainability.
- **Priority 4-5 (Low)**: Minor stylistic preferences or suggestions.

## Custom config
If the project has a `pmd-ruleset.xml`, always reference it. Project-specific rulesets define the team's quality standards.
