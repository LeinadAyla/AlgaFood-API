-- Adiciona a coluna cozinha_id (tipo BIGINT) na tabela restaurante
ALTER TABLE restaurante ADD COLUMN cozinha_id BIGINT;

-- Preenche a coluna apenas onde estiver NULL (evita sobrescrever valores existentes)
UPDATE restaurante SET cozinha_id = 1 WHERE cozinha_id IS NULL;

-- Torna a coluna NOT NULL (em MySQL é preciso usar MODIFY e repetir o tipo)
ALTER TABLE restaurante MODIFY COLUMN cozinha_id BIGINT NOT NULL;

-- Adiciona a chave estrangeira ligando restaurante.cozinha_id à cozinha.id
ALTER TABLE restaurante
  ADD CONSTRAINT fk_restaurante_cozinha
  FOREIGN KEY (cozinha_id) REFERENCES cozinha(id);
