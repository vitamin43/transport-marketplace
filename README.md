# Cargonaut

Hochschulprojekt aus dem Modul **Konzepte moderner Softwareentwicklung** an der Technischen Hochschule Mittelhessen. Cargonaut ist eine Full-Stack-Webanwendung für Transportangebote und -anfragen mit Nutzerverwaltung, Nachrichten und Bewertungen. Das Projekt wurde **im Team** entwickelt. Dieses Repository dient als Einblick in die eingesetzten Technologien, die Softwarestruktur und die Testprozesse.

## Technologien

| Backend | Frontend | Qualitätssicherung |
|---|---|---|
| Java 21, Spring Boot 3.3, Spring Security, H2, Maven | React, TypeScript, Vite, Bootstrap | JUnit 5, Spring Boot Test, MockMvc, Mockito, Postman, GitLab CI/CD |

## Projektstruktur

- `backend/cargonaut/` – Spring-Boot-Anwendung und automatisierte Tests
- `backend/cargonaut/src/test/` – JUnit-/Spring-Boot-Tests
- `backend/cargonaut/Artefakte/Teststrategie.md` – ursprüngliche Teststrategie
- `backend/cargonaut/Artefakte/Postman API request collections/` – manuelle API-Testfälle
- `backend/.gitlab-ci.yml` – ursprüngliche GitLab-CI-Konfiguration
- `.github/workflows/backend-ci.yml` – ergänzter GitHub-Actions-Workflow
- `frontend/` – React-Anwendung

## Tests und Continuous Integration

Im Backend liegen automatisierte Registrierungstests mit **JUnit, Spring Boot Test, MockMvc und Mockito** sowie ein Anwendungskontext-Test. Weitere API-Anfragen wurden im Projekt mit **Postman** geprüft; die ursprüngliche Teststrategie dokumentiert die Aufteilung zwischen automatisierten und manuellen Tests.

Die vorhandene **GitLab-CI-Konfiguration** zeigt den ursprünglichen automatisierten Maven-Build und Testlauf. Für die öffentliche Präsentation wurde ergänzend eine **GitHub Action** erstellt, die bei Pushes und Pull Requests mit Java 21 `mvn clean verify` ausführt. Die GitHub Action ist eine Ergänzung für dieses Repository, nicht Teil des ursprünglichen Hochschulprojekts.

### Backend lokal bauen und testen

Voraussetzung: Java 21 und Maven.

```bash
cd backend/cargonaut
mvn clean verify
```

### Frontend starten

Voraussetzung: Node.js und npm.

```bash
cd frontend
npm ci
npm run dev
```

Die Anwendung wurde ursprünglich mit lokaler TLS-Konfiguration betrieben. Für die öffentliche Version sind die privaten Zertifikate und lokalen Daten entfernt; die Vite-Entwicklungsumgebung startet ohne HTTPS. Für eine vollständig integrierte lokale Nutzung können weitere Konfigurationsanpassungen erforderlich sein.
