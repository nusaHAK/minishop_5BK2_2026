-- Speichert den Empfängernamen als unveränderlichen Bestell-Adress-Schnappschuss.
USE minishop5BK2;

ALTER TABLE shipping_addresses
    ADD COLUMN recipientName VARCHAR(201) NOT NULL DEFAULT '';
