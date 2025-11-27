-- V014__insere-dados-pedido-item.sql

-- O conteúdo completo aqui deve ser uma longa lista de comandos INSERT.
-- Exemplo de inserções que você faria aqui:

insert into usuario (nome, email, senha, data_cadastro) values ('João da Silva', 'joao.silva@algafood.com', '123', CURRENT_TIMESTAMP());
insert into usuario (nome, email, senha, data_cadastro) values ('Maria Rita', 'maria.rita@algafood.com', '123', CURRENT_TIMESTAMP());
insert into usuario (nome, email, senha, data_cadastro) values ('Pedro Souza', 'pedro.souza@algafood.com', '123', CURRENT_TIMESTAMP());

insert into produto (nome, descricao, preco, ativo, restaurante_id) values ('Porco Espinho na Brasa', 'Carne suína assada', 78.90, 1, 1);
insert into produto (nome, descricao, preco, ativo, restaurante_id) values ('Salmão Grelhado', 'Salmão com molho de maracujá', 110.00, 1, 1);
-- ... Adicione todos os INSERTs para produtos, formas de pagamento, e outros dados que seu V014 original continha.