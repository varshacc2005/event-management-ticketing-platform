# Day 35 — SonarQube & AI Test Review Guide

## 1. SonarQube Issue Types & Fixes
| Issue Type | Meaning | Example | Fix |
|---|---|---|---|
| **Bug** | Code that is demonstrably wrong / will fail at runtime | Potential `NullPointerException` on unboxed `Integer` | Add null check or use `Optional` |
| **Vulnerability** | Security weakness exploitable by attackers | Hardcoded DB password or SQL concatenation | Use `${DB_PASSWORD}` & parameterized JPA queries |
| **Code Smell** | Maintainability issue | Unused imports, `System.out.println`, high cognitive complexity | Remove unused code, use SLF4J, extract helper methods |

## 2. Scanning a Maven Project
```powershell
mvn clean verify sonar:sonar -Dsonar.projectKey=event-platform -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<TOKEN>
```

## 3. Reviewing AI-Generated Mocks
- **Over-mocking:** Mocking simple DTOs/value objects instead of using real instances.
- **Tautological tests:** Stubbing `when(service.calc()).thenReturn(10)` and asserting `10` without testing real logic.
- **Missing `verify` / `never()`:** Not checking that `repository.save(...)` was skipped when validation fails.
- **Loose matchers:** Using `any()` everywhere instead of verifying the exact ID or captured argument.
