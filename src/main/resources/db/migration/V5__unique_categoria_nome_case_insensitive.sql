-- Nome de categoria único sem diferenciar maiúsculas/minúsculas e com
-- restrição nomeada (o handler de erros depende do nome).
UPDATE categoria SET nome = btrim(nome), descricao = NULLIF(btrim(descricao), '');

ALTER TABLE categoria DROP CONSTRAINT IF EXISTS categoria_nome_key;

CREATE UNIQUE INDEX uk_categoria_nome ON categoria (lower(nome));
