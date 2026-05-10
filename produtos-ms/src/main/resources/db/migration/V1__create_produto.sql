CREATE TABLE produto (
    codigo    BINARY(16)     NOT NULL,
    nome      VARCHAR(255),
    descricao VARCHAR(255),
    preco     DECIMAL(19, 2),
    categoria VARCHAR(255),
    PRIMARY KEY (codigo)
);
