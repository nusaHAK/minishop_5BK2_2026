# MiniShop-Checkout: Walkthrough

Diese Datei beschreibt die Ergänzungen in der Reihenfolge, in der der Ablauf ausgeführt wird. Hibernate erzeugt und aktualisiert die Tabellen im vereinbarten MySQL-Schema anhand der Entity-Klassen. Ein separates Skript kann lokale Testdaten ergänzen.

Die angegebenen Zeilen beziehen sich auf die Dateien in diesem Stand. In Java-Dateien bedeuten Import- und Package-Zeilen, zu welchem Bereich die Klasse gehört und welche verwendeten Typen eingebunden werden. Getter geben einen gespeicherten Wert zurück, Setter speichern einen übergebenen Wert.

## 1. Datenbank vorbereiten

### 1.1 Tabellen durch Hibernate erzeugen

**Ort:** Die Tabellenstruktur ist in den JPA-Entity-Klassen unter `src/main/java/at/hakspittal/minishop/entity` beschrieben.

Beim Anwendungsstart verbindet sich Spring mit der bereits angelegten MySQL-Datenbank `minishop5BK2`. Hibernate erzeugt die in den Entity-Klassen beschriebenen Tabellen und fehlenden Spalten automatisch (`spring.jpa.hibernate.ddl-auto=update`). Beziehungen wie Besteller, Lieferadresse und Bestellpositionen ergeben sich aus den JPA-Annotationen. Das Schema selbst und dessen Tabellen werden nicht mehr mit einer externen DDL-Datei vorbereitet.

Wichtig: Hibernate legt die Datenbank `minishop5BK2` nicht selbst im MySQL-Server an. Diese Datenbank muss vor dem Anwendungsstart vorhanden und erreichbar sein. `update` ergänzt fehlende Tabellen/Spalten und löscht keine vorhandenen Tabellen oder Datensätze.

### 1.2 Testdaten anlegen

**Ort:** [test-data-extension.sql](src/main/resources/db/test-data-extension.sql).

Nachdem Hibernate die Tabellen erzeugt hat, kann dieses Skript ausgeführt werden, um 100 Testprodukte und 100 Testbenutzer mit eindeutigen E-Mail-Adressen (`testuser001@example.test` bis `testuser100@example.test`) einzufügen. Für alle Testbenutzer lautet das Passwort `123412341234`; gespeichert wird ein zum Anwendungs-Hashformat passender PBKDF2-Hash, nicht das Klartextpasswort. Die festen Produkt-IDs liegen im Bereich 900001–900100. Das Skript kann erneut ausgeführt werden, ohne diese Testdatensätze zu duplizieren.

Dieses Passwort ist ausschließlich für lokale Entwicklungs- und Testdatenbanken gedacht.

### 1.3 Empfängername in der Lieferadresse speichern

**Ort:** [checkout-extension.sql](src/main/resources/db/checkout-extension.sql), Zeilen 1–5.

