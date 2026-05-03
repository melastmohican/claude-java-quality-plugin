---
name: spotbugs-advisor
description: Interpret SpotBugs (FindBugs) violations and suggest precise fixes. Invoked automatically when SpotBugs output is present in context, or manually with /java-quality:spotbugs-advisor.
---

# SpotBugs advisor

When SpotBugs violations are present, apply this knowledge to explain and fix them. SpotBugs analyzes bytecode to find patterns that likely lead to bugs.

## Common categories and how to fix them

### Correctness (C)
- `NP_NULL_ON_SOME_PATH` — A null pointer dereference is possible. Add null checks or use `Optional`.
- `UC_USELESS_CONDITION` — A condition that is always true or always false. Check the logic for errors.
- `RCN_REDUNDANT_NULLCHECK_WOULD_HAVE_BEEN_A_NPE` — You are checking for null after the object has already been dereferenced.
- **Fix pattern**: Strengthen null safety and logic flow.

### Bad Practice (B)
- `HE_EQUALS_HASHCODE` — Class defines `equals()` but not `hashCode()`, or vice versa. Always implement both together.
- `NM_METHOD_NAMING_CONVENTION` — Methods should start with a lowercase letter.
- `RR_NOT_CHECKED` — The return value of a method (like `InputStream.read()`) is ignored when it shouldn't be.
- **Fix pattern**: Follow standard Java contracts and conventions.

### Performance (P)
- `DM_STRING_VOID_CTOR` — Avoid `new String()`.
- `SBSC_ITERATIVE_STRING_CONCATENATION` — Use `StringBuilder` in loops instead of `+` concatenation.
- `SS_SHOULD_BE_STATIC` — A field that is never updated could be `static`.
- **Fix pattern**: Optimize resource usage and allocation.

### Multithreaded Correctness (M)
- `ST_WRITE_TO_STATIC_FROM_INSTANCE_METHOD` — Writing to a static field from an instance method is thread-unsafe.
- `IS2_INCONSISTENT_SYNC` — A field is sometimes accessed with synchronization and sometimes without.
- **Fix pattern**: Ensure thread safety and proper synchronization primitives.

### Malicious Code Vulnerability (V)
- `MS_SHOULD_BE_FINAL` — A public static field should be `final` to prevent modification by other packages.
- `EI_EXPOSE_REP` — A method returns a reference to a mutable internal object. Return a defensive copy instead.
- **Fix pattern**: Protect internal state and follow the principle of least privilege.

## Advice on Confidence
SpotBugs assigns a confidence level to each issue:
- **High Confidence**: Highly likely to be a real bug. Fix these first.
- **Medium Confidence**: Likely a bug or very poor practice.
- **Low Confidence**: "Dodgy code" that might be intentional but is suspicious.

## Spotbugs and Compilation
Remember that SpotBugs requires compiled `.class` files. If you change code, you must recompile (e.g., `mvn compile`) before running SpotBugs again to see the changes reflected.
