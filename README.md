Übungsbeispiel Mini-Shop (Spring Boot Anwendung mit einfachen CRUD-Operationen)

## Sicherheit

Die Registrierung erstellt nur Benutzer mit der Rolle CUSTOMER. Es gibt keine öffentliche Admin-Registrierung.

Für einen lokalen Admin wird kein festes Passwort in den Quellcode geschrieben. Der verantwortliche Entwickler kann einen
Administrator außerhalb des öffentlichen Registrierungsformulars über einen einmaligen Datenbank-/Testvorgang mit einem
zufälligen Passwort und dem Passwort-Hash von BCrypt erstellen.

## Aktuellen Benutzer ermitteln

In einem Controller kann der Name des angemeldeten Benutzers aus dem Spring-Security-Kontext gelesen werden:

```java
Authentication authentication =
        SecurityContextHolder.getContext().getAuthentication();
String username = authentication.getName();
```

## Datenbank

Die Anwendung verwendet die Datenbank `minishop5bk2`. Die Entities sind auf die vorhandenen Tabellen
`products` und `users` abgebildet:

- `products`: `id`, `name`, `brand`, `price`, `madeIn`
- `users`: `id`, `firstname`, `lastname`, `gender`, `email`, `role`, `passwordHash`, `password`, `username`

Bei Benutzern speichert die Anwendung denselben BCrypt-Hash in `passwordHash` und `password`, da beide
Spalten in der vorhandenen Tabelle Pflichtfelder sind. Das Klartextpasswort wird nicht gespeichert.
`spring.jpa.hibernate.ddl-auto=validate` prüft das Schema beim Start, statt Tabellen automatisch
anzulegen oder umzubenennen. Für Produkte ist `products` die verwendete Tabelle; eine eventuell
vorhandene Tabelle `product` wird von der Anwendung nicht mehr verwendet.
