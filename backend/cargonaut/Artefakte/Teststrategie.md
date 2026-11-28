# Teststrategie

## Einleitung
Diese Teststrategie beschreibt den Ansatz, den wir für das Testen des Projekts verfolgt haben. Ursprünglich hatten wir geplant, eine umfassende Testabdeckung durch automatisierte Tests sicherzustellen. Aufgrund des Umfangs des Projekts konnten wir jedoch nur eine begrenzte Anzahl automatisierter Tests umsetzen. Stattdessen haben wir uns entschieden, manuelle Tests mit Postman durchzuführen.

## Testansatz
1. **Geplante Teststrategie**
    - Ursprünglich war vorgesehen, für alle zentralen Funktionen automatisierte Tests zu schreiben.
    - Die Testfälle sollten Unit-Tests, Integrationstests und API-Tests umfassen.

2. **Umgesetzte Tests**
    - Aufgrund des Zeitaufwands und der Komplexität des Projekts konnten wir nur einige automatisierte Tests implementieren.
    - Die Haupttests wurden manuell mit **Postman** durchgeführt, um die Funktionalität der API zu überprüfen.

3. **Manuelle Tests mit Postman**
    - Wir haben verschiedene API-Endpunkte mit Postman getestet, indem wir **korrekte Eingaben gespeichert** und anschließend manuell verschiedene Fehlerfälle getestet haben.
    - Die Fehlerfälle wurden durch bewusste Falscheingaben geprüft, jedoch nicht als automatisierte Tests oder Postman-Skripte hinterlegt.
    - Die getesteten Szenarien umfassten u. a. Erfolgsfälle, Fehlerszenarien und Authentifizierung.

## Testartefakte
- Die exportierte **Postman-Sammlung** wurde als Artefakt gespeichert, enthält jedoch nur die korrekten Anfragen und keine expliziten Fehlerfälle.
- Die Fehlerfälle wurden ausschließlich manuell getestet und sind nicht in der Postman-Datei dokumentiert.