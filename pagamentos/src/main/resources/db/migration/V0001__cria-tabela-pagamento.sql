CREATE TABLE Pagamento (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY ,
    valor DECIMAL(9,2) not null,
    status ENUM('CRIADO', 'CONFIRMADO', 'CANCELADO') NOT NULL,
    pedidoId BIGINT NOT NULL
);

CREATE TABLE Pagamento_SEQ(
    next_val BIGINT
);