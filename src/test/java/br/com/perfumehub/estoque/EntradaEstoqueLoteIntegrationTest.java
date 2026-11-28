package br.com.perfumehub.estoque;

import br.com.perfumehub.categoria.Categoria;
import br.com.perfumehub.categoria.CategoriaRepository;
import br.com.perfumehub.produto.Produto;
import br.com.perfumehub.produto.ProdutoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EntradaEstoqueLoteIntegrationTest {

    @Autowired
    private EntradaEstoqueService entradaEstoqueService;

    @Autowired
    private EntradaEstoqueRepository entradaEstoqueRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void deveRegistrarLoteEAtualizarEstoqueDosProdutos() {
        Categoria categoria = categoriaRepository.saveAndFlush(
                new Categoria(
                        "Categoria lote " + UUID.randomUUID(),
                        "Categoria para teste de compra em lote"
                )
        );

        Produto produto1 = produtoRepository.saveAndFlush(
                new Produto(
                        "Malbec",
                        new BigDecimal("150.00"),
                        0,
                        categoria
                )
        );

        Produto produto2 = produtoRepository.saveAndFlush(
                new Produto(
                        "Egeo",
                        new BigDecimal("120.00"),
                        0,
                        categoria
                )
        );

        Long produtoId1 = produto1.getId();
        Long produtoId2 = produto2.getId();
        LocalDate dataCompra = LocalDate.of(2026, 11, 25);

        EntradaEstoqueLoteDTO dto = new EntradaEstoqueLoteDTO(
                dataCompra,
                List.of(
                        new EntradaEstoqueItemDTO(
                                produtoId1,
                                10,
                                new BigDecimal("100.00")
                        ),
                        new EntradaEstoqueItemDTO(
                                produtoId2,
                                5,
                                new BigDecimal("80.00")
                        )
                )
        );

        List<EntradaEstoque> entradasSalvas =
                entradaEstoqueService.registrarLote(dto);

        assertEquals(2, entradasSalvas.size());
        assertNotNull(entradasSalvas.get(0).getId());
        assertNotNull(entradasSalvas.get(1).getId());

        entityManager.flush();
        entityManager.clear();

        Produto produtoAtualizado1 = produtoRepository
                .findById(produtoId1)
                .orElseThrow();

        Produto produtoAtualizado2 = produtoRepository
                .findById(produtoId2)
                .orElseThrow();

        assertEquals(10, produtoAtualizado1.getQuantidadeEstoque());
        assertEquals(
                new BigDecimal("100.000000"),
                produtoAtualizado1.getCustoMedio()
        );
        assertEquals(
                new BigDecimal("150.00"),
                produtoAtualizado1.getPreco()
        );

        assertEquals(5, produtoAtualizado2.getQuantidadeEstoque());
        assertEquals(
                new BigDecimal("80.000000"),
                produtoAtualizado2.getCustoMedio()
        );
        assertEquals(
                new BigDecimal("120.00"),
                produtoAtualizado2.getPreco()
        );

        List<EntradaEstoque> entradasProduto1 =
                entradaEstoqueRepository.findByProduto_Id(produtoId1);

        List<EntradaEstoque> entradasProduto2 =
                entradaEstoqueRepository.findByProduto_Id(produtoId2);

        assertEquals(1, entradasProduto1.size());
        assertEquals(1, entradasProduto2.size());

        EntradaEstoque entrada1 = entradasProduto1.get(0);
        EntradaEstoque entrada2 = entradasProduto2.get(0);

        assertEquals(dataCompra, entrada1.getDataCompra());
        assertEquals(10, entrada1.getQuantidade());
        assertEquals(
                new BigDecimal("100.00"),
                entrada1.getCustoUnitario()
        );

        assertEquals(dataCompra, entrada2.getDataCompra());
        assertEquals(5, entrada2.getQuantidade());
        assertEquals(
                new BigDecimal("80.00"),
                entrada2.getCustoUnitario()
        );
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void deveDesfazerLoteQuandoSegundoProdutoNaoExistir() {
        Categoria categoria = categoriaRepository.saveAndFlush(
            new Categoria(
                "Categoria rollback lote " + UUID.randomUUID(),
                "Categoria para teste de rollback"
            )
        );

        Produto produto = produtoRepository.saveAndFlush(
                new Produto(
                        "Malbec",
                        new BigDecimal("150.00"),
                        0,
                        categoria
                )
        );

        Long produtoId = produto.getId();

        try {
            assertFalse(produtoRepository.existsById(Long.MAX_VALUE));

            EntradaEstoqueLoteDTO dto = new EntradaEstoqueLoteDTO(
                    LocalDate.of(2026, 11, 25),
                    List.of(
                            new EntradaEstoqueItemDTO(
                                    produtoId,
                                    10,
                                    new BigDecimal("100.00")
                            ),
                            new EntradaEstoqueItemDTO(
                                    Long.MAX_VALUE,
                                    5,
                                    new BigDecimal("80.00")
                            )
                    )
            );

            NoSuchElementException exception = assertThrows(
                    NoSuchElementException.class,
                    () -> entradaEstoqueService.registrarLote(dto)
            );

            assertEquals(
                    "Produto não encontrado.",
                    exception.getMessage()
            );

            Produto produtoEncontrado = produtoRepository
                    .findById(produtoId)
                    .orElseThrow();

            assertEquals(0, produtoEncontrado.getQuantidadeEstoque());
            assertNull(produtoEncontrado.getCustoMedio());
            assertEquals(
                    new BigDecimal("150.00"),
                    produtoEncontrado.getPreco()
            );

            assertTrue(
                    entradaEstoqueRepository
                            .findByProduto_Id(produtoId)
                            .isEmpty()
            );
        } finally {
            entradaEstoqueRepository.deleteAll(
                    entradaEstoqueRepository.findByProduto_Id(produtoId)
            );

            produtoRepository.deleteById(produtoId);
            categoriaRepository.deleteById(categoria.getId());

        }
    }
}
