package br.com.perfumehub.categoria;

import br.com.perfumehub.exception.ConflitoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unicidade do nome de categoria sem diferenciar maiúsculas/minúsculas,
 * tanto na regra do serviço quanto no índice do banco.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CategoriaNomeUnicoIntegrationTest {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Test
    void deveRecusarNomeQueDifereApenasEmMaiusculasEEspacos() {
        String nome = "Amadeirado " + UUID.randomUUID();
        categoriaService.cadastrar(new CategoriaCadastroDTO(nome, null));

        ConflitoException exception = assertThrows(
                ConflitoException.class,
                () -> categoriaService.cadastrar(new CategoriaCadastroDTO("  " + nome.toUpperCase() + " ", null))
        );

        assertEquals("Já existe uma categoria com esse nome.", exception.getMessage());
    }

    @Test
    void deveRecusarRenomearParaNomeDeOutraCategoriaComOutraCaixa() {
        String nome = "Cítrico " + UUID.randomUUID();
        categoriaService.cadastrar(new CategoriaCadastroDTO(nome, null));
        Categoria outra = categoriaService.cadastrar(new CategoriaCadastroDTO("Outra " + UUID.randomUUID(), null));

        assertThrows(
                ConflitoException.class,
                () -> categoriaService.atualizar(outra.getId(), new CategoriaCadastroDTO(nome.toLowerCase(), null))
        );
    }

    @Test
    void devePermitirAlterarCaixaDoProprioNome() {
        String nome = "floral " + UUID.randomUUID();
        Categoria categoria = categoriaService.cadastrar(new CategoriaCadastroDTO(nome, null));

        Categoria atualizada = categoriaService.atualizar(
                categoria.getId(),
                new CategoriaCadastroDTO(nome.toUpperCase(), "  ")
        );

        assertEquals(nome.toUpperCase(), atualizada.getNome());
        assertNull(atualizada.getDescricao());
    }

    @Test
    void indiceDoBancoDeveBarrarDuplicidadeSemDiferenciarCaixa() {
        String nome = "Oriental " + UUID.randomUUID();
        categoriaRepository.saveAndFlush(new Categoria(nome, null));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> categoriaRepository.saveAndFlush(new Categoria(nome.toUpperCase(), null))
        );
    }

    @Test
    void deveListarCategoriasOrdenadasPorNome() {
        String sufixo = UUID.randomUUID().toString();
        categoriaService.cadastrar(new CategoriaCadastroDTO("ZZZ " + sufixo, null));
        categoriaService.cadastrar(new CategoriaCadastroDTO("AAA " + sufixo, null));

        List<String> nomes = categoriaService.listarTodas()
                .stream()
                .map(Categoria::getNome)
                .filter(nome -> nome.endsWith(sufixo))
                .toList();

        assertEquals(List.of("AAA " + sufixo, "ZZZ " + sufixo), nomes);
    }
}
