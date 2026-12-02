package br.com.perfumehub.produto;

import static br.com.perfumehub.produto.ProdutoFixtures.comEstoque;

import br.com.perfumehub.categoria.Categoria;
import br.com.perfumehub.estoque.CompraInicialDTO;
import br.com.perfumehub.estoque.EntradaEstoque;
import br.com.perfumehub.estoque.EntradaEstoqueService;
import br.com.perfumehub.exception.ConflitoException;
import br.com.perfumehub.exception.RecursoNaoEncontradoException;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService produtoService;

    @MockitoBean
    private EntradaEstoqueService entradaEstoqueService;

    @Test
    void deveRetornar404QuandoProdutoNaoExiste() throws Exception {

        Long id = 9999L;

        when(produtoService.buscarPorId(id))
                .thenThrow(new RecursoNaoEncontradoException("Produto não encontrado."));

        mockMvc.perform(get("/produtos/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erros[0]")
                        .value("Produto não encontrado."));
    }

    @Test
    void deveRetornar400QuandoProdutoForInvalido() throws Exception {

        String json = """
                {
                    "nome": "",
                    "preco": -50,
                    "categoriaId": null
                }
                """;

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.length()").value(3))
                .andExpect(jsonPath("$.campos.length()").value(3))
                .andExpect(jsonPath("$.campos[?(@.campo == 'nome')].mensagem")
                        .value(hasItem("O nome do produto é obrigatório.")))
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("O nome do produto é obrigatório.")))
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("O valor não pode ser negativo.")))
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("A categoria do produto é obrigatória.")));
    }

    @Test
    void deveRetornar400QuandoJsonForMalFormado() throws Exception {

        String json = """
            {
                "nome": "Malbec",
                "preco": 150,
                "categoriaId: 1
            }
            """;

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0]")
                        .value("JSON inválido ou dados incompatíveis com o formato esperado."));
    }

    @Test
    void deveRetornar404AoAtualizarProdutoInexistente() throws Exception {

        String json = """
            {
                "nome": "Lily",
                "preco": 180.00,
                "categoriaId": 2,
                "versao": 0
            }
            """;

        when(produtoService.atualizar(eq(99L), any(ProdutoAtualizacaoDTO.class)))
                .thenThrow(new RecursoNaoEncontradoException("Produto não encontrado."));

        mockMvc.perform(put("/produtos/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erros[0]")
                        .value("Produto não encontrado."));
    }

    @Test
    void deveRetornar400AoAtualizarProdutoComDadosInvalidos() throws Exception {
        String json = """
                {
                    "nome": "",
                    "preco": -50,
                    "categoriaId": null
                }
                """;

        mockMvc.perform(put("/produtos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.length()").value(4))
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("O nome do produto é obrigatório.")))
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("O valor não pode ser negativo.")))
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("A categoria do produto é obrigatória.")))
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("A versão do produto é obrigatória.")));

        verifyNoInteractions(produtoService);
    }

    @Test
    void deveAtualizarProdutoERetornar200() throws Exception {
        String json = """
                {
                    "nome": "Lily",
                    "preco": 180.00,
                    "categoriaId": 2,
                    "versao": 0
                }
                """;

        Categoria categoria = new Categoria(
                "Feminino",
                "Perfumes femininos"
        );

        ReflectionTestUtils.setField(categoria, "id", 2L);

        Produto produto = comEstoque(new Produto(
                "Lily",
                new BigDecimal("180.00"),
                categoria
        ), 5);

        ReflectionTestUtils.setField(produto, "id", 1L);
        ReflectionTestUtils.setField(produto, "versao", 1L);

        when(produtoService.atualizar(eq(1L), any(ProdutoAtualizacaoDTO.class)))
                .thenReturn(produto);
        when(produtoService.possuiCompras(1L)).thenReturn(true);

        mockMvc.perform(put("/produtos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Lily"))
                .andExpect(jsonPath("$.preco").value(180.00))
                .andExpect(jsonPath("$.quantidadeEstoque").value(5))
                .andExpect(jsonPath("$.categoriaId").value(2))
                .andExpect(jsonPath("$.categoriaNome").value("Feminino"))
                .andExpect(jsonPath("$.custoMedio").value(100.00))
                .andExpect(jsonPath("$.margem").value(80.00))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.possuiCompras").value(true))
                .andExpect(jsonPath("$.versao").value(1));

        ProdutoAtualizacaoDTO dtoEsperado = new ProdutoAtualizacaoDTO(
                "Lily",
                new BigDecimal("180.00"),
                2L,
                0L
        );

        verify(produtoService).atualizar(1L, dtoEsperado);
    }

    @Test
    void deveRetornar404AoAtualizarComCategoriaInexistente() throws Exception {
        String json = """
            {
                "nome": "Lily",
                "preco": 180.00,
                "categoriaId": 99,
                "versao": 0
            }
            """;

        when(produtoService.atualizar(eq(1L), any(ProdutoAtualizacaoDTO.class)))
                .thenThrow(new RecursoNaoEncontradoException("Categoria não encontrada."));

        mockMvc.perform(put("/produtos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erros[0]")
                        .value("Categoria não encontrada."));

    }

    @Test
    void deveRetornar400AoAtualizarComJsonMalFormado() throws Exception {
        String json = """
            {
                "nome": "Lily",
                "preco": 180.00,
                "categoriaId": 2
            """;

        mockMvc.perform(put("/produtos/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0]")
                        .value("JSON inválido ou dados incompatíveis com o formato esperado."));

        verifyNoInteractions(produtoService);
    }

    @Test
    void deveExcluirProdutoERetornar204() throws Exception {

        mockMvc.perform(delete("/produtos/{id}", 1L))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(produtoService).excluirPorId(1L);
    }

    @Test
    void deveRetornar404AoExcluirProdutoInexistente() throws Exception {
        doThrow(new RecursoNaoEncontradoException("Produto não encontrado."))
                .when(produtoService)
                .excluirPorId(99L);

        mockMvc.perform(delete("/produtos/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erros[0]")
                        .value("Produto não encontrado."));

        verify(produtoService).excluirPorId(99L);
    }

    @Test
    void deveCadastrarProdutoComCompraInicialERetornar201() throws Exception {
        String json = """
        {
            "nome": "Malbec",
            "preco": 150.00,
            "categoriaId": 1,
            "compraInicial": {
                "dataCompra": "2026-11-21",
                "quantidade": 10,
                "custoUnitario": 100.00
            }
        }
        """;

        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        ReflectionTestUtils.setField(categoria, "id", 1L);

        Produto produto = new Produto(
                "Malbec",
                new BigDecimal("150.00"),
                categoria
        );

        produto.registrarEntrada(10, new BigDecimal("100.00"));

        ReflectionTestUtils.setField(produto, "id", 2L);

        when(produtoService.cadastrar(any(ProdutoCadastroDTO.class)))
                .thenReturn(produto);

        mockMvc.perform(post("/produtos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nome").value("Malbec"))
                .andExpect(jsonPath("$.preco").value(150.00))
                .andExpect(jsonPath("$.quantidadeEstoque").value(10))
                .andExpect(jsonPath("$.categoriaId").value(1));

        CompraInicialDTO compraEsperada = new CompraInicialDTO(
                LocalDate.of(2026,11,21),
                10,
                new BigDecimal("100.00")
        );

        ProdutoCadastroDTO dtoEsperado = new ProdutoCadastroDTO(
                "Malbec",
                new BigDecimal("150.00"),
                1L,
                compraEsperada
        );

        verify(produtoService).cadastrar(dtoEsperado);
    }

    @Test
    void deveRetornar400AoCadastrarProdutoComCompraInicialInvalida() throws Exception {
        String json = """
        {
            "nome": "Malbec",
            "preco": 150.00,
            "categoriaId": 1,
            "compraInicial": {
                "dataCompra": null,
                "quantidade": 0,
                "custoUnitario": -0.01
            }
        }
        """;

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.length()").value(3))
                .andExpect(jsonPath("$.erros").value(hasItem("A data da compra é obrigatória.")))
                .andExpect(jsonPath("$.erros").value(hasItem("A quantidade deve ser maior que zero.")))
                .andExpect(jsonPath("$.erros").value(hasItem("O custo unitário não pode ser negativo.")));

        verifyNoInteractions(produtoService);
    }

    @Test
    void deveRetornar400AoCadastrarCompraInicialComDataFutura() throws Exception {
        String json = """
        {
            "nome": "Malbec",
            "preco": 150.00,
            "categoriaId": 1,
            "compraInicial": {
                  "dataCompra": "%s",
                  "quantidade": 10,
                  "custoUnitario": 100.00
            }
        }
        """.formatted(LocalDate.now().plusDays(2));

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0]").value("A data da compra não pode estar no futuro."))
                .andExpect(jsonPath("$.campos[0].campo").value("compraInicial.dataCompra"));

        verifyNoInteractions(produtoService);
    }

    @Test
    void deveRetornar400AoCadastrarProdutoComNomeEPrecoAcimaDosLimites()
            throws Exception {
        String json = """
            {
                "nome": "%s",
                "preco": 100000000.00,
                    "categoriaId": 1
            }
            """.formatted("a".repeat(151));

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.length()").value(2))
                .andExpect(jsonPath("$.erros").value(hasItem(
                        "O nome do produto deve ter no máximo 150 caracteres."
                )))
                .andExpect(jsonPath("$.erros").value(hasItem(
                        "O preço do produto deve ter até 8 dígitos inteiros e 2 casas decimais."
                )));

        verifyNoInteractions(produtoService);
    }

    @Test
    void deveRetornar409AoExcluirProdutoComComprasRegistradas() throws Exception {
        doThrow(new ConflitoException(
                "Não é possível excluir um produto com compras registradas. Inative-o."
        ))
                .when(produtoService)
                .excluirPorId(1L);

        mockMvc.perform(delete("/produtos/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros[0]")
                        .value("Não é possível excluir um produto com compras registradas. Inative-o."));

        verify(produtoService).excluirPorId(1L);
    }

    @Test
    void deveListarProdutosComFiltrosEIndicadorDeCompras() throws Exception {
        Categoria categoria = new Categoria("Masculino", null);
        ReflectionTestUtils.setField(categoria, "id", 1L);

        Produto comCompras = comEstoque(new Produto("Malbec", new BigDecimal("150.00"), categoria), 2);
        ReflectionTestUtils.setField(comCompras, "id", 1L);

        Produto semCompras = new Produto("Quasar", new BigDecimal("120.00"), categoria);
        ReflectionTestUtils.setField(semCompras, "id", 2L);

        List<Produto> produtos = List.of(comCompras, semCompras);

        when(produtoService.listar("mal", 1L, true)).thenReturn(produtos);
        when(produtoService.idsComCompras(produtos)).thenReturn(Set.of(1L));

        mockMvc.perform(get("/produtos")
                        .param("nome", "mal")
                        .param("categoriaId", "1")
                        .param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].possuiCompras").value(true))
                .andExpect(jsonPath("$[0].categoriaNome").value("Masculino"))
                .andExpect(jsonPath("$[1].possuiCompras").value(false))
                .andExpect(jsonPath("$[1].custoMedio").isEmpty());
    }

    @Test
    void deveAceitarValoresMonetariosEnviadosComoTextoSemPerderPrecisao() throws Exception {
        String json = """
            {
                "nome": "Malbec",
                "preco": "150.10",
                "categoriaId": 1,
                "compraInicial": {
                    "dataCompra": "2026-11-21",
                    "quantidade": 3,
                    "custoUnitario": "99.99"
                }
            }
            """;

        Categoria categoria = new Categoria("Masculino", null);
        ReflectionTestUtils.setField(categoria, "id", 1L);
        Produto produto = new Produto("Malbec", new BigDecimal("150.10"), categoria);
        ReflectionTestUtils.setField(produto, "id", 1L);

        when(produtoService.cadastrar(any(ProdutoCadastroDTO.class))).thenReturn(produto);

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        verify(produtoService).cadastrar(new ProdutoCadastroDTO(
                "Malbec",
                new BigDecimal("150.10"),
                1L,
                new CompraInicialDTO(LocalDate.of(2026, 11, 21), 3, new BigDecimal("99.99"))
        ));
    }

    @Test
    void deveRetornar400ParaIdInvalido() throws Exception {
        mockMvc.perform(get("/produtos/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0]")
                        .value("O parâmetro 'id' possui um valor inválido."));

        verifyNoInteractions(produtoService);
    }

    @Test
    void deveRetornar405ComCorpoPadronizado() throws Exception {
        mockMvc.perform(post("/produtos/{id}", 1L))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.erros[0]")
                        .value("Método HTTP não suportado para este recurso."));
    }

    @Test
    void deveRetornar500SemExporDetalhesInternos() throws Exception {
        when(produtoService.buscarPorId(1L))
                .thenThrow(new IllegalStateException("detalhe interno"));

        mockMvc.perform(get("/produtos/{id}", 1L))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.erros[0]")
                        .value("Ocorreu um erro inesperado. Tente novamente mais tarde."));
    }

    @Test
    void deveInativarProduto() throws Exception {
        Categoria categoria = new Categoria("Masculino", null);
        ReflectionTestUtils.setField(categoria, "id", 1L);

        Produto produto = new Produto("Malbec", new BigDecimal("150.00"), categoria);
        ReflectionTestUtils.setField(produto, "id", 1L);
        produto.inativar();

        when(produtoService.inativar(1L)).thenReturn(produto);

        mockMvc.perform(patch("/produtos/{id}/inativar", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        verify(produtoService).inativar(1L);
    }

    @Test
    void deveReativarProduto() throws Exception {
        Categoria categoria = new Categoria("Masculino", null);
        ReflectionTestUtils.setField(categoria, "id", 1L);

        Produto produto = new Produto("Malbec", new BigDecimal("150.00"), categoria);
        ReflectionTestUtils.setField(produto, "id", 1L);

        when(produtoService.reativar(1L)).thenReturn(produto);

        mockMvc.perform(patch("/produtos/{id}/reativar", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void deveListarHistoricoDeComprasDoProduto() throws Exception {
        Categoria categoria = new Categoria("Masculino", null);
        Produto produto = new Produto("Malbec", new BigDecimal("150.00"), categoria);
        ReflectionTestUtils.setField(produto, "id", 1L);

        EntradaEstoque entrada = new EntradaEstoque(
                produto,
                LocalDate.of(2026, 11, 21),
                10,
                new BigDecimal("90.00")
        );
        ReflectionTestUtils.setField(entrada, "id", 5L);

        when(entradaEstoqueService.listarPorProduto(1L)).thenReturn(List.of(entrada));

        mockMvc.perform(get("/produtos/{id}/entradas", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].produtoId").value(1))
                .andExpect(jsonPath("$[0].dataCompra").value("2026-11-21"))
                .andExpect(jsonPath("$[0].quantidade").value(10))
                .andExpect(jsonPath("$[0].custoUnitario").value(90.00));
    }
}
