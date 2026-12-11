-- Lokale Testdaten fuer minishop5BK2.
-- Nur in Entwicklungs-/Testdatenbanken ausfuehren: Alle Testkonten verwenden das Passwort "123412341234".
USE minishop5BK2;

-- Die Testprodukt-IDs liegen bewusst in einem hohen, festen Bereich.
INSERT INTO products (id, name, brand, price, madeIn)
WITH RECURSIVE sequence_numbers (n) AS (
    SELECT 1
    UNION ALL
    SELECT n + 1
    FROM sequence_numbers
    WHERE n < 100
)
SELECT
    900000 + n,
    CONCAT('Testprodukt ', LPAD(n, 3, '0')),
    CONCAT('Testmarke ', LPAD(n, 3, '0')),
    CAST(9.99 + n * 1.25 AS DECIMAL(10, 2)),
    'Oesterreich'
FROM sequence_numbers
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    brand = VALUES(brand),
    price = VALUES(price),
    madeIn = VALUES(madeIn);

-- Hashformat und Iterationszahl entsprechen PasswordHashService.
-- Testpasswort: 123412341234
INSERT INTO users (firstname, lastname, email, role, passwordHash)
WITH RECURSIVE sequence_numbers (n) AS (
    SELECT 1
    UNION ALL
    SELECT n + 1
    FROM sequence_numbers
    WHERE n < 100
)
SELECT
    'Test',
    CONCAT('Benutzer ', LPAD(n, 3, '0')),
    CONCAT('testuser', LPAD(n, 3, '0'), '@example.test'),
    'ROLE_USER',
    'pbkdf2_sha256$600000$ABEiM0RVZneImaq7zN3u/w==$C//vsbPepdnNDohIq19+1mMOtpyxuqh6GFhXakRsWyA='
FROM sequence_numbers
ON DUPLICATE KEY UPDATE
    firstname = VALUES(firstname),
    lastname = VALUES(lastname),
    role = VALUES(role),
    passwordHash = VALUES(passwordHash);
