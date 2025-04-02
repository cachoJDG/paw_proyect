
-- Tabla principal de usuarios
CREATE TABLE IF NOT EXISTS user_accounts (
    u_id INTEGER IDENTITY PRIMARY KEY,
    firstname VARCHAR(50),
    lastname VARCHAR(50),
    birthdate DATE,
    mail VARCHAR(100) UNIQUE,
    password VARCHAR(100),
    gender VARCHAR(10),
    u_language VARCHAR(10),
    image_id INT -- Referencia a la tabla de imágenes (sin FOREIGN KEY por pauta)
    );