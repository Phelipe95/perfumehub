package br.com.perfumehub.produto;

import java.math.BigDecimal;

/**
 * Utilitários de teste: o estoque de um produto só nasce de compras,
 * então produtos "com estoque" recebem uma entrada com custo padrão.
 */
public final class ProdutoFixtures {

    public static final BigDecimal CUSTO_PADRAO = new BigDecimal("100.00");

    private ProdutoFixtures() {}

    public static Produto comEstoque(Produto produto, int quantidade) {
        produto.registrarEntrada(quantidade, CUSTO_PADRAO);
        return produto;
    }
}
