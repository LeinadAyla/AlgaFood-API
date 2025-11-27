-- V009__adicionar_campos_status_e_relacionamento_em_restaurante.sql

-- 1. Adiciona as colunas 'ativo' e 'aberto' na tabela restaurante
alter table restaurante add ativo boolean not null default false;
alter table restaurante add aberto boolean not null default false;

-- 2. Adiciona a tabela de relacionamento N:N entre restaurante e forma_pagamento
create table restaurante_forma_pagamento (
    restaurante_id bigint not null,
    forma_pagamento_id bigint not null,

    primary key (restaurante_id, forma_pagamento_id)
);
-- Nota: Removidas as cláusulas "engine=InnoDB default charset=utf8"

-- 3. Adiciona as chaves estrangeiras
alter table restaurante_forma_pagamento add constraint fk_restaurante_forma_pagamento_restaurante
foreign key (restaurante_id) references restaurante (id);

alter table restaurante_forma_pagamento add constraint fk_restaurante_forma_pagamento_forma_pagamento
foreign key (forma_pagamento_id) references forma_pagamento (id);