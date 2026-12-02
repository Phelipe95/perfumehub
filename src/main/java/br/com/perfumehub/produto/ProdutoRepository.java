package br.com.perfumehub.produto;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    boolean existsByCategoria_Id(Long categoriaId);

    /**
     * Carrega a categoria junto: as respostas da API usam o nome dela e o
     * mapeamento acontece fora da transação ({@code open-in-view=false}).
     */
    @Override
    @EntityGraph(attributePaths = "categoria")
    Optional<Produto> findById(Long id);

    /**
     * Lista produtos com filtros opcionais (parâmetros nulos são ignorados),
     * ordenados por nome.
     *
     * @param padraoNome trecho do nome já em minúsculas e entre {@code %}.
     */
    @Query("""
            select p from Produto p
            join fetch p.categoria c
            where (:padraoNome is null or lower(p.nome) like :padraoNome)
              and (:categoriaId is null or c.id = :categoriaId)
              and (:ativo is null or p.ativo = :ativo)
            order by lower(p.nome), p.id
            """)
    List<Produto> buscar(
            @Param("padraoNome") String padraoNome,
            @Param("categoriaId") Long categoriaId,
            @Param("ativo") Boolean ativo
    );
}
