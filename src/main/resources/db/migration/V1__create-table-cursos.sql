CREATE TABLE cursos (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,

                       nome VARCHAR(100) NOT NULL UNIQUE,

                       periodo VARCHAR(20) NOT NULL,

                       ativo BOOLEAN NOT NULL DEFAULT TRUE,

                       CONSTRAINT chk_nome_minimo
                           CHECK (CHAR_LENGTH(nome) >= 3),

                       CONSTRAINT chk_periodo
                           CHECK (periodo IN ('MATUTINO', 'VESPERTINO', 'NOTURNO', 'INTEGRAL'))
);