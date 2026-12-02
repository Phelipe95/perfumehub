package br.com.perfumehub.produto;

import br.com.perfumehub.categoria.Categoria;
import br.com.perfumehub.categoria.CategoriaRepository;
import br.com.perfumehub.estoque.CompraInicialDTO;
import br.com.perfumehub.estoque.EntradaEstoqueRepository;
import br.com.perfumehub.estoque.EntradaEstoqueService;
import br.com.perfumehub.exception.ConflitoException;
import br.com.perfumehub.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaRepository categoriaRepository;
    private final EntradaEstoqueService entradaEstoqueService;
    private final EntradaEstoqueRepository entradaEstoqueRepository;

    public ProdutoService(
            ProdutoRepository produtoRepository,
            CategoriaRepository categoriaRepository,
            EntradaEstoqueService entradaEstoqueService,
            EntradaEstoqueRepository entradaEstoqueRepository
    ) {
        this.produtoRepository = produtoRepository;
        this.categoriaRepository = categoriaRepository;
        this.entradaEstoqueService = entradaEstoqueService;
        this.entradaEstoqueRepository = entradaEstoqueRepository;
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id).orElseThrow(
                () -> new RecursoNaoEncontradoException("Produto não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return listar(null, null, null);
    }

    /**
     * Lista produtos ordenados por nome. Filtros nulos ou em branco são ignorados.
     */
    @Transactional(readOnly = true)
    public List<Produto> listar(String nome, Long categoriaId, Boolean ativo) {
        String padraoNome = nome == null || nome.isBlank()
                ? null
                : "%" + nome.strip().toLowerCase(Locale.ROOT) + "%";

        return produtoRepository.buscar(padraoNome, categoriaId, ativo);
    }

    @Transactional(readOnly = true)
    public boolean possuiCompras(Long produtoId) {
        return entradaEstoqueRepository.existsByProduto_Id(produtoId);
    }

    /**
     * IDs, dentre os produtos informados, que possuem compras registradas
     * (uma única consulta para a lista inteira).
     */
    @Transactional(readOnly = true)
    public Set<Long> idsComCompras(List<Produto> produtos) {
        if (produtos.isEmpty()) {
            return Set.of();
        }

        List<Long> ids = produtos.stream().map(Produto::getId).toList();

        return entradaEstoqueRepository.findProdutoIdsComEntradas(ids);
    }

    @Transactional
    public void excluirPorId(Long id) {
        Produto produto = buscarPorId(id);

        if (entradaEstoqueRepository.existsByProduto_Id(id)) {
            throw new ConflitoException(
                    "Não é possível excluir um produto com compras registradas. Inative-o."
            );
        }

        produtoRepository.delete(produto);
    }

    @Transactional
    public Produto cadastrar(ProdutoCadastroDTO dto) {
        Categoria categoria = buscarCategoria(dto.categoriaId());

        Produto produto = produtoRepository.save(new Produto(
                dto.nome(),
                dto.preco(),
                categoria
        ));

        CompraInicialDTO compraInicial = dto.compraInicial();

        if (compraInicial != null) {
            entradaEstoqueService.registrar(
                    produto,
                    compraInicial.dataCompra(),
                    compraInicial.quantidade(),
                    compraInicial.custoUnitario()
            );
        }

        return produto;
    }

    @Transactional
    public Produto atualizar(Long id, ProdutoAtualizacaoDTO dto) {
        Produto produto = buscarPorId(id);

        produto.verificarVersao(dto.versao());

        Categoria categoria = buscarCategoria(dto.categoriaId());

        produto.atualizar(
                dto.nome(),
                dto.preco(),
                categoria
        );

        return produtoRepository.saveAndFlush(produto);
    }

    @Transactional
    public Produto inativar(Long id) {
        Produto produto = buscarPorId(id);

        produto.inativar();

        return produtoRepository.saveAndFlush(produto);
    }

    @Transactional
    public Produto reativar(Long id) {
        Produto produto = buscarPorId(id);

        produto.reativar();

        return produtoRepository.saveAndFlush(produto);
    }

    private Categoria buscarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
    }
}
