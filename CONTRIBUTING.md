# Contributing to NeuroForge Nexus

Thank you for your interest in contributing to the **NeuroForge Enterprise SDLC Platform**. We welcome pull requests, bug reports, feature requests, and code improvements.

---

## 📜 Code of Conduct

Please treat all contributors with respect. All pull requests and issues are expected to adhere to professional coding standards and inclusive team practices.

---

## 🌿 Git Branching Strategy

We follow a modified **GitFlow** branching model:

- `main` — Production-ready release branch. Always stable.
- `develop` — Integration branch for ongoing sprint deliverables.
- `feature/<feature-name>` — Short-lived branches created from `develop` for specific features.
- `bugfix/<issue-description>` — Fixes for identified bugs in `develop`.
- `hotfix/<critical-issue>` — Emergency hotfixes targeting `main`.

### Branch Naming Example
```bash
git checkout -b feature/kafka-event-publisher
git checkout -b bugfix/jwt-cookie-expiration
```

---

## 🛠️ Development Guidelines

### Java / Spring Boot (Backend)

1. **Java Version**: Code must target **Java 21**. Use standard modern features (records, text blocks, pattern matching).
2. **Framework**: Spring Boot 3.5+.
3. **Coding Standards**:
   - Follow standard Java naming conventions (PascalCase for classes, camelCase for methods/variables).
   - Use Lombok annotations (`@Getter`, `@Setter`, `@NoArgsConstructor`, `@Builder`) cleanly where appropriate.
   - Do not catch generic `Exception` without rethrowing or handling in `GlobalExceptionHandler`.
   - Never print stack traces via `printStackTrace()`; use `LoggerFactory` (`log.error(...)`).
4. **REST API Design**:
   - Use proper HTTP verbs (`GET`, `POST`, `PUT`, `DELETE`).
   - Standard response payload schemas using DTOs (`com.stdace.neuroforge.dto.*`).
   - Validate input parameters using `@Valid` and Jakarta Validation constraints (`@NotBlank`, `@NotNull`, `@Size`).
5. **Testing**:
   - Unit tests for services using JUnit 5 and Mockito.
   - Integration tests using Spring Boot Test & Testcontainers (PostgreSQL).

### React 19 / Vite (Frontend)

1. **Framework**: React 19 with Vite 8.
2. **State & Routing**:
   - TanStack Router v1 for file-based routing in `src/routes/`.
   - TanStack Query v5 for server state and caching.
3. **Coding Standards**:
   - Functional components only.
   - Explicit prop types and clean state declarations.
   - Keep styling scoped with Tailwind CSS v4 and Radix UI primitives.
   - Avoid direct DOM manipulation; utilize React refs and state bindings.
4. **Linting & Formatting**:
   - Run `npm run lint` before committing.
   - Format with Prettier using `npm run format`.

---

## 📝 Commit Message Format

Commit messages must follow the [Conventional Commits](https://www.conventionalcommits.org/) specification:

```
<type>(<scope>): <short summary>

[optional body]

[optional footer(s)]
```

### Allowed Types

- `feat`: A new user-facing or platform feature
- `fix`: A bug fix
- `docs`: Documentation changes only
- `style`: Changes that do not affect code logic (formatting, missing semi-colons)
- `refactor`: Code changes that neither fix a bug nor add a feature
- `test`: Adding missing tests or correcting existing tests
- `chore`: Maintenance tasks, dependency updates, build configuration

### Example Commit Messages

```
feat(auth): add HttpOnly cookie refresh token rotation
fix(sprint): resolve story point calculation overflow in velocity chart
docs(api): update OpenAPI spec for milestone management endpoints
```

---

## 🔄 Pull Request Checklist

Before submitting a Pull Request (PR):

- [ ] Code compiles cleanly without warnings (`./mvnw clean compile` and `npm run build`).
- [ ] Automated tests pass (`./mvnw test` and `npm run lint`).
- [ ] New functionality is covered by appropriate unit/integration tests.
- [ ] Relevant documentation in `docs/` or `README.md` is updated.
- [ ] PR title follows conventional commit format.
- [ ] PR description includes context, testing steps, and screenshot/recording (if UI change).

---

## 💬 Code Review Process

1. Every PR requires at least **one approved code review** before merging into `develop`.
2. Automated CI pipelines must pass build, test, and security scan checks.
3. Reviewers focus on architectural alignment, security implications (RBAC/JWT), performance, and maintainability.
