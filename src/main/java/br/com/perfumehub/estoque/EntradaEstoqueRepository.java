package br.com.perfumehub.estoque;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface EntradaEstoqueRepository extends JpaRepository<EntradaEstoque, Long> {

    List<EntradaEstoque> findByProduto_Id(Long produtoId);

    /**
     * Histórico de compras do produto, da mais recente para a mais antiga.
     */
    List<EntradaEstoque> findByProduto_IdOrderByDataCompraDescIdDesc(Long produtoId);

    boolean existsByProduto_Id(Long produtoId);

    /**
     * Dentre os produtos informados, devolve os que possuem compras,
     * em uma única consulta.
     */
    @Query("""
            select distinct e.produto.id from EntradaEstoque e
            where e.produto.id in :produtoIds
            """)
    Set<Long> findProdutoIdsComEntradas(@Param("produtoIds") Collection<Long> produtoIds);
}
