package br.com.perfumehub.produto;

import br.com.perfumehub.estoque.EntradaEstoqueRespostaDTO;
import br.com.perfumehub.estoque.EntradaEstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;
    private final EntradaEstoqueService entradaEstoqueService;

    public ProdutoController(
            ProdutoService produtoService,
            EntradaEstoqueService entradaEstoqueService
    ) {
        this.produtoService = produtoService;
        this.entradaEstoqueService = entradaEstoqueService;
    }

    /**
     * Lista produtos ordenados por nome, com filtros opcionais.
     */
    @GetMapping
    public List<ProdutoRespostaDTO> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Boolean ativo
    ) {
        List<Produto> produtos = produtoService.listar(nome, categoriaId, ativo);
        Set<Long> idsComCompras = produtoService.idsComCompras(produtos);

        return produtos.stream()
                .map(produto -> ProdutoRespostaDTO.fromEntity(
                        produto,
                        idsComCompras.contains(produto.getId())
                ))
                .toList();
    }

    @GetMapping("/{id}")
    public ProdutoRespostaDTO buscarPorId(@PathVariable Long id) {
        return responder(produtoService.buscarPorId(id));
    }

    @GetMapping("/{id}/entradas")
    public List<EntradaEstoqueRespostaDTO> listarEntradas(@PathVariable Long id) {
        return entradaEstoqueService.listarPorProduto(id)
                .stream()
                .map(EntradaEstoqueRespostaDTO::fromEntity)
                .toList();
    }

    @PostMapping
    public ResponseEntity<ProdutoRespostaDTO> cadastrar(@Valid @RequestBody ProdutoCadastroDTO dto) {
        Produto produtoSalvo = produtoService.cadastrar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responder(produtoSalvo));
    }

    @PutMapping("/{id}")
    public ProdutoRespostaDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProdutoAtualizacaoDTO dto
    ) {
        return responder(produtoService.atualizar(id, dto));
    }

    @PatchMapping("/{id}/inativar")
    public ProdutoRespostaDTO inativar(@PathVariable Long id) {
        return responder(produtoService.inativar(id));
    }

    @PatchMapping("/{id}/reativar")
    public ProdutoRespostaDTO reativar(@PathVariable Long id) {
        return responder(produtoService.reativar(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        produtoService.excluirPorId(id);

        return ResponseEntity.noContent().build();
    }

    private ProdutoRespostaDTO responder(Produto produto) {
        return ProdutoRespostaDTO.fromEntity(
                produto,
                produtoService.possuiCompras(produto.getId())
        );
    }
}
