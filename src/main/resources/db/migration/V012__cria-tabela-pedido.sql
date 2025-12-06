CREATE TABLE pedido (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(36) NOT NULL,

    subtotal DECIMAL(10,2) NOT NULL,
    taxa_frete DECIMAL(10,2) NOT NULL,
    valor_total DECIMAL(10,2) NOT NULL,

    data_criacao DATETIME NOT NULL,
    data_confirmacao DATETIME,
    data_cancelamento DATETIME,
    data_entrega DATETIME,

    status VARCHAR(10) NOT NULL,

    -- Chaves estrangeiras principais
    restaurante_id BIGINT NOT NULL,
    usuario_cliente_id BIGINT NOT NULL,
    forma_pagamento_id BIGINT NOT NULL,

    -- Endereço de entrega
    endereco_cep VARCHAR(9) NOT NULL,
    endereco_logradouro VARCHAR(100) NOT NULL,
    endereco_numero VARCHAR(20) NOT NULL,
    endereco_complemento VARCHAR(60),
    endereco_bairro VARCHAR(60) NOT NULL,
    endereco_cidade_id BIGINT NOT NULL,

    PRIMARY KEY (id),

    -- Relacionamentos
    CONSTRAINT fk_pedido_restaurante FOREIGN KEY (restaurante_id) REFERENCES restaurante(id),
    CONSTRAINT fk_pedido_usuario_cliente FOREIGN KEY (usuario_cliente_id) REFERENCES usuario(id),
    CONSTRAINT fk_pedido_forma_pagamento FOREIGN KEY (forma_pagamento_id) REFERENCES forma_pagamento(id),
    CONSTRAINT fk_pedido_endereco_cidade FOREIGN KEY (endereco_cidade_id) REFERENCES cidade(id)
);
