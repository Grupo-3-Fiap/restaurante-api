CREATE TABLE usuario (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    nome                  VARCHAR(100) NOT NULL,
    email                 VARCHAR(255) NOT NULL,
    login                 VARCHAR(50)  NOT NULL,
    senha_hash            VARCHAR(255) NOT NULL,
    tipo                  VARCHAR(30)  NOT NULL,
    rua                   VARCHAR(150) NOT NULL,
    numero                VARCHAR(20)  NOT NULL,
    cidade                VARCHAR(100) NOT NULL,
    cep                   CHAR(8)      NOT NULL,
    data_ultima_alteracao DATETIME     NOT NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT uk_usuario_login UNIQUE (login),
    CONSTRAINT ck_usuario_tipo CHECK (tipo IN ('DONO_RESTAURANTE', 'CLIENTE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
