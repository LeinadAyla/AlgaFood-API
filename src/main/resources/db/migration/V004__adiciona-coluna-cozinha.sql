alter table restaurante add column cozinha_id bigint;

-- Preenche a coluna com um valor válido (1), pois ela será NOT NULL
-- Se a tabela já tiver restaurantes, este passo é crucial.
update restaurante set cozinha_id = 1;

-- Define a coluna como NOT NULL
alter table restaurante alter column cozinha_id set not null;

-- Adiciona a restrição de chave estrangeira
alter table restaurante add constraint fk_restaurante_cozinha
foreign key (cozinha_id) references cozinha (id);