package br.com.perfumehub.produto;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @param custoMedio    custo médio ponderado (2 casas); {@code null} sem compras.
 * @param margem        preço de venda menos custo médio; {@code null} sem custo.
 * @param possuiCompras indica se há entradas registradas (nesse caso o
 *                      produto não pode ser excluído, apenas inativado).
 */
public record ProdutoRespostaDTO(
        Long id,
        String nome,
        BigDecimal preco,
        int quantidadeEstoque,
        Long categoriaId,
        String categoriaNome,
        BigDecimal custoMedio,
        BigDecimal margem,
        boolean ativo,
        boolean possuiCompras,
        Long versao
) {

    public static ProdutoRespostaDTO fromEntity(Produto produto, boolean possuiCompras) {
        BigDecimal custoMedio = produto.getCustoMedio() == null
                ? null
                : produto.getCustoMedio().setScale(2, RoundingMode.HALF_UP);

        BigDecimal margem = custoMedio == null
                ? null
                : produto.getPreco().subtract(custoMedio);

        return new ProdutoRespostaDTO(
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                produto.getQuantidadeEstoque(),
                produto.getCategoria().getId(),
                produto.getCategoria().getNome(),
                custoMedio,
                margem,
                produto.isAtivo(),
                possuiCompras,
                produto.getVersao()
        );
    }
}
