alter table restaurante add endereco_cep varchar(9);
alter table restaurante add endereco_logradouro varchar(100);
alter table restaurante add endereco_numero varchar(20);
alter table restaurante add endereco_complemento varchar(60);
alter table restaurante add endereco_bairro varchar(60);

-- Comente ou remova a linha abaixo, pois a FK_RESTAURANTE_CIDADE já foi criada (provavelmente no V008)
-- alter table restaurante add constraint fk_restaurante_cidade
-- foreign key (endereco_cidade_id) references cidade (id);