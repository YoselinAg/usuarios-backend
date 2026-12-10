CREATE DATABASE IF NOT EXISTS usuarios_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE usuarios_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS authorities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    authority VARCHAR(50) NOT NULL,
    CONSTRAINT uq_authorities_authority UNIQUE (authority)
);

CREATE TABLE IF NOT EXISTS users_authorities (
    user_id BIGINT NOT NULL,
    authority_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, authority_id),
    CONSTRAINT fk_users_authorities_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_users_authorities_authority
        FOREIGN KEY (authority_id) REFERENCES authorities (id)
);

CREATE TABLE IF NOT EXISTS criticas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    pelicula_id BIGINT NOT NULL,
    valoracion TEXT NOT NULL,
    nota INT NOT NULL,
    fecha DATE NOT NULL,
    CONSTRAINT fk_criticas_usuario
        FOREIGN KEY (usuario_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_criticas_usuario_pelicula UNIQUE (usuario_id, pelicula_id),
    CONSTRAINT chk_criticas_nota CHECK (nota BETWEEN 1 AND 10),
    INDEX ix_criticas_pelicula (pelicula_id)
);

INSERT INTO authorities (authority)
VALUES ('ROLE_USER'), ('ROLE_ADMIN')
ON DUPLICATE KEY UPDATE authority = authorities.authority;
