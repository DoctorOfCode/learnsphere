# Contributing to LearnSphere

Thank you for helping make **LearnSphere** better! We welcome bug reports, documentation improvements, test additions, and feature pull requests.

## Development Workflow

1. Fork the repository and clone your fork locally.
2. Create a descriptive branch from `main`:
   - `feat/<short-topic>` for new capabilities
   - `fix/<short-topic>` for bug fixes
   - `docs/<short-topic>` for documentation updates
   - `test/<short-topic>` for test coverage improvements
3. Follow Google Java Style (4-space indentation, clear Javadocs on public classes/methods, no unused imports).
4. Keep servlets thin: place business rules in `com.learnsphere.service` and JDBC SQL in `com.learnsphere.dao.impl` using `PreparedStatement` only.
5. Run the full verification suite before pushing:
   ```bash
   mvn -B clean test package
   ```

## Commit Message Convention

LearnSphere follows [Conventional Commits](https://www.conventionalcommits.org/):

- `feat(quiz): add penalty-mode negative scoring strategy`
- `fix(enrollment): release reserved seat when transaction rolls back`
- `test(dao): add H2 integration coverage for JdbcEnrollmentDAO`
- `docs(readme): document Docker Compose startup workflow`

## Pull Request Checklist

- All existing and newly added JUnit 5 tests pass (`mvn -B clean test`).
- No hardcoded secrets, database passwords, or environment-specific paths.
- User-facing JSP outputs escape untrusted strings via `<c:out>` or `HtmlUtils`.
- New endpoints validate inputs and include CSRF protection on state-changing routes.
