# Transport Marketplace – Full-Stack Web Application

A full-stack platform for posting transport offers and requests, with user accounts, messaging, and ratings. Developed as a team university project.

## Tech Stack

| Area | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring Security, Maven |
| Frontend | React, TypeScript, Vite, Bootstrap |
| Database | H2 |
| Testing | JUnit 5, Spring Boot Test, MockMvc, Mockito, Postman |
| CI/CD | GitLab CI, GitHub Actions |

## Testing & CI/CD

- **JUnit & MockMvc:** Automated tests for user registration and input validation.
- **Mockito:** Mocked dependencies in backend tests.
- **Postman:** Manual REST API testing.
- **GitLab CI:** Backend build and test automation in the original project.
- **GitHub Actions:** Automated backend build and tests on pushes and pull requests.

**Explore the implementation:**

- [Backend tests](backend/cargonaut/src/test/)
- [Test strategy](backend/cargonaut/Artefakte/Teststrategie.md)
- [Original GitLab CI configuration](backend/.gitlab-ci.yml)
- [GitHub Actions workflow](.github/workflows/backend-ci.yml)

## Project Structure

```text
backend/cargonaut/   Spring Boot application and tests
frontend/            React application
.github/workflows/   GitHub Actions configuration
```

## Build and Run Locally

**Backend:** Requires Java 21 and Maven.

```bash
cd backend/cargonaut
mvn clean verify
```

**Frontend:** Requires Node.js and npm.

```bash
cd frontend
npm ci
npm run dev
```

**Note:** Local certificates, database files, and uploaded profile images are excluded from this public repository. Running the full application locally may require additional configuration.
