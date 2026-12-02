package br.com.perfumehub.categoria;

import br.com.perfumehub.exception.ConflitoException;
import br.com.perfumehub.exception.RecursoNaoEncontradoException;
import br.com.perfumehub.produto.ProdutoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private static final String MENSAGEM_NOME_DUPLICADO =
            "Já existe uma categoria com esse nome.";

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            ProdutoRepository produtoRepository
    ) {
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public Categoria cadastrar(CategoriaCadastroDTO dto) {
        if (categoriaRepository.existsByNomeIgnoreCase(Categoria.normalizarNome(dto.nome()))) {
            throw new ConflitoException(MENSAGEM_NOME_DUPLICADO);
        }

        Categoria categoria = new Categoria(
                dto.nome(),
                dto.descricao()
        );

        return categoriaRepository.save(categoria);
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll(Sort.by("nome").ascending());
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
    }

    @Transactional
    public Categoria atualizar(Long id, CategoriaCadastroDTO dto) {
        Categoria categoria = buscarPorId(id);

        if (categoriaRepository.existsByNomeIgnoreCaseAndIdNot(
                Categoria.normalizarNome(dto.nome()),
                id
        )) {
            throw new ConflitoException(MENSAGEM_NOME_DUPLICADO);
        }

        categoria.atualizar(
                dto.nome(),
                dto.descricao()
        );

        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void excluirPorId(Long id) {
        Categoria categoria = buscarPorId(id);

        if (produtoRepository.existsByCategoria_Id(id)) {
            throw new ConflitoException("Não é possível excluir uma categoria com produtos vinculados.");
        }

        categoriaRepository.delete(categoria);
    }
}
