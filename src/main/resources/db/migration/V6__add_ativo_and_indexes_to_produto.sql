-- Produtos com histórico de compras não podem ser excluídos;
-- passam a poder ser inativados (exclusão lógica).
ALTER TABLE produto
    ADD COLUMN ativo BOOLEAN NOT NULL DEFAULT TRUE;

UPDATE produto SET nome = btrim(nome);

CREATE INDEX idx_produto_categoria ON produto (categoria_id);
CREATE INDEX idx_entrada_estoque_produto ON entrada_estoque (produto_id, data_compra DESC);
