-- MiniShop-Datenmodell auf Basis der ursprünglichen ddl_minishop_5BK2.sql.
-- Spring führt die Anweisungen in der eingestellten MySQL-Datenbank aus.
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(191) NOT NULL,
    email VARCHAR(191) NOT NULL,
    firstname VARCHAR(100) NOT NULL,
    lastname VARCHAR(100) NOT NULL,
    gender VARCHAR(20),
    role ENUM('ADMIN', 'CUSTOMER') NOT NULL,
    password VARCHAR(255) NOT NULL,
    passwordHash VARCHAR(255) NOT NULL,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    brand VARCHAR(100),
    price DECIMAL(10, 2) NOT NULL,
    madeIn VARCHAR(100)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS shipping_addresses (
    addressId INT AUTO_INCREMENT PRIMARY KEY,
    recipientName VARCHAR(201) NOT NULL,
    street VARCHAR(150) NOT NULL,
    houseNumber VARCHAR(20) NOT NULL,
    zipCode VARCHAR(20) NOT NULL,
    city VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orders (
    orderId INT AUTO_INCREMENT PRIMARY KEY,
    orderDate DATETIME(6) NOT NULL,
    payment VARCHAR(50) NOT NULL,
    userId INT NOT NULL,
    addressId INT NOT NULL,
    CONSTRAINT fk_orders_users FOREIGN KEY (userId) REFERENCES users (id),
    CONSTRAINT fk_orders_shipping_addresses FOREIGN KEY (addressId)
        REFERENCES shipping_addresses (addressId)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_items (
    orderId INT NOT NULL,
    productId INT NOT NULL,
    quantity INT NOT NULL,
    historicalPrice DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (orderId, productId),
    CONSTRAINT fk_order_items_orders FOREIGN KEY (orderId) REFERENCES orders (orderId),
    CONSTRAINT fk_order_items_products FOREIGN KEY (productId) REFERENCES products (id)
) ENGINE=InnoDB;

-- Zusätzliche Zuordnung aus dem ursprünglichen Datenmodell.
CREATE TABLE IF NOT EXISTS user_product (
    userId INT NOT NULL,
    productId INT NOT NULL,
    PRIMARY KEY (userId, productId),
    CONSTRAINT fk_user_product_users FOREIGN KEY (userId) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_user_product_products FOREIGN KEY (productId) REFERENCES products (id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- Verknüpft die dauerhafte GitHub-ID mit einem separaten MiniShop-Kunden.
CREATE TABLE IF NOT EXISTS github_accounts (
    githubId BIGINT PRIMARY KEY,
    userId INT NOT NULL UNIQUE,
    CONSTRAINT fk_github_accounts_users FOREIGN KEY (userId) REFERENCES users (id)
) ENGINE=InnoDB;

-- Pro Bestellung wird die zuletzt erzeugte Stripe-Checkout-Session gespeichert.
CREATE TABLE IF NOT EXISTS stripe_checkouts (
    orderId INT PRIMARY KEY,
    sessionId VARCHAR(255) NOT NULL UNIQUE,
    CONSTRAINT fk_stripe_checkouts_orders FOREIGN KEY (orderId) REFERENCES orders (orderId)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- Google-Identitäten werden über den vom Anbieter bestätigten Subject-Wert zugeordnet.
CREATE TABLE IF NOT EXISTS google_accounts (
    googleSubject VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    userId INT NOT NULL UNIQUE,
    CONSTRAINT fk_google_accounts_users FOREIGN KEY (userId) REFERENCES users (id)
) ENGINE=InnoDB;
