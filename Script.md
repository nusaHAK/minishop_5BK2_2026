# Präsentationsskript: MiniShop-Checkout

**Dauer:** genau 80 Minuten  
**Zielgruppe:** Personen ohne Java- oder Programmiererfahrung  
**Ziel:** Den Weg vom Datenbankeintrag bis zur bestätigten Bestellung nachvollziehbar erklären.

> **Vortragshinweis:** Die Abschnitte folgen der Reihenfolge der fachlichen Umsetzung: Datenbank und Verbindung, Kundenkonto, Produktkatalog und Warenkorb, Bestellung und Bestätigung. Danach kommen die später ergänzten Testdaten, Tests und die Vorführung. Die angegebenen Zeilen beziehen sich auf den aktuellen Stand der Dateien.

## Ablaufplan

| Zeit | Dauer | Thema |
|---|---:|---|
| 00:00–05:00 | 5 Min. | Begrüßung und Überblick |
| 05:00–14:00 | 9 Min. | Projekt, Datenbank und Verbindung |
| 14:00–30:00 | 16 Min. | Kundenkonto, Anmeldung und Schutz |
| 30:00–44:00 | 14 Min. | Produkte und Warenkorb |
| 44:00–62:00 | 18 Min. | Lieferadresse, Bestellung und Bestätigung |
| 62:00–67:00 | 5 Min. | Testdaten-Skript |
| 67:00–76:00 | 9 Min. | Tests und Live-Durchlauf |
| 76:00–80:00 | 4 Min. | Zusammenfassung und Fragen |
| **Gesamt** | **80 Min.** | |

## Vor dem Vortrag

