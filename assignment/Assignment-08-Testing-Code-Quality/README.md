# Assignment 8 — Backend Testing and Code Quality

## 1. Run Tests & Generate JaCoCo Coverage Report
```powershell
mvn test
```
- **Test Reports:** `target/surefire-reports/`
- **JaCoCo Coverage Report:** `target/site/jacoco/index.html`

## 2. What Code Coverage Does and Does Not Prove
- **Does prove:** Which lines, instructions, and `if/else` branches were executed during tests, and which paths were never tested.
- **Does NOT prove:** That the code is bug-free, that edge cases are handled, or that assertions actually verified the right behavior.

## 3. Code-Quality Summary (Classified by Severity)
| Severity | Category | Example Finding | Resolution |
|---|---|---|---|
| **Critical** | Vulnerability | Hardcoded secrets in config | Externalize via `${ENV_VAR}` |
| **High** | Bug | Missing null/bounds check on negative marks | Throw `IllegalArgumentException` for `< 0` or `> 100` |
| **Medium** | Code Smell | Magic numbers in grading thresholds | Extract named constants |
| **Low** | Code Smell | Unused imports or `System.out.println` | Remove unused imports; use SLF4J |