Die Datei dokumentiert eine frühere manuelle Schemaänderung und ist nicht mehr auszuführen. Das Feld `recipientName` ist in [ShippingAddress.java](src/main/java/at/hakspittal/minishop/entity/ShippingAddress.java#L11) als JPA-Spalte definiert; Hibernate ergänzt es beim Start mit `ddl-auto=update`, falls es fehlt. Der gespeicherte Empfängername bleibt damit Bestandteil der Lieferadresse.

### 1.4 Neues Anwendungsprofil für die richtige Datenbank

**Ort:** [application-checkout.properties](src/main/resources/application-checkout.properties), Zeilen 1–7.

Beide Anwendungskonfigurationen verwenden die vereinbarte Datenbank `minishop5BK2`. Hibernate bildet die Camel-Case-Spaltennamen wie `orderId` und `recipientName` entsprechend den Entity-Annotationen ab:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/minishop5BK2
spring.jpa.hibernate.ddl-auto=update
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
```

Die weiteren Zeilen geben den lokalen MySQL-Benutzer an und aktivieren `HttpOnly`- und `SameSite=Lax`-Eigenschaften für die Sitzungscookies. Der Modus `update` erzeugt fehlende Tabellen, ohne bestehende Tabellen beim Start zu löschen.

## 2. Kunde und Anmeldung

Ein Checkout ist nur mit einer Anmeldung möglich. Eine Kunden-E-Mail ist eindeutig; die Bestellung speichert anschließend die Datenbank-ID dieses Kunden. Passwörter werden vor dem Speichern mit PBKDF2 gehasht.

| Datei und Zeilen | Aufgabe |
|---|---|
| [User.java](src/main/java/at/hakspittal/minishop/entity/User.java#L1), Zeilen 1–90 | Bildet die vorhandene Tabelle `users` ab. `id`, Vorname, Nachname, E-Mail, Rolle und Passwort-Hash werden explizit den SQL-Spalten zugeordnet. Die eindeutige E-Mail-Adresse identifiziert den Kunden. |
| [UserRepository.java](src/main/java/at/hakspittal/minishop/repository/UserRepository.java#L1), Zeilen 1–12 | Bietet Datenbankzugriffe für `User`; `findByEmailIgnoreCase` sucht unabhängig von der Groß-/Kleinschreibung. |
| [RegistrationForm.java](src/main/java/at/hakspittal/minishop/form/RegistrationForm.java#L1), Zeilen 1–57 | Prüft Vorname, Nachname, E-Mail und Passwort bei der Registrierung. Ein Passwort muss mindestens 12 Zeichen lang sein. |
| [LoginForm.java](src/main/java/at/hakspittal/minishop/form/LoginForm.java#L1), Zeilen 1–33 | Enthält E-Mail und Passwort für die Anmeldung. |
| [PasswordHashService.java](src/main/java/at/hakspittal/minishop/service/PasswordHashService.java#L1), Zeilen 1–66 | Erzeugt pro Passwort einen zufälligen Salt, berechnet einen PBKDF2-HMAC-SHA-256-Hash und vergleicht Anmeldungen in konstanter Zeit. Das Passwort selbst wird nicht in der Datenbank gespeichert. |
| [AuthService.java](src/main/java/at/hakspittal/minishop/service/AuthService.java#L1), Zeilen 1–63 | Erstellt Kunden, prüft Zugangsdaten und lädt den angemeldeten Kunden anhand seiner ID aus der Sitzung. |
| [CsrfTokenService.java](src/main/java/at/hakspittal/minishop/service/CsrfTokenService.java#L1), Zeilen 1–43 | Erstellt ein zufälliges Formular-Token in der Sitzung und prüft es bei schreibenden Formularen. |
| [AuthController.java](src/main/java/at/hakspittal/minishop/controller/AuthController.java#L1), Zeilen 1–103 | Stellt `GET`/`POST /register`, `GET`/`POST /login` und `POST /logout` bereit. Nach erfolgreicher Anmeldung wird die Sitzungs-ID gewechselt. |
| [LoginInterceptor.java](src/main/java/at/hakspittal/minishop/config/LoginInterceptor.java#L1), Zeilen 1–25 | Prüft, ob eine Kunden-ID in der Sitzung liegt. Ohne Anmeldung wird auf `/login` umgeleitet. |
| [WebConfig.java](src/main/java/at/hakspittal/minishop/config/WebConfig.java#L1), Zeilen 1–20 | Aktiviert den Anmelde-Interceptor ausschließlich für `/order/**`. |
| [login.html](src/main/resources/templates/auth/login.html#L1), Zeilen 1–27 | Zeigt das Anmeldeformular mit CSRF-Token und Validierungsfehlern. |
| [register.html](src/main/resources/templates/auth/register.html#L1), Zeilen 1–29 | Zeigt das Registrierungsformular mit CSRF-Token und Feldprüfungen. |

Die Controller-Methode für das Registrieren prüft zuerst die E-Mail auf einen vorhandenen Kunden. Danach speichert der Service einen neuen Benutzer und meldet ihn an. Die Datenbank-Unique-Constraint auf `users.email` bleibt die zusätzliche Absicherung gegen doppelte E-Mail-Adressen.

## 3. Produktübersicht und Warenkorb

Der DDL-Datei zufolge liegen kaufbare Produkte in `products`. Der Warenkorb selbst liegt während des Einkaufs in der Sitzung; er wird erst beim Bestellen dauerhaft in `order_items` gespeichert.

| Datei und Zeilen | Aufgabe |
|---|---|
| [CatalogProduct.java](src/main/java/at/hakspittal/minishop/entity/CatalogProduct.java#L1), Zeilen 1–48 | Bildet `products` ab. Die ID ist `Integer`, passend zum SQL-Typ `INT`; Preise sind `BigDecimal`, passend zu `DECIMAL(10,2)`. |
| [CatalogProductRepository.java](src/main/java/at/hakspittal/minishop/repository/CatalogProductRepository.java#L1), Zeilen 1–8 | Liest Produkte aus `products`. |
| [ShoppingCart.java](src/main/java/at/hakspittal/minishop/entity/ShoppingCart.java#L1), Zeilen 1–34 | Hält Produkt-IDs und Mengen in der aktuellen Sitzung. Pro Produkt sind maximal 99 Stück erlaubt. |
| [CartService.java](src/main/java/at/hakspittal/minishop/service/CartService.java#L1), Zeilen 1–72 | Prüft Produkt-IDs, erstellt Warenkorbzeilen und berechnet Zeilen- und Gesamtsummen. |
| [CartItemView.java](src/main/java/at/hakspittal/minishop/view/CartItemView.java#L1), Zeilen 1–47 | Enthält die für eine Warenkorbzeile angezeigten Werte: Produkt, Anzahl, Stückpreis und Zeilensumme. |
| [ShopController.java](src/main/java/at/hakspittal/minishop/controller/ShopController.java#L1), Zeilen 1–73 | Stellt `GET /shop`, `POST /cart/add/{productId}`, `GET /cart` und `POST /cart/remove/{productId}` bereit. |
| [shop_list.html](src/main/resources/templates/shop/shop_list.html#L1), Zeilen 1–32 | Zeigt Produkte an und bietet je Produkt einen CSRF-geschützten „In den Warenkorb“-Knopf. |
| [cart.html](src/main/resources/templates/shop/cart.html#L1), Zeilen 1–37 | Zeigt Anzahl, Einzelpreis, Zeilensumme und Gesamtbetrag; Produkte können entfernt werden. |

Das bereitgestellte Basisschema enthält zunächst keine Produktdatensätze. Nach Ausführung von `test-data-extension.sql` stehen 100 Testprodukte in `minishop5BK2.products` für `/shop` zur Verfügung. Die vorhandene `Product`-Verwaltung wurde absichtlich nicht verändert.

## 4. Lieferadresse, Bestellung und Produktzeilen

| Datei und Zeilen | Aufgabe |
|---|---|
| [CheckoutForm.java](src/main/java/at/hakspittal/minishop/form/CheckoutForm.java#L1), Zeilen 1–79 | Enthält Empfängername, Straße, Hausnummer, PLZ, Ort und Land. Die Prüfungen entsprechen den Feldlängen der Datenbank. |
| [ShippingAddress.java](src/main/java/at/hakspittal/minishop/entity/ShippingAddress.java#L1), Zeilen 1–91 | Bildet `shipping_addresses` einschließlich `recipientName` ab. |
| [ShippingAddressRepository.java](src/main/java/at/hakspittal/minishop/repository/ShippingAddressRepository.java#L1), Zeilen 1–8 | Speichert und lädt Lieferadressen. |
| [Order.java](src/main/java/at/hakspittal/minishop/entity/Order.java#L1), Zeilen 1–76 | Bildet `orders` ab. Die Fremdschlüssel `userId` und `addressId` verbinden Bestellung, Kundenkonto und Adresse. `payment` erhält den Status `pending`, da keine Zahlungsabwicklung Teil dieser Aufgabe ist. |
| [OrderRepository.java](src/main/java/at/hakspittal/minishop/repository/OrderRepository.java#L1), Zeilen 1–8 | Speichert und lädt Bestellungen. |
| [OrderProductId.java](src/main/java/at/hakspittal/minishop/entity/OrderProductId.java#L1), Zeilen 1–53 | Beschreibt den zusammengesetzten Primärschlüssel aus `orderId` und `productId`, wie er im SQL-Schema definiert ist. |
| [OrderProduct.java](src/main/java/at/hakspittal/minishop/entity/OrderProduct.java#L1), Zeilen 1–79 | Bildet `order_items` ab. Zu jeder Bestellzeile gehören die Bestellung, das Produkt, die Anzahl und der beim Kauf gespeicherte `historicalPrice`. |
| [OrderProductRepository.java](src/main/java/at/hakspittal/minishop/repository/OrderProductRepository.java#L1), Zeilen 1–13 | Speichert Bestellpositionen und lädt alle Positionen einer Bestellung. |
| [OrderService.java](src/main/java/at/hakspittal/minishop/service/OrderService.java#L1), Zeilen 1–119 | Speichert Bestellung, Lieferadresse und Positionen innerhalb einer Transaktion. Bei einem Fehler werden die zusammengehörigen Änderungen zurückgerollt. Vor dem Speichern werden Produkt und Kunden-ID erneut aus der Datenbank gelesen; Bestellpreise werden als unveränderliche Momentaufnahme gesichert. |
| [OrderController.java](src/main/java/at/hakspittal/minishop/controller/OrderController.java#L1), Zeilen 1–95 | Stellt `GET /order/new`, `POST /order/new` und `GET /order/confirmation?orderId=...` bereit. Die Bestätigung wird nur angezeigt, wenn die Bestellung zur angemeldeten Kunden-ID gehört. |
| [OrderItemView.java](src/main/java/at/hakspittal/minishop/view/OrderItemView.java#L1), Zeilen 1–34 | Bereitet eine gespeicherte Bestellposition für die Anzeige auf. |
| [OrderConfirmationView.java](src/main/java/at/hakspittal/minishop/view/OrderConfirmationView.java#L1), Zeilen 1–48 | Bündelt Bestellnummer, Datum, Empfänger, Adresse, Produkte und Gesamtbetrag für die Bestätigungsseite. |
| [order_form.html](src/main/resources/templates/order/order_form.html#L1), Zeilen 1–58 | Zeigt die Produktauswahl mit Mengen und Preisen sowie die Felder für Empfänger und Lieferadresse. |
| [order_confirm.html](src/main/resources/templates/order/order_confirm.html#L1), Zeilen 1–33 | Zeigt Bestellnummer, Lieferadresse, gespeicherte Produktmengen und den Gesamtbetrag. |

Die Datenbank-IDs sind in den neuen Java-Klassen `Integer`, weil das bereitgestellte Schema `INT` verwendet. Produktpreise werden mit `BigDecimal` verarbeitet, damit Geldbeträge nicht durch binäre Gleitkomma-Rundung verfälscht werden.

## 5. Prüfungen

| Datei und Zeilen | Geprüftes Verhalten |
|---|---|
| [OrderServiceIntegrationTest.java](src/test/java/at/hakspittal/minishop/service/OrderServiceIntegrationTest.java#L1), Zeilen 1–91 | Erstellt innerhalb einer zurückgerollten Testtransaktion Kunden- und Produktdaten und prüft, dass Bestellung, Adresse, Menge und historischer Preis verbunden gespeichert werden. |
| [CheckoutFlowIntegrationTest.java](src/test/java/at/hakspittal/minishop/controller/CheckoutFlowIntegrationTest.java#L1), Zeilen 1–110 | Prüft den HTTP-Ablauf: Registrierung, Produkt in den Warenkorb legen, Checkout-Formular absenden und Bestätigung aufrufen. |

Ausgeführt wurde `.\mvnw.cmd clean test -q` mit aktivem `checkout`-Profil. Ergebnis: **3 Tests, 0 Fehler, 0 Fehlschläge**. Die von Tests angelegten Kunden, Produkte und Bestellungen werden zurückgerollt; separat mit `test-data-extension.sql` eingefügte Testdaten bleiben davon unberührt.

## 6. Starten und ausprobieren

Im PowerShell-Terminal im Projektordner:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'checkout'
.\mvnw.cmd spring-boot:run
```

Danach:

1. `/shop` öffnen und ein vorhandenes Produkt in den Warenkorb legen.
2. `/cart` öffnen und „Zur Kasse“ auswählen.
3. Ein Konto über `/register` erstellen oder über `/login` anmelden.
4. Name und Lieferadresse eingeben und bestellen.
5. Die Weiterleitung zu `/order/confirmation?orderId=...` zeigt die gespeicherte Bestellung.

`minishop5BK2` enthält das Basisschema und die Zusatzspalte `recipientName`. Wenn `test-data-extension.sql` ausgeführt wurde, enthält `users` die 100 Testbenutzer; Bestellungen und Bestellpositionen entstehen erst, wenn ein Kunde den Ablauf abschließt, und werden über `orders.userId` eindeutig zugeordnet.
