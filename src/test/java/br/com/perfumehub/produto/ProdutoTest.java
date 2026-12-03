package br.com.perfumehub.produto;

import static br.com.perfumehub.produto.ProdutoFixtures.comEstoque;

import br.com.perfumehub.exception.ConflitoException;
import br.com.perfumehub.categoria.Categoria;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProdutoTest {
    @Test
    void deveRejeitarPrecoNegativo() {
        Categoria categoria = new Categoria(
            "Masculino",
            "Perfumes masculinos"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new Produto(
                "Malbec",
                new BigDecimal("-50.00"),
                categoria
            );
        });
    }

    @Test
    void deveRejeitarNomeVazio() {
        Categoria categoria = new Categoria(
            "Feminino",
            "Perfumes femininos"
        );

        assertThrows(IllegalArgumentException.class, () -> {
            new Produto(
                "  ",
                new BigDecimal("150.00"),
                categoria
            );
        });
    }

    @Test
    void deveRejeitarCategoriaNula() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Produto(
                "Egeo",
                new BigDecimal("150.00"),
                null
            );
        });
    }

    @Test
    void deveCriarProdutoValido() {
        Categoria categoria = new Categoria(
            "Masculino",
            "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
            "Malbec",
            new BigDecimal("150.00"),
            categoria
        ), 10);

        assertEquals("Malbec", produto.getNome());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(categoria, produto.getCategoria());
    }

    @Test
    void deveRejeitarAlteracaoParaPrecoNegativo() {
        Categoria categoria = new Categoria(
            "Masculino",
            "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
            "Malbec",
            new BigDecimal("150.00"),
            categoria
        ), 10);

        assertThrows(IllegalArgumentException.class,
            () -> produto.alterarPreco(new BigDecimal("-50.00")));

        assertEquals(new BigDecimal("150.00"), produto.getPreco());
    }

    @Test
    void deveRejeitarAlteracaoParaPrecoNulo() {
        Categoria categoria = new Categoria(
            "Masculino",
            "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
            "Malbec",
            new BigDecimal("150.00"),
            categoria
        ), 10);

        assertThrows(IllegalArgumentException.class,
            () -> produto.alterarPreco(null));

        assertEquals(new BigDecimal("150.00"), produto.getPreco());
    }

    @Test
    void deveAtualizarProdutoValido() {
        Categoria categoria1 = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Categoria categoria2 = new Categoria(
                "Feminino",
                "Perfumes femininos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria1
        );

        produto.registrarEntrada(10, new BigDecimal("100.00"));

        produto.atualizar(
                "Lily",
                new BigDecimal("180.00"),
                categoria2
        );

        assertEquals(
                new BigDecimal("100.000000"),
                produto.getCustoMedio()
        );

        assertEquals("Lily", produto.getNome());
        assertEquals(new BigDecimal("180.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(categoria2, produto.getCategoria());
    }

    @Test
    void deveRejeitarAtualizacaoComCategoriaNula() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        assertThrows(IllegalArgumentException.class, () ->
                produto.atualizar(
                        "Lily",
                        new BigDecimal("180.00"),
                        null
                ));

        assertEquals("Malbec", produto.getNome());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(categoria, produto.getCategoria());
    }

    @Test
    void deveRejeitarAtualizacaoComPrecoNegativo() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        assertThrows(IllegalArgumentException.class, () ->
                produto.atualizar(
                        "Lily",
                        new BigDecimal("-50.00"),
                        categoria
                ));

        assertEquals("Malbec", produto.getNome());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(categoria, produto.getCategoria());
    }

    @Test
    void deveRejeitarAtualizacaoComNomeEmBranco() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        assertThrows(IllegalArgumentException.class, () ->
                produto.atualizar(
                        "   ",
                        new BigDecimal("180.00"),
                        categoria
                ));

        assertEquals("Malbec", produto.getNome());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(categoria, produto.getCategoria());
    }

    @Test
    void deveRejeitarAtualizacaoComNomeNulo() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        assertThrows(IllegalArgumentException.class, () ->
                produto.atualizar(
                        null,
                        new BigDecimal("180.00"),
                        categoria
                ));

        assertEquals("Malbec", produto.getNome());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(categoria, produto.getCategoria());
    }

    @Test
    void deveRejeitarAtualizacaoComPrecoNulo() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        assertThrows(IllegalArgumentException.class, () ->
                produto.atualizar(
                        "Lily",
                        null,
                        categoria
                ));

        assertEquals("Malbec", produto.getNome());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(categoria, produto.getCategoria());
    }

    @Test
    void deveAtualizarProdutoComPrecoZeroPreservandoEstoque() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        produto.atualizar(
                "Lily",
                new BigDecimal("0.00"),
                categoria
        );

        assertEquals("Lily", produto.getNome());
        assertEquals(new BigDecimal("0.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(categoria, produto.getCategoria());
    }

    @Test
    void deveRegistrarPrimeiraEntradaDeEstoque() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        produto.registrarEntrada(
                10,
                new BigDecimal("100.00")
        );

        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(new BigDecimal("100.000000"), produto.getCustoMedio());
    }

    @Test
    void deveRecalcularCustoMedioAoRegistrarSegundaEntrada() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        produto.registrarEntrada(
                2,
                new BigDecimal("100.00"
                )
        );

        produto.registrarEntrada(
                10,
                new BigDecimal("80.00"
                )
        );

        assertEquals(12, produto.getQuantidadeEstoque());
        assertEquals(new BigDecimal("83.333333"), produto.getCustoMedio());
    }

    @Test
    void deveRejeitarEntradaEmProdutoInativo() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 5);

        produto.inativar();

        assertThrows(
                ConflitoException.class,
                () -> produto.registrarEntrada(2, new BigDecimal("80.00"))
        );

        assertEquals(5, produto.getQuantidadeEstoque());
        assertEquals(new BigDecimal("100.000000"), produto.getCustoMedio());
    }

    @Test
    void deveIniciarAtivoComEstoqueZeroESemCusto() {
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                new Categoria("Masculino", null)
        );

        assertTrue(produto.isAtivo());
        assertEquals(0, produto.getQuantidadeEstoque());
        assertNull(produto.getCustoMedio());
    }

    @Test
    void deveInativarEReativarProduto() {
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                new Categoria("Masculino", null)
        );

        produto.inativar();
        assertFalse(produto.isAtivo());

        produto.reativar();
        assertTrue(produto.isAtivo());
    }

    @Test
    void deveRemoverEspacosDasExtremidadesDoNome() {
        Produto produto = new Produto(
                "  Malbec  ",
                new BigDecimal("150.00"),
                new Categoria("Masculino", null)
        );

        assertEquals("Malbec", produto.getNome());
    }

    @Test
    void deveRejeitarVersaoDiferenteDaAtual() {
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                new Categoria("Masculino", null)
        );

        // Produto ainda não persistido: versão atual é nula.
        assertDoesNotThrow(() -> produto.verificarVersao(null));

        ConflitoException exception = assertThrows(
                ConflitoException.class,
                () -> produto.verificarVersao(3L)
        );

        assertEquals(Produto.MENSAGEM_VERSAO_DESATUALIZADA, exception.getMessage());
    }

    @Test
    void deveRejeitarEntradaComQuantidadeZero() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> produto.registrarEntrada(0, new BigDecimal("80.00"))
        );

        assertEquals(0, produto.getQuantidadeEstoque());
        assertNull(produto.getCustoMedio());
    }

    @Test
    void deveRejeitarEntradaComCustoUnitarioNulo() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> produto.registrarEntrada(2, null)
        );

        assertEquals(0, produto.getQuantidadeEstoque());
        assertNull(produto.getCustoMedio());
    }

    @Test
    void deveRejeitarEntradaComCustoUnitarioNegativo() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> produto.registrarEntrada(2, new BigDecimal("-0.01"))
        );

        assertEquals(0, produto.getQuantidadeEstoque());
        assertNull(produto.getCustoMedio());
    }

    @Test
    void deveRejeitarEntradaQueUltrapasseOLimiteDeInt() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        BigDecimal custoUnitario = new BigDecimal("100.00");

        produto.registrarEntrada(Integer.MAX_VALUE, custoUnitario);

        ConflitoException exception = assertThrows(
                ConflitoException.class,
                () -> produto.registrarEntrada(1, custoUnitario)
        );

        assertEquals(
                "A entrada ultrapassa o limite de quantidade em estoque.",
                exception.getMessage()
        );
        assertEquals(Integer.MAX_VALUE, produto.getQuantidadeEstoque());
        assertEquals(new BigDecimal("100.000000"), produto.getCustoMedio());
    }

    @Test
    void deveRejeitarAlteracaoParaPrecoComMaisDeDuasCasasDecimais() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> produto.alterarPreco(new BigDecimal("150.001"))
        );

        assertEquals(
                "O preço do produto deve ter até 8 dígitos inteiros e 2 casas decimais.",
                exception.getMessage()
        );

        assertEquals(new BigDecimal("150.00"), produto.getPreco());
    }

    @Test
    void deveRejeitarAlteracaoParaPrecoAcimaDoLimite() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> produto.alterarPreco(new BigDecimal("100000000.00"))
        );

        assertEquals(new BigDecimal("150.00"), produto.getPreco());
    }

    @Test
    void deveAceitarAlteracaoParaPrecoNoLimite() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        BigDecimal precoLimite = new BigDecimal("99999999.99");

        produto.alterarPreco(precoLimite);

        assertEquals(precoLimite, produto.getPreco());
    }

    @Test
    void deveRejeitarAtualizacaoComNomeAcimaDoLimite() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> produto.atualizar(
                        "a".repeat(151),
                        new BigDecimal("180.00"),
                        categoria
                )
        );

        assertEquals("Malbec", produto.getNome());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertSame(categoria, produto.getCategoria());
    }

    @Test
    void deveAceitarNomeNoLimite() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        String nome = "a".repeat(150);

        Produto produto = new Produto(
                nome,
                new BigDecimal("150.00"),
                categoria
        );

        assertEquals(nome, produto.getNome());
    }

    @Test
    void deveRegistrarSaidaPreservandoPrecoECustoMedio() {
        Categoria categoria = new Categoria("Masculino", "Perfumes masculinos");
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );
        produto.registrarEntrada(10, new BigDecimal("100.00"));

        produto.registrarSaida(3);

        assertEquals(7, produto.getQuantidadeEstoque());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(new BigDecimal("100.000000"), produto.getCustoMedio());
    }

    @Test
    void devePermitirSaidaDeTodoOEstoque() {
        Categoria categoria = new Categoria("Masculino", "Perfumes masculinos");
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );
        produto.registrarEntrada(10, new BigDecimal("100.00"));

        produto.registrarSaida(10);

        assertEquals(0, produto.getQuantidadeEstoque());
        assertEquals(new BigDecimal("100.000000"), produto.getCustoMedio());
    }

    @Test
    void deveRejeitarSaidaComQuantidadeZeroOuNegativa() {
        Categoria categoria = new Categoria("Masculino", "Perfumes masculinos");
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );
        produto.registrarEntrada(10, new BigDecimal("100.00"));

        for (int quantidade : new int[]{0, -1}) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> produto.registrarSaida(quantidade)
            );

            assertEquals(
                    "A quantidade deve ser maior que zero.",
                    exception.getMessage()
            );
            assertEquals(10, produto.getQuantidadeEstoque());
        }
    }

    @Test
    void deveRejeitarSaidaAcimaDoEstoqueDisponivel() {
        Categoria categoria = new Categoria("Masculino", "Perfumes masculinos");
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );
        produto.registrarEntrada(10, new BigDecimal("100.00"));

        ConflitoException exception = assertThrows(
                ConflitoException.class,
                () -> produto.registrarSaida(11)
        );

        assertEquals(
                "Estoque insuficiente para registrar a venda.",
                exception.getMessage()
        );
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(new BigDecimal("100.000000"), produto.getCustoMedio());
    }

    @Test
    void deveRejeitarSaidaDeProdutoSemEstoque() {
        Categoria categoria = new Categoria("Masculino", "Perfumes masculinos");
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        ConflitoException exception = assertThrows(
                ConflitoException.class,
                () -> produto.registrarSaida(1)
        );

        assertEquals(
                "Estoque insuficiente para registrar a venda.",
                exception.getMessage()
        );
        assertEquals(0, produto.getQuantidadeEstoque());
    }

    @Test
    void deveRejeitarSaidaDeProdutoInativo() {
        Categoria categoria = new Categoria("Masculino", "Perfumes masculinos");
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );
        produto.registrarEntrada(10, new BigDecimal("100.00"));
        produto.inativar();

        ConflitoException exception = assertThrows(
                ConflitoException.class,
                () -> produto.registrarSaida(3)
        );

        assertEquals(
                "O produto está inativo. Reative-o antes de registrar vendas.",
                exception.getMessage()
        );
        assertEquals(10, produto.getQuantidadeEstoque());
        assertEquals(new BigDecimal("100.000000"), produto.getCustoMedio());
    }
}