- Projekt in VS Code öffnen; für die Vorführung MySQL und die Datenbank `minishop5BK2` starten.
- Optional die Testdaten mit [test-data-extension.sql](src/main/resources/db/test-data-extension.sql#L1) einspielen. Das Skript ist nicht Teil des automatischen App-Starts.
- Zum Starten im Projektordner PowerShell öffnen und ausführen:

  ```powershell
  $env:SPRING_PROFILES_ACTIVE = 'checkout'
  .\mvnw.cmd spring-boot:run
  ```

- Im Browser `http://localhost:8080/shop` öffnen.
- Nur Testkonten verwenden. Das Passwort `123` ist schwach und ausschließlich für die lokale Demo bestimmt.

## 1. Begrüßung und Überblick — 00:00–05:00 (5 Minuten)

### Sprechtext

„Heute gehen wir gemeinsam durch einen Mini-Onlineshop. Wir verfolgen dabei eine einzige Geschichte: Eine Person erstellt ein Konto, sucht ein Produkt aus, legt es in den Warenkorb und schickt eine Bestellung ab. Zum Schluss sehen wir, wo die Bestellung gespeichert wird.“

„Wir brauchen dafür keine Java-Kenntnisse. Ich erkläre die Fachbegriffe jeweils mit einem Vergleich:

- Eine **Datenbank** ist wie ein geordnetes Lager mit Tabellen.
- Eine **Klasse** ist hier ein Bauplan dafür, welche Informationen ein bestimmter Gegenstand hat.
- Ein **Controller** ist wie der Empfang: Er nimmt einen Klick oder ein Formular entgegen und entscheidet, wohin es geht.
- Ein **Service** enthält die Arbeitsregeln, zum Beispiel die Berechnung einer Summe.
- Ein **Repository** ist der Bibliotheksmitarbeiter, der Informationen in der Datenbank sucht oder ablegt.
- Eine **Vorlage** ist die Seite, die der Browser anzeigt.“

„Die vielen Dateien bedeuten also nicht automatisch viele sichtbare Funktionen. Die Dateien teilen die Arbeit in verständliche Zuständigkeiten auf. Während des Vortrags sehen wir immer wieder denselben Weg: Browser → Empfang → Regeln → Datenbank → Antwort an den Browser.“

### Einstieg für das Publikum

Frage: „Welche Informationen müsste ein Shop mindestens speichern, damit er weiß, wer etwas bestellt und was bestellt wurde?“

Erwartete Antworten sammeln: Kunde, Produkt, Menge, Preis, Lieferadresse und Bestellung.

### Dateien und Code-Orte

| Datei | Ort und Zweck |
|---|---|
| [MinishopApplication.java](src/main/java/at/hakspittal/minishop/MinishopApplication.java#L1) | Bestehender Einstiegspunkt der Anwendung, Zeilen 1–14. |
| [walkthrough.md](walkthrough.md#L1) | Begleitbeschreibung des Checkout-Ablaufs, Zeilen 1–147. |

## 2. Projekt, Datenbank und Verbindung — 05:00–14:00 (9 Minuten)

### Sprechtext

„Bevor der Shop Daten anzeigen kann, muss er wissen, welche Datenbank er benutzen soll. In der Datenbank liegen getrennte Tabellen, ähnlich wie Register in einem Ordner: `users` für Konten, `products` für Produkte, `orders` für Bestellungen und `order_items` für die einzelnen Produkte einer Bestellung.“

„Die Entity-Klassen beschreiben das Datenbankschema. Beim Start erzeugt Hibernate daraus fehlende Tabellen und Spalten in der bereits angelegten MySQL-Datenbank `minishop5BK2`. Dafür verwenden wir `ddl-auto=update`, damit vorhandene Tabellen und Datensätze nicht bei jedem Start gelöscht werden. Der Empfängername ist ebenfalls als Feld in der Entity für Lieferadressen beschrieben.“

„Die Datei `application.properties` und das Profil `checkout` verweisen beide auf `minishop5BK2`. Hibernate braucht trotzdem eine Verbindung zu diesem MySQL-Schema; die Datenbank selbst muss bereits auf dem Server angelegt sein.“

„In der Maven-Datei steht außerdem, welche Java-Version das Projekt verwendet. Maven ist das Bauwerkzeug, das die Anwendung und ihre Bibliotheken zusammenstellt.“

### Erklärung an der Datei

1. Zeige Entity-Klassen wie `ShippingAddress.java` und erkläre, dass deren JPA-Annotationen die Tabellen- und Spaltenstruktur beschreiben.
2. Zeige `spring.jpa.hibernate.ddl-auto=update` und die Datenbankadresse in beiden Eigenschaften-Dateien.
3. Erkläre: Hibernate erzeugt fehlende Tabellen/Spalten; das MySQL-Schema selbst muss bereits angelegt und erreichbar sein.

### Dateien und Code-Orte

| Datei | Ort und Zweck |
|---|---|
| [ShippingAddress.java](src/main/java/at/hakspittal/minishop/entity/ShippingAddress.java#L11) | JPA-Abbildung der Lieferadresse einschließlich `recipientName`; Hibernate verwendet diese Entity beim Schemaabgleich. |
| [application.properties](src/main/resources/application.properties#L1) | Normale Anwendungs- und Datenbankeinstellungen; Datenbankadresse und Hibernate-Schemaabgleich. |
| [application-checkout.properties](src/main/resources/application-checkout.properties#L1) | Checkout-Datenbankadresse; Hibernate-Schemaabgleich und Sitzungscookie-Einstellungen. |
| [pom.xml](pom.xml#L25) | Java-Version `25` in Zeile 30; vorhandene Spring-, Datenbank- und Testbibliotheken sind in Zeilen 33–62 eingetragen. |

### Übergang

„Jetzt kann die Anwendung mit der richtigen Datenbank sprechen. Als Nächstes braucht sie eine Person, die sich anmelden darf.“

## 3. Kundenkonto, Anmeldung und Schutz — 14:00–30:00 (16 Minuten)

### Sprechtext

„Ein Kundenkonto besteht aus mehreren Angaben. Das Benutzerkonto wird in `User.java` beschrieben. Diese Klasse ist wie ein Formular mit festen Feldern: Vorname, Nachname, E-Mail, Rolle und Passwort-Hash. Ein Hash ist kein lesbares Passwort, sondern ein berechneter Prüfwert.“

„Das Registrierungsformular prüft zuerst die Eingaben. Beispielsweise muss die E-Mail wie eine E-Mail aussehen, und ein neu registriertes Passwort muss mindestens zwölf Zeichen lang sein. Danach sucht das Repository, ob die E-Mail bereits vorhanden ist. Der Service erstellt das Konto und lässt das Passwort vor dem Speichern hashen.“

„Beim Anmelden wird das eingegebene Passwort nicht mit einem gespeicherten Klartext verglichen. Stattdessen wird geprüft, ob es zum gespeicherten Hash passt. Für jede neu registrierte Person erzeugt der Hasher einen zufälligen Zusatzwert, den sogenannten Salt. Das erschwert es, vorberechnete Passwortlisten wiederzuverwenden.“

„Nach erfolgreicher Anmeldung merkt sich die Anwendung die Benutzer-ID in der Sitzung. Eine Sitzung ist ein vorübergehender Platz, an dem der Server merkt: Diese Browser-Verbindung gehört zu dieser angemeldeten Person.“

„Zusätzlich gibt es CSRF-Schutz. Das ist ein zufälliger Formularschlüssel. Bei Aktionen, die Daten ändern – zum Beispiel Anmeldung, Registrierung oder Abmeldung – prüft der Server, ob der Schlüssel zur Sitzung gehört. Damit sollen fremde Webseiten keine ungewollten Aktionen im Namen der angemeldeten Person auslösen.“

„Der Anmelde-Interceptor ist eine Türkontrolle für Bestellseiten. Er prüft, ob eine Benutzer-ID in der Sitzung liegt. Ohne Anmeldung wird die Person zur Anmeldung geleitet.“

### Ablauf gemeinsam nachverfolgen

1. Im Browser die Registrierungsseite öffnen.
2. Formulardaten eingeben und absenden.
3. In `AuthController` zeigen, dass der Eingang des Formulars an `AuthService` weitergegeben wird.
4. In `PasswordHashService` zeigen, dass das Passwort vor dem Speichern verarbeitet wird.
5. In `LoginInterceptor` zeigen, dass Bestellseiten nur mit Anmeldung erreichbar sind.

### Dateien und Code-Orte

| Datei | Ort und Zweck |
|---|---|
| [User.java](src/main/java/at/hakspittal/minishop/entity/User.java#L12) | Benutzerfelder und Datenbankzuordnung, Zeilen 12–104. |
| [UserRepository.java](src/main/java/at/hakspittal/minishop/repository/UserRepository.java#L1) | Datenbankzugriffe für Benutzer und E-Mail-Suche, Zeilen 1–13. |
| [RegistrationForm.java](src/main/java/at/hakspittal/minishop/form/RegistrationForm.java#L6) | Registrierungsfelder und Eingabeprüfungen, Zeilen 6–65. |
| [LoginForm.java](src/main/java/at/hakspittal/minishop/form/LoginForm.java#L6) | E-Mail und Passwort für die Anmeldung, Zeilen 6–37. |
| [PasswordHashService.java](src/main/java/at/hakspittal/minishop/service/PasswordHashService.java#L14) | Hash erzeugen, prüfen und intern ableiten, besonders Zeilen 22–68. |
| [AuthService.java](src/main/java/at/hakspittal/minishop/service/AuthService.java#L14) | Konto suchen, registrieren, anmelden und Sitzungsbenutzer laden, Zeilen 14–69. |
| [CsrfTokenService.java](src/main/java/at/hakspittal/minishop/service/CsrfTokenService.java#L12) | CSRF-Token erzeugen und prüfen, Zeilen 12–45. |
| [AuthController.java](src/main/java/at/hakspittal/minishop/controller/AuthController.java#L20) | Anmelde-, Registrierungs- und Abmeldewege; Routen und Methoden, Zeilen 35–110. |
| [LoginInterceptor.java](src/main/java/at/hakspittal/minishop/config/LoginInterceptor.java#L10) | Prüft die Anmeldung vor geschützten Anfragen, Zeilen 10–26. |
| [WebConfig.java](src/main/java/at/hakspittal/minishop/config/WebConfig.java#L8) | Schaltet die Türkontrolle für `/order/**` ein, Zeilen 8–22. |
| [login.html](src/main/resources/templates/auth/login.html#L1) | Anmeldeformular und Anzeige von Eingabefehlern, Zeilen 1–27. |
| [register.html](src/main/resources/templates/auth/register.html#L1) | Registrierungsformular und Eingabefehler, Zeilen 1–29. |

### Verständnisfrage

„Warum speichert man nicht einfach das Passwort selbst?“

Antwort: Falls jemand unberechtigt die Datenbank liest, soll dort nicht unmittelbar das verwendbare Passwort stehen.

## 4. Produkte und Warenkorb — 30:00–44:00 (14 Minuten)

### Sprechtext

„Die Produktliste liest Produkte aus der Tabelle `products`. `CatalogProduct` beschreibt, wie eine Zeile dieser Tabelle in der Anwendung aussieht: Produkt-ID, Name, Marke und Preis. Das Repository stellt die Abfrage bereit. Der Shop-Controller fragt die Produkte ab und gibt sie an die Shop-Seite weiter.“

„Vielleicht fällt auf, dass es auch eine Klasse namens `Product` gibt. Sie gehört zur vorhandenen Produktverwaltung. `CatalogProduct` bindet dagegen gezielt die Tabelle `products` an den neuen Einkaufsablauf an. Zwei Namen bedeuten hier also zwei Aufgaben, nicht zwei Produktlisten auf der Seite.“

„Der Warenkorb speichert zunächst nur Produktnummern und Mengen in der Sitzung. Das ist wie ein Zettel, den der Server für diesen Browser aufbewahrt. Der Warenkorb ist noch keine Bestellung. Eine Bestellung entsteht erst später, wenn die Person den Checkout abschickt.“

„Der Service prüft, dass ein Produkt wirklich vorhanden ist, lädt Name und Preis aus der Datenbank und berechnet den Zeilenbetrag. Für Geld verwendet der Code `BigDecimal`, eine Art exaktes Zahlenformat für Beträge. So vermeiden wir typische Rundungsfehler von normalen Kommazahlen.“

„Pro Produkt sind höchstens 99 Stück im Warenkorb erlaubt. Auf der Shop-Seite gibt es einen Knopf zum Hinzufügen; im Warenkorb kann die Person eine Produktzeile entfernen.“

### Live-Demo

1. `/shop` öffnen und ein Produkt auswählen.
2. „In den Warenkorb“ drücken.
3. Produkt, Menge, Einzelpreis und Zeilensumme auf `/cart` zeigen.
4. Zurück zum Shop gehen und erklären, dass die Produktliste aus der Datenbank kommt, der aktuelle Warenkorb aber in der Sitzung liegt.

### Dateien und Code-Orte

| Datei | Ort und Zweck |
|---|---|
| [CatalogProduct.java](src/main/java/at/hakspittal/minishop/entity/CatalogProduct.java#L9) | Abbildung der Produktspalten, Zeilen 9–53. |
| [CatalogProductRepository.java](src/main/java/at/hakspittal/minishop/repository/CatalogProductRepository.java#L1) | Produktabfragen, Zeilen 1–8. |
| [ShoppingCart.java](src/main/java/at/hakspittal/minishop/entity/ShoppingCart.java#L5) | Mengen pro Produkt speichern, ändern und entfernen, Zeilen 5–39. |
| [CartService.java](src/main/java/at/hakspittal/minishop/service/CartService.java#L15) | Produkte prüfen, Warenkorbzeilen und Gesamtsumme berechnen, Zeilen 15–79. |
| [CartItemView.java](src/main/java/at/hakspittal/minishop/view/CartItemView.java#L5) | Anzeigedaten für eine Warenkorbzeile, Zeilen 5–54. |
| [ShopController.java](src/main/java/at/hakspittal/minishop/controller/ShopController.java#L19) | Shop, Hinzufügen, Warenkorb und Entfernen, Zeilen 19–79. |
| [shop_list.html](src/main/resources/templates/shop/shop_list.html#L1) | Produktliste und Hinzufügen-Formular, besonders Zeilen 10–30. |
| [cart.html](src/main/resources/templates/shop/cart.html#L1) | Warenkorb, Mengen, Summen und Entfernen, besonders Zeilen 10–35. |

### Übergang

„Im Warenkorb sind die Artikel ausgewählt, aber die Bestellung ist noch nicht dauerhaft gespeichert. Dafür brauchen wir nun die Lieferadresse und den letzten Bestellschritt.“

## 5. Lieferadresse, Bestellung und Bestätigung — 44:00–62:00 (18 Minuten)

### Sprechtext

„Der Checkout fragt die Lieferadresse ab: Empfänger, Straße, Hausnummer, Postleitzahl, Ort und Land. Das Formular kontrolliert, ob Pflichtfelder ausgefüllt sind und ob die Texte in die vorgesehenen Datenbankfelder passen.“

„Beim Absenden läuft die Anfrage durch den Order-Controller. Der Controller prüft zuerst den CSRF-Schlüssel und ob der Warenkorb etwas enthält. Danach übergibt er die Arbeit an den Order-Service.“

„Der Service arbeitet wie eine Checkliste: Er lädt den angemeldeten Kunden, speichert die Lieferadresse, speichert eine Bestellung und legt für jedes Produkt eine Bestellposition an. Die Bestellposition enthält Menge und Preis zum Kaufzeitpunkt. Wenn ein Produkt morgen teurer wird, bleibt auf der alten Bestellung trotzdem der damalige Preis stehen.“

„Die zusammengehörigen Speichervorgänge laufen in einer Transaktion. Das ist wie ein Paket: Entweder werden alle Teile gespeichert oder bei einem Fehler wird das Paket zurückgenommen. So vermeiden wir zum Beispiel eine Bestellung ohne Adresse oder ohne Positionen.“

„Eine Bestellung hat mehrere Produktpositionen. Die Klasse `OrderProductId` bildet den Schlüssel aus Bestellnummer und Produktnummer. Das stellt sicher, dass eine bestimmte Produktposition einer bestimmten Bestellung zugeordnet wird.“

„Nach dem Speichern wird der Warenkorb geleert. Die Bestätigungsseite zeigt Bestellnummer, Adresse, Produkte, damalige Einzelpreise und Gesamtbetrag. Vor dem Anzeigen wird nochmals geprüft, ob die Bestellung wirklich dem angemeldeten Kunden gehört.“

### Live-Demo

1. Im Warenkorb „Zur Kasse“ auswählen.
2. Empfänger und Adresse ausfüllen.
3. Bestellung absenden.
4. Bestellnummer, Lieferadresse und gespeicherte Preise auf der Bestätigungsseite zeigen.
5. Betonen: Es findet keine echte Zahlung statt; der Status ist `pending`.

### Dateien und Code-Orte

| Datei | Ort und Zweck |
|---|---|
| [CheckoutForm.java](src/main/java/at/hakspittal/minishop/form/CheckoutForm.java#L6) | Lieferadressfelder und Prüfregeln, Zeilen 6–91. |
| [ShippingAddress.java](src/main/java/at/hakspittal/minishop/entity/ShippingAddress.java#L11) | Lieferadresse einschließlich Empfängername, Zeilen 11–105. |
| [ShippingAddressRepository.java](src/main/java/at/hakspittal/minishop/repository/ShippingAddressRepository.java#L1) | Adresse speichern und laden, Zeilen 1–8. |
| [Order.java](src/main/java/at/hakspittal/minishop/entity/Order.java#L13) | Bestellung, Kunde, Datum, Zahlungsstatus und Lieferadresse, Zeilen 13–86. |
| [OrderRepository.java](src/main/java/at/hakspittal/minishop/repository/OrderRepository.java#L1) | Bestellung speichern und laden, Zeilen 1–8. |
| [OrderProductId.java](src/main/java/at/hakspittal/minishop/entity/OrderProductId.java#L10) | Zusammengesetzter Schlüssel aus Bestell- und Produkt-ID, Zeilen 10–59. |
| [OrderProduct.java](src/main/java/at/hakspittal/minishop/entity/OrderProduct.java#L12) | Menge, Produkt, Bestellung und Preis-Momentaufnahme, Zeilen 12–90. |
| [OrderProductRepository.java](src/main/java/at/hakspittal/minishop/repository/OrderProductRepository.java#L1) | Bestellpositionen speichern und nach Bestellung suchen, Zeilen 1–14. |
| [OrderService.java](src/main/java/at/hakspittal/minishop/service/OrderService.java#L24) | Bestellung innerhalb einer Transaktion speichern und Bestätigung laden, Zeilen 24–122. |
| [OrderController.java](src/main/java/at/hakspittal/minishop/controller/OrderController.java#L27) | Formular anzeigen, Bestellung absenden und Bestätigung öffnen, Zeilen 27–101. |
| [OrderItemView.java](src/main/java/at/hakspittal/minishop/view/OrderItemView.java#L5) | Eine gespeicherte Bestellposition für die Anzeige, Zeilen 5–39. |
| [OrderConfirmationView.java](src/main/java/at/hakspittal/minishop/view/OrderConfirmationView.java#L7) | Datenpaket für die Bestätigungsseite, Zeilen 7–55. |
| [order_form.html](src/main/resources/templates/order/order_form.html#L1) | Warenkorb, Lieferadresse und Bestellknopf, besonders Zeilen 10–56. |
| [order_confirm.html](src/main/resources/templates/order/order_confirm.html#L1) | Gespeicherte Bestellbestätigung, besonders Zeilen 10–31. |

## 6. Testdaten-Skript — 62:00–67:00 (5 Minuten)

### Sprechtext

„Für eine Vorführung ist es praktisch, nicht erst alle Produkte und Konten einzeln eintragen zu müssen. Das zusätzliche SQL-Skript legt deshalb 100 Testprodukte und 100 Testkonten an. SQL ist hier die Sprache, mit der wir der Datenbank sagen, welche Datensätze sie anlegen soll.“

„Die Produkte bekommen IDs im Bereich 900001 bis 900100. Die Testkonten heißen `testuser001@example.test` bis `testuser100@example.test`. Für diese lokalen Testkonten gilt das Passwort `123`. Auch hier wird nicht das Klartextpasswort abgelegt, sondern ein passender Passwort-Hash.“

„Wichtig: Das Skript läuft nicht automatisch. Es muss in der Entwicklungsdatenbank ausgeführt werden. Das schwache Testpasswort darf nicht für echte Konten oder eine veröffentlichte Anwendung verwendet werden. Die normale Registrierung verlangt mindestens zwölf Zeichen; die kurzen Zugangsdaten sind ausschließlich für die vorbereiteten Testkonten gedacht.“

### Dateien und Code-Orte

| Datei | Ort und Zweck |
|---|---|
| [test-data-extension.sql](src/main/resources/db/test-data-extension.sql#L1) | Datenbankauswahl und Produkterzeugung, Zeilen 1–26; Testbenutzer und Passwort-Hash, Zeilen 28–48. |
| [PasswordHashService.java](src/main/java/at/hakspittal/minishop/service/PasswordHashService.java#L22) | Das Format des gespeicherten Testpasswort-Hashes entspricht der Prüflogik in Zeilen 22–68. |
| [RegistrationForm.java](src/main/java/at/hakspittal/minishop/form/RegistrationForm.java#L10) | Mindestlänge für neu registrierte Passwörter steht an der Passwortprüfung, Zeilen 22–25. |

### Demo-Aussage

„Wenn die Seite `Es sind noch keine Produkte im Katalog vorhanden` anzeigt, ist die Anwendung zwar erreichbar, aber die Tabelle `products` ist leer oder die Anwendung zeigt auf eine andere Datenbank.“

## 7. Tests und Live-Durchlauf — 67:00–76:00 (9 Minuten)

### Sprechtext

„Ein Test ist eine automatische Probe. Anstatt jedes Mal alles von Hand zu klicken, lässt die Anwendung wiederholt prüfen, ob wichtige Abläufe funktionieren.“

„Der erste neue Integrationstest prüft die Speicherung einer Bestellung und ihrer Adresse. Der zweite spielt einen Kundenweg über die Web-Anfragen durch: registrieren, Produkt auswählen, bestellen und Bestätigung anzeigen. Integrationstest bedeutet, dass mehrere Teile gemeinsam geprüft werden – ähnlich wie eine Generalprobe mit echten Stationen.“

„Die Tests schreiben Testdaten und rollen die Teständerungen nach dem Test zurück. So sollen die Proben nicht dauerhaft in der Datenbank liegen bleiben.“

### Live-Durchlauf

1. Zeige die Anwendung unter `http://localhost:8080/shop`.
2. Verfolge einmal die Produktliste und den Warenkorb.
3. Öffne die Registrierung und erkläre die Eingabeprüfungen.
4. Gehe, wenn die Demo-Daten verfügbar sind, bis zur Bestellbestätigung.
5. Zeige danach kurz die passenden Testmethoden.

### Tests und Code-Orte

| Datei | Ort und Zweck |
|---|---|
| [CheckoutFlowIntegrationTest.java](src/test/java/at/hakspittal/minishop/controller/CheckoutFlowIntegrationTest.java#L49) | Testet den Ablauf von Registrierung bis Bestätigung; Methode in Zeilen 49–110. |
| [OrderServiceIntegrationTest.java](src/test/java/at/hakspittal/minishop/service/OrderServiceIntegrationTest.java#L51) | Prüft gespeicherte Bestellung, Adresse und Preis; Methode in Zeilen 51–91. |
| [MinishopApplicationTests.java](src/test/java/at/hakspittal/minishop/MinishopApplicationTests.java#L1) | Bestehender Test, der prüft, ob der Spring-Anwendungskontext startet. |
| [walkthrough.md](walkthrough.md#L112) | Beschreibt die Integrationstests und das dokumentierte Ergebnis, Zeilen 112–123. |

### Testbefehl

Im Projektordner:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'checkout'
.\mvnw.cmd test -q
```

In der aktuellen Arbeitsumgebung lief der Testlauf erfolgreich durch.

## 8. Zusammenfassung und Fragen — 76:00–80:00 (4 Minuten)

### Sprechtext

„Wir haben den Weg vom Browser bis zur Datenbank und zurück gesehen:

1. Die Datenbank stellt Tabellen für Benutzer, Produkte und Bestellungen bereit.
2. Die Anmeldung identifiziert den Kunden und schützt Bestellseiten.
3. Der Warenkorb merkt sich die Auswahl zunächst in der Sitzung.
4. Beim Absenden werden Adresse, Bestellung und Produktzeilen zusammen gespeichert.
5. Die Bestätigung zeigt die Bestellung mit den Preisen zum Kaufzeitpunkt.“

„Die Aufteilung in viele Dateien folgt der Aufteilung der Aufgaben: Daten beschreiben, Regeln ausführen, Anfragen entgegennehmen und Seiten anzeigen. Dadurch muss ein Bildschirm nicht selbst Datenbankregeln oder Passwortprüfung implementieren.“

„Eine Grenze der Demo: Es gibt keine echte Zahlungsabwicklung. Der Zahlungsstatus wird auf `pending` gesetzt. Die vorbereiteten Testkonten sind nur für eine lokale Vorführung gedacht.“

### Abschlussfragen

- „An welcher Stelle wird aus dem Warenkorb eine dauerhafte Bestellung?“
- „Warum speichert die Bestellposition den Preis nochmals?“
- „Welche Aufgaben übernimmt ein Repository im Vergleich zu einem Controller?“

## Referenz: Projektstruktur der vorgestellten Ergänzungen

```text
src/
├─ main/
│  ├─ java/at/hakspittal/minishop/
│  │  ├─ config/       LoginInterceptor, WebConfig
│  │  ├─ controller/  AuthController, ShopController, OrderController
│  │  ├─ entity/      User, CatalogProduct, ShoppingCart, Order, OrderProduct, ShippingAddress
│  │  ├─ form/        RegistrationForm, LoginForm, CheckoutForm
│  │  ├─ repository/  Datenbankzugriffe für Konten, Produkte und Bestellungen
│  │  ├─ service/     Auth, CSRF, Passwort, Warenkorb und Bestellung
│  │  └─ view/        Datenpakete für Warenkorb und Bestätigungsseiten
│  └─ resources/
│     ├─ db/          checkout-extension.sql, test-data-extension.sql
│     ├─ templates/   auth/, shop/, order/
│     └─ application*.properties
└─ test/java/at/hakspittal/minishop/
   ├─ controller/     CheckoutFlowIntegrationTest
   └─ service/        OrderServiceIntegrationTest
```

**Zusätzliche Änderungen:** [pom.xml](pom.xml#L30) setzt die Java-Zielversion auf 25; [application.properties](src/main/resources/application.properties#L3) verweist auf `minishop5bk2`. Die kommentierten Java-Dateien sind in den Abschnitten oben aufgeführt. Die ergänzenden Projekthinweise stehen in [walkthrough.md](walkthrough.md#L1).
