package br.com.perfumehub.produto;

import br.com.perfumehub.categoria.Categoria;
import br.com.perfumehub.exception.ConflitoException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Entity
@Table(name = "produto")
public class Produto {

    static final String MENSAGEM_VERSAO_DESATUALIZADA =
            "O produto foi alterado por outra operação. Atualize os dados e tente novamente.";

    private static final BigDecimal PRECO_MAXIMO = new BigDecimal("99999999.99");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "preco", nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    /**
     * Saldo em estoque, alterado por compras e vendas.
     */
    @Column(name = "quantidade_estoque", nullable = false)
    private int quantidadeEstoque;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(name = "custo_medio", precision = 14, scale = 6)
    private BigDecimal custoMedio;

    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    @Version
    @Column(name = "versao", nullable = false)
    private Long versao;

    protected Produto() {}

    public Produto(
            String nome,
            BigDecimal preco,
            Categoria categoria
    ) {
        String nomeNormalizado = normalizarNome(nome);

        validarNome(nomeNormalizado);
        validarPreco(preco);
        validarCategoria(categoria);

        this.nome = nomeNormalizado;
        this.preco = preco;
        this.quantidadeEstoque = 0;
        this.categoria = categoria;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public BigDecimal getCustoMedio() {
        return custoMedio;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Long getVersao() {
        return versao;
    }

    public void alterarPreco(BigDecimal novoPreco) {
        validarPreco(novoPreco);

        this.preco = novoPreco;
    }

    public void atualizar(
            String nome,
            BigDecimal preco,
            Categoria categoria
    ) {
        String nomeNormalizado = normalizarNome(nome);

        validarNome(nomeNormalizado);
        validarPreco(preco);
        validarCategoria(categoria);

        this.nome = nomeNormalizado;
        this.preco = preco;
        this.categoria = categoria;
    }

    /**
     * Garante que a alteração foi feita sobre a versão que o cliente leu,
     * evitando que um formulário desatualizado sobrescreva outra edição.
     */
    public void verificarVersao(Long versaoEsperada) {
        if (!Objects.equals(versao, versaoEsperada)) {
            throw new ConflitoException(MENSAGEM_VERSAO_DESATUALIZADA);
        }
    }

    public void inativar() {
        this.ativo = false;
    }

    public void reativar() {
        this.ativo = true;
    }

    public void registrarEntrada(
            int quantidade,
            BigDecimal custoUnitario
    ) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        if (custoUnitario == null || custoUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Custo unitário inválido.");
        }
        if (!ativo) {
            throw new ConflitoException(
                    "O produto \"" + nome + "\" está inativo. Reative-o antes de registrar compras."
            );
        }
        // Proteção para registros antigos, criados quando a API ainda aceitava
        // estoque inicial sem custo.
        if (quantidadeEstoque > 0 && custoMedio == null) {
            throw new ConflitoException(
                    "O estoque atual possui custo desconhecido."
            );
        }

        int novoSaldo;

        try {
            novoSaldo = Math.addExact(quantidadeEstoque, quantidade);
        } catch (ArithmeticException exception) {
            throw new ConflitoException(
                    "A entrada ultrapassa o limite de quantidade em estoque."
            );
        }

        BigDecimal novoCustoMedio;

        if (quantidadeEstoque == 0) {
            novoCustoMedio = custoUnitario.setScale(6, RoundingMode.HALF_UP);
        } else {
            BigDecimal valorEstoqueAtual =
                    custoMedio.multiply(BigDecimal.valueOf(quantidadeEstoque));

            BigDecimal valorEntrada =
                    custoUnitario.multiply(BigDecimal.valueOf(quantidade));

            novoCustoMedio = valorEstoqueAtual.add(valorEntrada)
                    .divide(BigDecimal.valueOf(novoSaldo), 6, RoundingMode.HALF_UP);
        }

        this.quantidadeEstoque = novoSaldo;
        this.custoMedio = novoCustoMedio;
    }

    public void registrarSaida(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }

        if (!ativo) {
            throw new ConflitoException(
                    "O produto está inativo. Reative-o antes de registrar vendas."
            );
        }

        if (quantidade > quantidadeEstoque) {
            throw new ConflitoException(
                    "Estoque insuficiente para registrar a venda."
            );
        }

        this.quantidadeEstoque -= quantidade;
    }

    private static String normalizarNome(String nome) {
        return nome == null ? null : nome.strip();
    }

    private static void validarNome(String nome) {
        if (nome == null || nome.isEmpty()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }

        if (nome.length() > 150) {
            throw new IllegalArgumentException(
                    "O nome do produto deve ter no máximo 150 caracteres."
            );
        }
    }

    private static void validarPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Preço inválido.");
        }

        if (preco.compareTo(PRECO_MAXIMO) > 0 || preco.scale() > 2) {
            throw new IllegalArgumentException(
                    "O preço do produto deve ter até 8 dígitos inteiros e 2 casas decimais."
            );
        }
    }

    private static void validarCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("A categoria é obrigatória.");
        }
    }
}
