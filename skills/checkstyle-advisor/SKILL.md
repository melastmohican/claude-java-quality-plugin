---
name: checkstyle-advisor
description: Interpret Checkstyle violations and suggest precise fixes. Invoked automatically when Checkstyle output is present in context, or manually with /java-quality:checkstyle-advisor.
---

# Checkstyle advisor

When Checkstyle violations are present, apply this knowledge to explain and fix them.

## Common rule groups and how to fix them

### Naming conventions
- `ConstantName` — `static final` fields must be `UPPER_SNAKE_CASE`
- `TypeName` — classes/interfaces/enums must be `UpperCamelCase`
- `MethodName` / `MemberName` / `ParameterName` — must be `lowerCamelCase`
- **Fix pattern**: rename the identifier; use IDE refactor-rename so all references update

### Imports
- `AvoidStarImport` — replace `import java.util.*` with explicit imports
- `UnusedImports` — remove the import; check for Javadoc `@see` references first
- `RedundantImport` — remove duplicate or same-package imports

### Whitespace and formatting
- `WhitespaceAround` — add spaces around operators, keywords, braces
- `NeedBraces` — add `{}` to all `if`/`else`/`for`/`while` bodies, even one-liners
- `LineLength` — break lines exceeding the limit; prefer breaking after operators or before method chains
- `FileTabCharacter` — convert tabs to spaces (usually 4 spaces per indent level)

### Magic numbers
- `MagicNumber` — extract the literal into a named `static final` constant:
  ```java
  // Before
  if (retries > 3) { ... }
  // After
  private static final int MAX_RETRIES = 3;
  if (retries > MAX_RETRIES) { ... }
  ```

### Design
- `VisibilityModifier` — make fields `private`; add getters/setters only if needed
- `FinalClass` — if a class has only `private` constructors, declare it `final`
- `InterfaceIsType` — interfaces must define methods, not just constants (move constants to a class)

### Javadoc
- `MissingJavadocMethod` / `JavadocMethod` — add `/** ... */` before public methods
- `JavadocVariable` — add `/** ... */` before public fields

## Advice on severity
- `error` violations will typically fail CI — fix these first
- `warning` violations are style issues — fix before code review
- `info` are informational (e.g. TODO comments) — track separately

## Custom config
If the project has a `checkstyle.xml`, always reference it when running the tool. Team-specific rules override defaults.
