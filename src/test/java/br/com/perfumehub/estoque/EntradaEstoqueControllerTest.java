package br.com.perfumehub.estoque;

import static br.com.perfumehub.produto.ProdutoFixtures.comEstoque;

import br.com.perfumehub.categoria.Categoria;
import br.com.perfumehub.exception.ConflitoException;
import br.com.perfumehub.produto.Produto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.dao.OptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import br.com.perfumehub.exception.RecursoNaoEncontradoException;

import static org.hamcrest.Matchers.hasItem;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EntradaEstoqueController.class)
class EntradaEstoqueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EntradaEstoqueService entradaEstoqueService;

    @Test
    void deveRegistrarEntradaERetornar201() throws Exception {
        String json = """
                {
                    "produtoId": 1,
                    "dataCompra": "2026-11-08",
                    "quantidade": 10,
                    "custoUnitario": 100.00
                }
                """;

        Categoria categoria = new Categoria(
                "Feminino",
                "Perfumes femininos"
        );

        Produto produto = comEstoque(new Produto(
                "Lily",
                new BigDecimal("180.00"),
                categoria
        ), 5);

        ReflectionTestUtils.setField(produto, "id", 1L);

        LocalDate dataCompra = LocalDate.of(2026, 11, 8);
        BigDecimal custoUnitario = new BigDecimal("100.00");

        EntradaEstoque entrada = new EntradaEstoque(
                produto,
                dataCompra,
                10,
                custoUnitario
        );

        ReflectionTestUtils.setField(entrada, "id", 2L);

        when(entradaEstoqueService.registrar(1L, dataCompra, 10, custoUnitario))
                .thenReturn(entrada);

        mockMvc.perform(post("/entradas-estoque")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.produtoId").value(1))
                .andExpect(jsonPath("$.dataCompra").value("2026-11-08"))
                .andExpect(jsonPath("$.quantidade").value(10))
                .andExpect(jsonPath("$.custoUnitario").value(100.0));
    }

    @Test
    void deveRetornar404AoRegistrarEntradaParaProdutoInexistente() throws Exception {
        String json = """
                {
                    "produtoId": 99,
                    "dataCompra": "2026-11-08",
                    "quantidade": 10,
                    "custoUnitario": 100.00
                }
                """;

        LocalDate dataCompra = LocalDate.of(2026, 11, 8);
        BigDecimal custoUnitario = new BigDecimal("100.00");

        when(entradaEstoqueService.registrar(99L, dataCompra, 10, custoUnitario))
                .thenThrow(new RecursoNaoEncontradoException("Produto não encontrado."));

        mockMvc.perform(post("/entradas-estoque")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erros[0]").value("Produto não encontrado."));
    }

    @Test
    void deveRetornar400AoRegistrarEntradaSemCamposObrigatorios() throws Exception {
        String json = "{}";

        mockMvc.perform(post("/entradas-estoque")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.length()").value(4));

        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveRetornar400AoRegistrarEntradaComQuantidadeZeroECustoNegativo() throws Exception {
        String json = """
        {
            "produtoId": 1,
            "dataCompra": "2026-11-08",
            "quantidade": 0,
            "custoUnitario": -0.01
        }
        """;

        mockMvc.perform(post("/entradas-estoque")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("A quantidade deve ser maior que zero.")))
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("O custo unitário não pode ser negativo.")))
                .andExpect(jsonPath("$.erros.length()").value(2));

        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveRetornar400AoRegistrarEntradaComCustoComMaisDeDuasCasasDecimais() throws Exception {
        String json = """
        {
            "produtoId": 1,
            "dataCompra": "2026-11-08",
            "quantidade": 10,
            "custoUnitario": 100.001
        }
        """;

        mockMvc.perform(post("/entradas-estoque")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros")
                        .value(hasItem("O custo unitário deve ter até 8 dígitos inteiros e 2 casas decimais.")))
                .andExpect(jsonPath("$.erros.length()").value(1));

        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveRetornar400AoRegistrarEntradaComJsonMalformado() throws Exception {
        String json = """
        {
            "produtoId": 1,
            "dataCompra": "2026-11-08",
            "quantidade": 10,
            "custoUnitario": 100.00
        """;

        mockMvc.perform(post("/entradas-estoque")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0]")
                        .value("JSON inválido ou dados incompatíveis com o formato esperado."));

        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveRetornar409AoRegistrarEntradaComCustoAtualDesconhecido() throws Exception {
        String json = """
        {
            "produtoId": 1,
            "dataCompra": "2026-11-22",
            "quantidade": 10,
            "custoUnitario": 100.00
        }
        """;

        when(entradaEstoqueService.registrar(
                1L,
                LocalDate.of(2026, 11, 22),
                10,
                new BigDecimal("100.00")
        )).thenThrow(new ConflitoException(
                "O estoque atual possui custo desconhecido."
        ));

        mockMvc.perform(post("/entradas-estoque")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros[0]")
                        .value("O estoque atual possui custo desconhecido."));

        verify(entradaEstoqueService).registrar(
                1L,
                LocalDate.of(2026, 11, 22),
                10,
                new BigDecimal("100.00")
        );
    }

    @Test
    void deveRetornar409AoRegistrarEntradaAcimaDoLimiteDeEstoque() throws Exception {
        String json = """
        {
            "produtoId": 1,
            "dataCompra": "2026-11-22",
            "quantidade": 1,
            "custoUnitario": 100.00
        }
        """;

        when(entradaEstoqueService.registrar(
                1L,
                LocalDate.of(2026, 11, 22),
                1,
                new BigDecimal("100.00")
        )).thenThrow(new ConflitoException(
                "A entrada ultrapassa o limite de quantidade em estoque."
        ));

        mockMvc.perform(post("/entradas-estoque")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros[0]")
                        .value("A entrada ultrapassa o limite de quantidade em estoque."));

        verify(entradaEstoqueService).registrar(
                1L,
                LocalDate.of(2026, 11, 22),
                1,
                new BigDecimal("100.00")
        );
    }

    @Test
    void deveRetornar409QuandoHouverConflitoDeConcorrencia() throws Exception {
        String json = """
        {
            "produtoId": 1,
            "dataCompra": "2026-11-22",
            "quantidade": 10,
            "custoUnitario": 100.00
        }
        """;

        when(entradaEstoqueService.registrar(
                1L,
                LocalDate.of(2026, 11, 22),
                10,
                new BigDecimal("100.00")
        )).thenThrow(new OptimisticLockingFailureException(
                "Conflito de versão simulado."
        ));

        mockMvc.perform(post("/entradas-estoque")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erros[0]")
                        .value("O produto foi alterado por outra operação. Atualize os dados e tente novamente."));

        verify(entradaEstoqueService).registrar(
                1L,
                LocalDate.of(2026, 11, 22),
                10,
                new BigDecimal("100.00")
        );
    }

    @Test
    void deveRetornar400AoRegistrarLoteSemItens() throws Exception {
        String json = """
            {
                "dataCompra": "2026-11-25",
                "itens": []
            }
            """;

        mockMvc.perform(post("/entradas-estoque/lote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros").value(hasItem(
                        "A compra deve conter pelo menos um item."
                )));

        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveRetornar400AoRegistrarLoteComItemInvalido() throws Exception {
        String json = """
            {
                "dataCompra": "2026-11-25",
                "itens": [
                    {
                        "produtoId": 0,
                        "quantidade": 0,
                        "custoUnitario": -0.01
                    }
                ]
            }
            """;

        mockMvc.perform(post("/entradas-estoque/lote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.length()").value(3))
                .andExpect(jsonPath("$.erros").value(hasItem(
                        "O ID do produto deve ser maior que zero."
                )))
                .andExpect(jsonPath("$.erros").value(hasItem(
                        "A quantidade deve ser maior que zero."
                )))
                .andExpect(jsonPath("$.erros").value(hasItem(
                        "O custo unitário não pode ser negativo."
                )));

        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveRetornar400AoRegistrarLoteComItemNulo() throws Exception {
        String json = """
            {
                "dataCompra": "2026-11-25",
                "itens": [null]
            }
            """;

        mockMvc.perform(post("/entradas-estoque/lote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.length()").value(1))
                .andExpect(jsonPath("$.erros").value(hasItem(
                        "O item da compra não pode ser nulo."
                )));

        verifyNoInteractions(entradaEstoqueService);
    }

    @Test
    void deveRegistrarLoteERetornar201() throws Exception {
        String json = """
        {
            "dataCompra": "2026-11-25",
            "itens": [
                {
                    "produtoId": 1,
                    "quantidade": 10,
                    "custoUnitario": 100.00
                },
                {
                    "produtoId": 2,
                    "quantidade": 5,
                    "custoUnitario": 80.00
                }
            ]
        }
        """;

        Categoria categoria = new Categoria(
                "Masculino",
                "Perfumes masculinos"
        );

        Produto produto1 = new Produto(
                "Malbec",
                new BigDecimal("100.00"),
                categoria
        );

        Produto produto2 = new Produto(
                "Egeo",
                new BigDecimal("80.00"),
                categoria
        );

        ReflectionTestUtils.setField(produto1, "id", 1L);
        ReflectionTestUtils.setField(produto2, "id", 2L);

        LocalDate dataCompra = LocalDate.of(2026, 11, 25);
        BigDecimal custoUnitario1 = new BigDecimal("100.00");
        BigDecimal custoUnitario2 = new BigDecimal("80.00");

        EntradaEstoque entrada1 = new EntradaEstoque(
                produto1,
                dataCompra,
                10,
                custoUnitario1
        );

        EntradaEstoque entrada2 = new EntradaEstoque(
                produto2,
                dataCompra,
                5,
                custoUnitario2
        );

        ReflectionTestUtils.setField(entrada1, "id", 10L);
        ReflectionTestUtils.setField(entrada2, "id", 11L);

        when(entradaEstoqueService.registrarLote(any(EntradaEstoqueLoteDTO.class)))
                .thenReturn(List.of(entrada1, entrada2));

        mockMvc.perform(post("/entradas-estoque/lote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].produtoId").value(1))
                .andExpect(jsonPath("$[0].dataCompra").value("2026-11-25"))
                .andExpect(jsonPath("$[0].quantidade").value(10))
                .andExpect(jsonPath("$[0].custoUnitario").value(100.00))
                .andExpect(jsonPath("$[1].id").value(11))
                .andExpect(jsonPath("$[1].produtoId").value(2))
                .andExpect(jsonPath("$[1].dataCompra").value("2026-11-25"))
                .andExpect(jsonPath("$[1].quantidade").value(5))
                .andExpect(jsonPath("$[1].custoUnitario").value(80.00));

        EntradaEstoqueLoteDTO dtoEsperado = new EntradaEstoqueLoteDTO(
                dataCompra,
                List.of(
                        new EntradaEstoqueItemDTO(1L, 10, custoUnitario1),
                        new EntradaEstoqueItemDTO(2L, 5, custoUnitario2)
                )
        );

        verify(entradaEstoqueService).registrarLote(dtoEsperado);
    }
}
