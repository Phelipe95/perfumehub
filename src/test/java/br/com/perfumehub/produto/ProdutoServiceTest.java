package br.com.perfumehub.produto;

import static br.com.perfumehub.produto.ProdutoFixtures.comEstoque;

import br.com.perfumehub.categoria.Categoria;
import br.com.perfumehub.categoria.CategoriaRepository;
import br.com.perfumehub.estoque.CompraInicialDTO;
import br.com.perfumehub.estoque.EntradaEstoqueRepository;
import br.com.perfumehub.estoque.EntradaEstoqueService;
import br.com.perfumehub.exception.ConflitoException;
import br.com.perfumehub.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private EntradaEstoqueService entradaEstoqueService;

    @Mock
    private EntradaEstoqueRepository entradaEstoqueRepository;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void deveListarTodosOsProdutos() {

        when(produtoRepository.buscar(null, null, null))
                .thenReturn(List.of());

        List<Produto> resultado = produtoService.listarTodos();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveListarProdutosCadastrados() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto1 = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        Produto produto2 = comEstoque(new Produto(
                "Quasar",
                new BigDecimal("120.00"),
                categoria
        ), 15);

        when(produtoRepository.buscar(null, null, null))
                .thenReturn(List.of(produto1, produto2));

        List<Produto> resultado = produtoService.listarTodos();
        assertEquals(
                2,
                resultado.size()
        );
        assertEquals(
                "Malbec",
                resultado.get(0).getNome()
        );
        assertEquals(
                "Quasar",
                resultado.get(1).getNome()
        );

        verify(produtoRepository).buscar(null, null, null);
    }

    @Test
    void deveBuscarProdutoPorId() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto= comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        Produto resultado = produtoService.buscarPorId(1L);

        assertEquals(
                "Malbec",
                resultado.getNome()
        );

        verify(produtoRepository).findById(1L);
    }

    @Test
    void deveLancarExcecaoQuandoProdutoNaoExiste() {
        when(produtoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> produtoService.buscarPorId(99L)
        );

        verify(produtoRepository).findById(99L);
    }

    @Test
    void deveCadastrarProdutoComCategoriaExistente() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        ProdutoCadastroDTO dto = new ProdutoCadastroDTO(
                "Malbec",
                new BigDecimal("150.00"),
                1L,
                null
        );

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        when(produtoRepository.save(any(Produto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Produto produtoSalvo = produtoService.cadastrar(dto);

        assertEquals("Malbec", produtoSalvo.getNome());
        assertEquals(new BigDecimal("150.00"), produtoSalvo.getPreco());
        assertEquals(0, produtoSalvo.getQuantidadeEstoque());
        assertNull(produtoSalvo.getCustoMedio());
        assertSame(categoria, produtoSalvo.getCategoria());

        verify(categoriaRepository).findById(1L);
        verify(produtoRepository).save(any(Produto.class));
        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveExcluirProdutoPorId() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(entradaEstoqueRepository.existsByProduto_Id(1L))
                .thenReturn(false);

        produtoService.excluirPorId(1L);

        verify(produtoRepository).findById(1L);
        verify(entradaEstoqueRepository).existsByProduto_Id(1L);
        verify(produtoRepository).delete(produto);
    }

    @Test
    void deveLancarExcecaoAoFalharExclusao() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 3);

        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(entradaEstoqueRepository.existsByProduto_Id(1L))
                .thenReturn(false);

        doThrow(new RuntimeException("Erro ao excluir."))
                .when(produtoRepository)
                .delete(produto);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> produtoService.excluirPorId(1L)
        );

        assertEquals("Erro ao excluir.", exception.getMessage());

        verify(produtoRepository).delete(produto);
    }

    @Test
    void deveLancarExcecaoAoExcluirProdutoInexistente() {
        when(produtoRepository.findById(99L))
                .thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> produtoService.excluirPorId(99L)
        );

        assertEquals("Produto não encontrado.", exception.getMessage());

        verify(produtoRepository).findById(99L);
        verifyNoInteractions(entradaEstoqueRepository);
        verify(produtoRepository, never()).delete(any(Produto.class));
    }

    @Test
    void deveLancarExcecaoAoCadastrarComCategoriaInexistente() {
        when(categoriaRepository.findById(99L))
                .thenReturn(Optional.empty());

        ProdutoCadastroDTO dto = new ProdutoCadastroDTO(
                "Malbec",
                new BigDecimal("150.00"),
                99L,
                null
        );

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> produtoService.cadastrar(dto)
        );

        verify(categoriaRepository).findById(99L);
        verify(produtoRepository, never()).save(any(Produto.class));
    }

    @Test
    void deveAtualizarProdutoComCategoriaExistente() {
        Categoria categoria1 = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Categoria categoria2 = new Categoria(
                "Feminino",
                "Perfumes femininos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria1
        ), 10);

        ProdutoAtualizacaoDTO atualizacaoDTO = new ProdutoAtualizacaoDTO(
                "Lily",
                new BigDecimal("180.00"),
                2L,
                0L
        );

        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(categoriaRepository.findById(2L))
                .thenReturn(Optional.of(categoria2));

        ReflectionTestUtils.setField(produto, "versao", 0L);

        when(produtoRepository.saveAndFlush(produto))
                .thenReturn(produto);

        Produto resultado = produtoService.atualizar(1L, atualizacaoDTO);

        assertEquals("Lily", resultado.getNome());
        assertEquals(new BigDecimal("180.00"), resultado.getPreco());
        assertEquals(10, resultado.getQuantidadeEstoque());
        assertSame(categoria2, resultado.getCategoria());

        verify(produtoRepository).findById(1L);
        verify(categoriaRepository).findById(2L);
        verify(produtoRepository).saveAndFlush(produto);
    }

    @Test
    void deveLancarExcecaoAoAtualizarProdutoInexistente() {
        ProdutoAtualizacaoDTO dto = new ProdutoAtualizacaoDTO(
                "Lily",
                new BigDecimal("180.00"),
                2L,
                0L
        );

        when(produtoRepository.findById(99L))
                .thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> produtoService.atualizar(99L, dto)
        );

        assertEquals("Produto não encontrado.", exception.getMessage());

        verify(produtoRepository).findById(99L);
        verifyNoInteractions(categoriaRepository);
        verify(produtoRepository, never()).saveAndFlush(any(Produto.class));
    }

    @Test
    void deveLancarExcecaoAoAtualizarComCategoriaInexistente() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        ProdutoAtualizacaoDTO dto = new ProdutoAtualizacaoDTO(
                "Lily",
                new BigDecimal("180.00"),
                99L,
                0L
        );

        ReflectionTestUtils.setField(produto, "versao", 0L);

        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(categoriaRepository.findById(99L))
                .thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> produtoService.atualizar(1L, dto)
        );

        assertEquals("Categoria não encontrada.", exception.getMessage());
        assertEquals("Malbec", produto.getNome());
        assertEquals(new BigDecimal("150.00"), produto.getPreco());
        assertEquals(10, produto.getQuantidadeEstoque());
        assertSame(categoria, produto.getCategoria());

        verify(produtoRepository).findById(1L);
        verify(categoriaRepository).findById(99L);
        verify(produtoRepository, never()).saveAndFlush(any(Produto.class));
    }

    @Test
    void deveCadastrarProdutoComCompraInicial() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        CompraInicialDTO compraInicial = new CompraInicialDTO(
                LocalDate.of(2026,11,21),
                10,
                new BigDecimal("100.00")
        );

        ProdutoCadastroDTO dto = new ProdutoCadastroDTO(
                "Malbec",
                new BigDecimal("100.00"),
                1L,
                compraInicial
        );

        when(categoriaRepository.findById(1L))
                .thenReturn(Optional.of(categoria));

        when(produtoRepository.save(any(Produto.class)))
                .thenAnswer(invocation -> {
                    Produto produto = invocation.getArgument(0);
                    ReflectionTestUtils.setField(produto, "id", 2L);
                    return produto;
                });

        Produto resultado = produtoService.cadastrar(dto);

        assertEquals(2L, resultado.getId());
        assertEquals("Malbec", resultado.getNome());
        assertEquals(new BigDecimal("100.00"), resultado.getPreco());
        assertEquals(categoria, resultado.getCategoria());

        verify(produtoRepository).save(any(Produto.class));

        verify(entradaEstoqueService).registrar(
                resultado,
                compraInicial.dataCompra(),
                compraInicial.quantidade(),
                compraInicial.custoUnitario()
        );
    }

    @Test
    void deveImpedirExclusaoDeProdutoComComprasRegistradas() {
        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto = comEstoque(new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        ), 10);

        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        when(entradaEstoqueRepository.existsByProduto_Id(1L))
                .thenReturn(true);

        ConflitoException exception = assertThrows(
                ConflitoException.class,
                () -> produtoService.excluirPorId(1L)
        );

        assertEquals(
                "Não é possível excluir um produto com compras registradas. Inative-o.",
                exception.getMessage()
        );

        verify(produtoRepository, never()).delete(any(Produto.class));
    }

    @Test
    void deveRejeitarAtualizacaoComVersaoDesatualizada() {
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                new Categoria("Masculino", null)
        );
        ReflectionTestUtils.setField(produto, "versao", 3L);

        ProdutoAtualizacaoDTO dto = new ProdutoAtualizacaoDTO(
                "Lily",
                new BigDecimal("180.00"),
                2L,
                2L
        );

        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));

        assertThrows(
                ConflitoException.class,
                () -> produtoService.atualizar(1L, dto)
        );

        assertEquals("Malbec", produto.getNome());
        verifyNoInteractions(categoriaRepository);
        verify(produtoRepository, never()).saveAndFlush(any(Produto.class));
    }

    @Test
    void deveInativarEReativarProduto() {
        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                new Categoria("Masculino", null)
        );

        when(produtoRepository.findById(1L))
                .thenReturn(Optional.of(produto));
        when(produtoRepository.saveAndFlush(produto))
                .thenReturn(produto);

        assertFalse(produtoService.inativar(1L).isAtivo());
        assertTrue(produtoService.reativar(1L).isAtivo());

        verify(produtoRepository, times(2)).saveAndFlush(produto);
    }

    @Test
    void deveNormalizarFiltroDeNomeAoListar() {
        when(produtoRepository.buscar("%malbec%", 1L, true))
                .thenReturn(List.of());

        produtoService.listar("  MalBec ", 1L, true);

        verify(produtoRepository).buscar("%malbec%", 1L, true);
    }

    @Test
    void deveIgnorarFiltroDeNomeEmBranco() {
        produtoService.listar("   ", null, null);

        verify(produtoRepository).buscar(null, null, null);
    }

    @Test
    void naoDeveConsultarComprasParaListaVazia() {
        assertTrue(produtoService.idsComCompras(List.of()).isEmpty());

        verifyNoInteractions(entradaEstoqueRepository);
    }
}
