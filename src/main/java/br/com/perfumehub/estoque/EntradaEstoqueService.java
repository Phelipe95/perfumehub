package br.com.perfumehub.estoque;

import br.com.perfumehub.exception.RecursoNaoEncontradoException;
import br.com.perfumehub.produto.Produto;
import br.com.perfumehub.produto.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EntradaEstoqueService {

    private final ProdutoRepository produtoRepository;
    private final EntradaEstoqueRepository entradaEstoqueRepository;

    public EntradaEstoqueService(
            ProdutoRepository produtoRepository,
            EntradaEstoqueRepository entradaEstoqueRepository
    ) {
        this.produtoRepository = produtoRepository;
        this.entradaEstoqueRepository = entradaEstoqueRepository;
    }

    @Transactional
    public EntradaEstoque registrar(
            Long produtoId,
            LocalDate dataCompra,
            int quantidade,
            BigDecimal custoUnitario
    ) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado."));

        return registrar(produto, dataCompra, quantidade, custoUnitario);
    }

    /**
     * Registra a entrada para um produto já carregado na transação atual.
     */
    @Transactional
    public EntradaEstoque registrar(
            Produto produto,
            LocalDate dataCompra,
            int quantidade,
            BigDecimal custoUnitario
    ) {
        EntradaEstoque entrada = new EntradaEstoque(
                produto,
                dataCompra,
                quantidade,
                custoUnitario
        );

        produto.registrarEntrada(quantidade, custoUnitario);

        return entradaEstoqueRepository.save(entrada);
    }

    /**
     * Registra todos os itens de uma compra em uma única transação: se um
     * item falhar, nenhum é gravado. Os produtos são carregados de uma vez.
     */
    @Transactional
    public List<EntradaEstoque> registrarLote(EntradaEstoqueLoteDTO dto) {
        Set<Long> produtoIds = dto.itens().stream()
                .map(EntradaEstoqueItemDTO::produtoId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Map<Long, Produto> produtos = produtoRepository.findAllById(produtoIds)
                .stream()
                .collect(Collectors.toMap(Produto::getId, Function.identity()));

        List<Long> ausentes = produtoIds.stream()
                .filter(id -> !produtos.containsKey(id))
                .toList();

        if (!ausentes.isEmpty()) {
            throw new RecursoNaoEncontradoException(
                    ausentes.size() == 1
                            ? "Produto não encontrado: " + ausentes.getFirst() + "."
                            : "Produtos não encontrados: " + juntar(ausentes) + "."
            );
        }

        List<EntradaEstoque> entradas = new ArrayList<>();

        for (EntradaEstoqueItemDTO item : dto.itens()) {
            entradas.add(registrar(
                    produtos.get(item.produtoId()),
                    dto.dataCompra(),
                    item.quantidade(),
                    item.custoUnitario()
            ));
        }

        return entradas;
    }

    @Transactional(readOnly = true)
    public List<EntradaEstoque> listarPorProduto(Long produtoId) {
        if (!produtoRepository.existsById(produtoId)) {
            throw new RecursoNaoEncontradoException("Produto não encontrado.");
        }

        return entradaEstoqueRepository.findByProduto_IdOrderByDataCompraDescIdDesc(produtoId);
    }

    private static String juntar(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(", "));
    }
}
