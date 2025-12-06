CREATE TABLE item_pedido (
    id BIGINT NOT NULL AUTO_INCREMENT,

    quantidade SMALLINT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    preco_total DECIMAL(10,2) NOT NULL,
    observacao VARCHAR(255),

    pedido_id BIGINT NOT NULL,
    produto_id BIGINT NOT NULL,

    PRIMARY KEY (id),

    UNIQUE (pedido_id, produto_id),

    -- Relacionamentos
    CONSTRAINT fk_item_pedido_pedido FOREIGN KEY (pedido_id) REFERENCES pedido(id),
    CONSTRAINT fk_item_pedido_produto FOREIGN KEY (produto_id) REFERENCES produto(id)
);
