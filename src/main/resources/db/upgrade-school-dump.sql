-- Einmalig ausschließlich für den unveränderten Schul-Dump ddl_minishop_5BK2.sql ausführen.
-- Vor dem Ausführen die zu migrierende Datenbank auswählen und sichern.
-- Eine vorhandene Team-5-Datenbank enthält diese Spalten bereits.
ALTER TABLE users ADD COLUMN username VARCHAR(191);
ALTER TABLE users ADD COLUMN password VARCHAR(255);

UPDATE users
SET username = CONCAT('kunde-', id), password = passwordHash,
    role = CASE
        WHEN UPPER(role) IN ('ADMIN', 'ROLE_ADMIN') THEN 'ADMIN'
        ELSE 'CUSTOMER'
    END;

ALTER TABLE users
    MODIFY COLUMN username VARCHAR(191) NOT NULL,
    MODIFY COLUMN password VARCHAR(255) NOT NULL,
    MODIFY COLUMN role ENUM('ADMIN', 'CUSTOMER') NOT NULL,
    ADD CONSTRAINT uq_users_username UNIQUE (username);

ALTER TABLE shipping_addresses ADD COLUMN recipientName VARCHAR(201) NOT NULL DEFAULT '';

-- Bei wiederverwendeten Lieferadressen wird der Name nur bei eindeutiger Zuordnung ergänzt.
UPDATE shipping_addresses AS address
JOIN (
    SELECT orders.addressId, MAX(CONCAT(users.firstname, ' ', users.lastname)) AS recipient
    FROM orders
    JOIN users ON users.id = orders.userId
    GROUP BY orders.addressId
    HAVING COUNT(DISTINCT orders.userId) = 1
) AS legacy ON address.addressId = legacy.addressId
SET address.recipientName = legacy.recipient;

ALTER TABLE shipping_addresses ALTER COLUMN recipientName DROP DEFAULT;
