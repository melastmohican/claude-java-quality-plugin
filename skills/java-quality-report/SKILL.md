---
name: java-quality-report
description: Run all three Java quality tools on a target directory and produce a prioritised fix report with actionable recommendations.
---

# Java quality report

## Usage
```
/java-quality:java-quality-report [target-directory]
```
Defaults to `src/main/java` if no directory is given.

## Steps

### 1. Run all tools
Run the following MCP tools in parallel on the target:
- `java-quality__run_checkstyle` — use project `checkstyle.xml` if found
- `java-quality__run_pmd` — use default rulesets
- `java-quality__run_spotbugs` — use `target/classes` or `build/classes` if present; skip otherwise

### 2. Aggregate and deduplicate
Combine all violations. Where multiple tools flag the same line for similar reasons, merge into a single entry noting all tools that flagged it.

### 3. Produce the report

Format the output as follows:

---

## Java Quality Report — `<target>`

### Summary

| Tool | Errors | Warnings | Info | Total |
|------|--------|----------|------|-------|
| Checkstyle | ... | ... | ... | ... |
| PMD | ... | ... | ... | ... |
| SpotBugs | ... | ... | ... | ... |
| **Total** | | | | |

### 🔴 High priority (errors)
List each error-severity violation as:
```
[TOOL] File.java:42 — RuleName
  Explanation of the issue and precise fix
```

### 🟡 Medium priority (warnings)
Same format, grouped by file for readability.

### 🔵 Low priority (info / style)
Summarise by category (e.g. "14 magic number violations across 6 files") rather than listing individually.

### Recommended fix order
1. List the top 3–5 highest-impact fixes (e.g. security issues, null pointer risks)
2. Suggest quick wins (e.g. "remove all star imports — affects N files")
3. Mention any patterns that suggest a systemic issue (e.g. missing braces in all loop bodies)

---

## After the report
Offer to:
- Fix all errors automatically: `"Fix all high-priority issues"`
- Fix a specific file: `"Fix errors in Foo.java"`
- Open a PR with the fixes: `"Create a fix branch and PR"`
