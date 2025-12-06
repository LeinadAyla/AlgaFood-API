create table restaurante (
    id bigint not null auto_increment,
    nome varchar(80) not null,
    taxa_frete decimal(10,2) not null,
    primary key (id)
);
