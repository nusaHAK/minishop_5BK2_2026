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

## Team 6 – GitHub-Login und Testzahlung

**Branch:** `feature/team6/erik-jonas`, ausgehend von Team 5. Für den lokalen Start ist Java 25 erforderlich.

### Lokal starten

1. Im XAMPP-Manager MySQL starten und eine leere Datenbank `minishop5bk2` anlegen.
2. Falls du die Datenbank aus dem **ursprünglichen Schul-Dump** weiterverwenden willst, wähle sie in phpMyAdmin aus und importiere nach einem Backup einmalig [upgrade-school-dump.sql](src/main/resources/db/upgrade-school-dump.sql). Setze `MINISHOP_DB_URL` bei Bedarf auf den exakten Datenbanknamen aus phpMyAdmin, etwa `jdbc:mysql://localhost:3306/minishop5BK2`. Bestehende Team-5-Datenbanken benötigen diesen Import nicht. Vorhandene BCrypt-Hashes werden übernommen.
3. Im Projektordner `./mvnw spring-boot:run` ausführen und [http://localhost:8080](http://localhost:8080) öffnen. Wenn der Port belegt ist, etwa `MINISHOP_PORT=8081 ./mvnw spring-boot:run` verwenden. Unter Windows heißt der Wrapper `mvnw.cmd`.
4. Als Kunde registrieren. Leere Demo-Datenbanken kannst du für die Übung mit einem Artikel befüllen.

   ```sql
   INSERT INTO products (name, brand, price, madeIn)
   VALUES ('Notizbuch', 'MiniShop', 7.50, 'Österreich');
   ```

5. Produkt in den Warenkorb legen, Lieferadresse ausfüllen und die Bestellung speichern. **Zahlung simulieren** setzt die Bestellung auf `dummy_paid`. **Meine Bestellungen** führt zu einer gespeicherten Bestellung zurück.

### GitHub OAuth2 aktivieren

1. In GitHub unter **Settings → Developer settings → OAuth Apps** eine OAuth App für den lokalen Shop anlegen.
2. Bei Port 8081 als Homepage `http://localhost:8081` und als Callback `http://localhost:8081/login/oauth2/code/github` eintragen. Im Browser für die ganze Anmeldung denselben Hostnamen und Port verwenden.
3. `GITHUB_CLIENT_ID` und `GITHUB_CLIENT_SECRET` in der Run-Konfiguration der IDE als Umgebungsvariablen setzen. Das Profil `github` über `SPRING_PROFILES_ACTIVE=github` aktivieren. Dann die Anwendung neu starten.
4. Über **Mit GitHub anmelden** anmelden. Beim ersten Login entsteht ein MiniShop-Kundenkonto mit `ROLE_CUSTOMER`. Weitere Anmeldungen verwenden dieselbe GitHub-ID. Die bestehende Formularanmeldung bleibt verfügbar.

### Stripe-Sandbox aktivieren

Der lokale MiniShop lädt den Sandbox-Testschlüssel und das Signing Secret beim Start. Eine Stripe-Verbindung in ChatGPT stellt diese Werte dem Java-Prozess nicht bereit. Im Shop bleiben die externen Buttons sichtbar und sind ausführbar, sobald der jeweilige Dienst eingerichtet und die Anwendung neu gestartet wurde.

1. Im Stripe-Dashboard eine separate Sandbox wählen. In der Run-Konfiguration `STRIPE_TEST_KEY` mit einem Sandbox-Schlüssel für Checkout Sessions setzen. Unterstützte Präfixe sind `rk_test_` und `sk_test_`.
2. Mit derselben Sandbox die Stripe CLI autorisieren. Den lokalen Listener am Port deiner App starten.

   ```sh
   stripe listen --events checkout.session.completed,checkout.session.async_payment_succeeded,checkout.session.async_payment_failed --forward-to http://localhost:8081/stripe/webhook
   ```

3. Das vom Listener ausgegebene Signing Secret als `STRIPE_WEBHOOK_SECRET` in der Run-Konfiguration setzen. Den Listener während der Demo laufen lassen und den Shop neu starten. `MINISHOP_BASE_URL` ist standardmäßig `http://localhost` mit dem konfigurierten App-Port.
4. Eine neue Bestellung speichern und **Mit Stripe testen** wählen. Die Stripe-Testkarte `4242 4242 4242 4242`, ein zukünftiges Ablaufdatum und eine beliebige dreistellige Prüfziffer verwenden. Nach der Rückkehr gegebenenfalls **Status aktualisieren** wählen.
5. Die Seite zeigt **Zahlung erfolgreich (Stripe-Sandbox)**, sobald der signierte Webhook bestätigt ist. Ein Abbruch lässt die Bestellung offen und der Checkout kann fortgesetzt werden. Live-Schlüssel werden beim Start abgelehnt.

Die Umgebungsvariablen mit Secrets bleiben lokal. Für Tests ohne externe Konten reicht `./mvnw test`. Die Tests verwenden H2 und getrennte Testprofile.

### Google-Anmeldung aktivieren

Der MiniShop zeigt für GitHub und Google eine Kontoauswahl an. Bei einer bestehenden Sitzung könnt ihr dort das Konto auswählen. Der erste Login über einen Anbieter legt ein lokales Kundenkonto an.

1. In der Google Cloud Console unter **Google Auth Platform** ein Testprojekt mit OAuth-Zustimmungsbildschirm anlegen und einen OAuth-Client vom Typ **Webanwendung** erstellen.
2. Als autorisierte Weiterleitungs-URI `http://localhost:8081/login/oauth2/code/google` eintragen. Im Testmodus bei Bedarf das Demo-Konto in die Testnutzerliste aufnehmen.
3. `GOOGLE_CLIENT_ID` und `GOOGLE_CLIENT_SECRET` in der lokalen Startkonfiguration setzen und das Profil `google` aktivieren. Für beide Anbieter lautet der Wert von `SPRING_PROFILES_ACTIVE` beispielsweise `github,google`.
4. Den Shop neu starten. **Mit Google anmelden** und **Mit Google registrieren** starten denselben OpenID-Connect-Ablauf.
