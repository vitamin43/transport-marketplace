# Transport Marketplace – Full-Stack Web Application

Full-Stack-Webanwendung zur Vermittlung von Transportangeboten und -anfragen. Entwickelt als Hochschulprojekt im Team.

## Tech-Stack

| Bereich | Technologien |
|---|---|
| Backend | Java 21, Spring Boot, Spring Security, Maven |
| Frontend | React, TypeScript, Vite, Bootstrap |
| Datenbank | H2 |
| Testing | JUnit 5, Mockito, MockMvc, Postman |
| CI/CD | GitLab CI, GitHub Actions |

## Testing & CI/CD

Im Projekt wurden automatisierte Backend-Tests und manuelle API-Tests eingesetzt.

- **JUnit & MockMvc:** Automatisierte Tests für Registrierung und Eingabevalidierung
- **Mockito:** Simulation von Abhängigkeiten innerhalb der Tests
- **Postman:** Manuelle Überprüfung der REST-API
- **GitLab CI:** Automatisierter Backend-Build und Testlauf
- **GitHub Actions:** Automatisierte Ausführung von Build und Tests bei Pushes und Pull Requests

**Technische Einblicke:**

- [Backend-Tests](backend/cargonaut/src/test/)
- [Teststrategie](backend/cargonaut/Artefakte/Teststrategie.md)
- [GitLab-CI-Konfiguration](backend/.gitlab-ci.yml)
- [GitHub-Actions-Workflow](.github/workflows/backend-ci.yml)

## Projektstruktur

```text
backend/
  cargonaut/       Spring-Boot-Anwendung
frontend/          React-Anwendung
.github/workflows/ CI-Konfiguration
```

## Lokal ausführen

**Backend**

Voraussetzungen: Java 21 und Maven.

```bash
cd backend/cargonaut
mvn clean verify
```

**Frontend**

Voraussetzungen: Node.js und npm.

```bash
cd frontend
npm ci
npm run dev
```

**Hinweis:** Die ursprünglichen lokalen Zertifikate und Datenbankdateien sind nicht Bestandteil des öffentlichen Repositories. Für den vollständig integrierten Betrieb können zusätzliche lokale Konfigurationen erforderlich sein.
