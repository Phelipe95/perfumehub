package br.com.perfumehub.produto;

import br.com.perfumehub.categoria.Categoria;
import br.com.perfumehub.categoria.CategoriaRepository;
import br.com.perfumehub.estoque.EntradaEstoque;
import br.com.perfumehub.estoque.EntradaEstoqueItemDTO;
import br.com.perfumehub.estoque.EntradaEstoqueLoteDTO;
import br.com.perfumehub.estoque.EntradaEstoqueRepository;
import br.com.perfumehub.estoque.EntradaEstoqueService;
import br.com.perfumehub.exception.ConflitoException;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Consultas com filtros, histórico de compras, inativação e controle de
 * versão na edição, contra o PostgreSQL real.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProdutoConsultaEInativacaoIntegrationTest {

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private EntradaEstoqueService entradaEstoqueService;

    @Autowired
    private EntradaEstoqueRepository entradaEstoqueRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveFiltrarPorNomeCategoriaESituacaoOrdenandoPorNome() {
        String sufixo = UUID.randomUUID().toString();
        Categoria masculino = categoriaRepository.save(new Categoria("Masc " + sufixo, null));
        Categoria feminino = categoriaRepository.save(new Categoria("Fem " + sufixo, null));

        Produto zeta = produtoRepository.save(new Produto("Zeta " + sufixo, new BigDecimal("10.00"), masculino));
        Produto alfa = produtoRepository.save(new Produto("alfa " + sufixo, new BigDecimal("10.00"), masculino));
        Produto beta = produtoRepository.save(new Produto("Beta " + sufixo, new BigDecimal("10.00"), feminino));
        beta.inativar();
        entityManager.flush();
        entityManager.clear();

        List<Produto> todosDoTeste = produtoService.listar(sufixo.toUpperCase(), null, null);
        assertEquals(
                List.of(alfa.getId(), beta.getId(), zeta.getId()),
                todosDoTeste.stream().map(Produto::getId).toList()
        );

        List<Produto> masculinos = produtoService.listar(sufixo, masculino.getId(), null);
        assertEquals(Set.of(alfa.getId(), zeta.getId()),
                Set.copyOf(masculinos.stream().map(Produto::getId).toList()));

        List<Produto> ativos = produtoService.listar(sufixo, null, true);
        assertFalse(ativos.stream().anyMatch(p -> p.getId().equals(beta.getId())));

        List<Produto> inativos = produtoService.listar(sufixo, null, false);
        assertEquals(List.of(beta.getId()), inativos.stream().map(Produto::getId).toList());

        // Categoria vem carregada junto (o mapeamento ocorre fora da transação).
        assertEquals(masculino.getNome(), masculinos.getFirst().getCategoria().getNome());
    }

    @Test
    void deveIndicarQuaisProdutosPossuemCompras() {
        Categoria categoria = categoriaRepository.save(new Categoria("Cat " + UUID.randomUUID(), null));
        Produto comCompra = produtoRepository.save(new Produto("Com compra", new BigDecimal("10.00"), categoria));
        Produto semCompra = produtoRepository.save(new Produto("Sem compra", new BigDecimal("10.00"), categoria));

        entradaEstoqueService.registrar(comCompra.getId(), LocalDate.now(), 2, new BigDecimal("5.00"));
        entityManager.flush();

        assertEquals(
                Set.of(comCompra.getId()),
                produtoService.idsComCompras(List.of(comCompra, semCompra))
        );
        assertTrue(produtoService.possuiCompras(comCompra.getId()));
        assertFalse(produtoService.possuiCompras(semCompra.getId()));
    }

    @Test
    void deveListarHistoricoDoMaisRecenteParaOMaisAntigo() {
        Categoria categoria = categoriaRepository.save(new Categoria("Cat " + UUID.randomUUID(), null));
        Produto produto = produtoRepository.save(new Produto("Histórico", new BigDecimal("10.00"), categoria));

        entradaEstoqueService.registrar(produto.getId(), LocalDate.of(2026, 1, 10), 1, new BigDecimal("5.00"));
        entradaEstoqueService.registrar(produto.getId(), LocalDate.of(2026, 3, 5), 1, new BigDecimal("6.00"));
        entradaEstoqueService.registrar(produto.getId(), LocalDate.of(2026, 2, 1), 1, new BigDecimal("7.00"));
        entityManager.flush();

        List<LocalDate> datas = entradaEstoqueService.listarPorProduto(produto.getId())
                .stream()
                .map(EntradaEstoque::getDataCompra)
                .toList();

        assertEquals(
                List.of(LocalDate.of(2026, 3, 5), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 10)),
                datas
        );
    }

    @Test
    void deveRecusarCompraDeProdutoInativo() {
        Categoria categoria = categoriaRepository.save(new Categoria("Cat " + UUID.randomUUID(), null));
        Produto ativo = produtoRepository.save(new Produto("Ativo", new BigDecimal("10.00"), categoria));
        Produto inativo = produtoRepository.save(new Produto("Inativo", new BigDecimal("10.00"), categoria));
        inativo.inativar();
        entityManager.flush();

        long entradasAntes = entradaEstoqueRepository.count();

        EntradaEstoqueLoteDTO lote = new EntradaEstoqueLoteDTO(
                LocalDate.now(),
                List.of(
                        new EntradaEstoqueItemDTO(inativo.getId(), 3, new BigDecimal("8.00")),
                        new EntradaEstoqueItemDTO(ativo.getId(), 3, new BigDecimal("8.00"))
                )
        );

        ConflitoException exception = assertThrows(
                ConflitoException.class,
                () -> entradaEstoqueService.registrarLote(lote)
        );

        assertEquals(
                "O produto \"Inativo\" está inativo. Reative-o antes de registrar compras.",
                exception.getMessage()
        );
        assertEquals(entradasAntes, entradaEstoqueRepository.count());
        assertEquals(0, inativo.getQuantidadeEstoque());
    }

    @Test
    void deveIncrementarVersaoERecusarEdicaoComVersaoAntiga() {
        Categoria categoria = categoriaRepository.save(new Categoria("Cat " + UUID.randomUUID(), null));
        Produto produto = produtoRepository.saveAndFlush(new Produto("Versionado", new BigDecimal("10.00"), categoria));
        Long versaoLida = produto.getVersao();

        Produto atualizado = produtoService.atualizar(produto.getId(), new ProdutoAtualizacaoDTO(
                "Versionado 2", new BigDecimal("12.00"), categoria.getId(), versaoLida
        ));

        assertEquals(versaoLida + 1, atualizado.getVersao());

        ConflitoException exception = assertThrows(ConflitoException.class, () ->
                produtoService.atualizar(produto.getId(), new ProdutoAtualizacaoDTO(
                        "Sobrescrita indevida", new BigDecimal("1.00"), categoria.getId(), versaoLida
                )));

        assertEquals(Produto.MENSAGEM_VERSAO_DESATUALIZADA, exception.getMessage());
        assertEquals("Versionado 2", produtoRepository.findById(produto.getId()).orElseThrow().getNome());
    }

    @Test
    void deveInativarEReativarPersistindoSituacao() {
        Categoria categoria = categoriaRepository.save(new Categoria("Cat " + UUID.randomUUID(), null));
        Produto produto = produtoRepository.saveAndFlush(new Produto("Situação", new BigDecimal("10.00"), categoria));

        produtoService.inativar(produto.getId());
        entityManager.clear();
        assertFalse(produtoRepository.findById(produto.getId()).orElseThrow().isAtivo());

        produtoService.reativar(produto.getId());
        entityManager.clear();
        assertTrue(produtoRepository.findById(produto.getId()).orElseThrow().isAtivo());
    }
}
