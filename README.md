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

Die Anwendung verwendet die lokale MySQL-Datenbank `minishop5bk2`. Lege die Datenbank vor dem ersten Start an.
Spring Boot legt fehlende Tabellen aus [db/schema.sql](src/main/resources/db/schema.sql) an. Hibernate prüft anschließend die Zuordnung zum Java-Modell.
Vorhandene Tabellen werden dabei weiterverwendet. Eine ältere Datenbank mit abweichenden Spalten braucht eine separate Migration.

Die Tabelle `user_product` stammt aus der ursprünglichen SQL-Datei. Der Shop verwendet für Einkäufe `orders` und `order_items`.

Die beiden Basistabellen enthalten:

- `products`: `id`, `name`, `brand`, `price`, `madeIn`
- `users`: `id`, `firstname`, `lastname`, `gender`, `email`, `role`, `passwordHash`, `password`, `username`

Bei Benutzern speichert die Anwendung denselben BCrypt-Hash in `passwordHash` und `password`, da beide
Spalten in der vorhandenen Tabelle Pflichtfelder sind. Das Klartextpasswort wird nicht gespeichert.
`spring.jpa.hibernate.ddl-auto=validate` prüft das Schema beim Start, statt Tabellen automatisch
anzulegen oder umzubenennen. Für Produkte ist `products` die verwendete Tabelle; eine eventuell
vorhandene Tabelle `product` wird von der Anwendung nicht mehr verwendet.
