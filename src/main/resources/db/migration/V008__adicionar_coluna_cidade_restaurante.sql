-- V008__adicionar_coluna_cidade_restaurante.sql

-- Adiciona a coluna que vai armazenar a FK para cidade
alter table restaurante add column endereco_cidade_id bigint;

-- Cria a restrição de chave estrangeira
alter table restaurante add constraint fk_restaurante_cidade foreign key (endereco_cidade_id) references cidade (id);