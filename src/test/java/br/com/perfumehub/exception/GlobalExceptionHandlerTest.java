package br.com.perfumehub.exception;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void deveRetornar500PadronizadoParaRestricaoDesconhecida() {
        ResponseEntity<ErroRespostaDTO> resposta = handler.tratarIntegridade(
                violacao("restricao_desconhecida", "23514")
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resposta.getStatusCode());
        assertEquals(
                List.of(GlobalExceptionHandler.MENSAGEM_ERRO_INTERNO),
                resposta.getBody().erros()
        );
    }

    @Test
    void deveRetornar500PadronizadoSemRestricaoIdentificavel() {
        ResponseEntity<ErroRespostaDTO> resposta = handler.tratarIntegridade(
                new DataIntegrityViolationException("Falha sem restrição.")
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resposta.getStatusCode());
        assertEquals(
                List.of(GlobalExceptionHandler.MENSAGEM_ERRO_INTERNO),
                resposta.getBody().erros()
        );
    }

    @Test
    void deveRetornar409ParaNomeDeCategoriaDuplicado() {
        ResponseEntity<ErroRespostaDTO> resposta = handler.tratarIntegridade(
                violacao("uk_categoria_nome", "23505")
        );

        assertEquals(HttpStatus.CONFLICT, resposta.getStatusCode());
        assertEquals(
                List.of("Já existe uma categoria com esse nome."),
                resposta.getBody().erros()
        );
    }

    @Test
    void deveRetornar409ParaConflitoEntreProdutoECategoria() {
        ResponseEntity<ErroRespostaDTO> resposta = handler.tratarIntegridade(
                violacao("fk_produto_categoria", "23503")
        );

        assertEquals(HttpStatus.CONFLICT, resposta.getStatusCode());
        assertEquals(
                List.of(
                        "A categoria não está disponível ou possui produtos vinculados. Atualize os dados e tente novamente."
                ),
                resposta.getBody().erros()
        );
    }

    @Test
    void deveRetornar409ParaConflitoEntreEntradaEProduto() {
        ResponseEntity<ErroRespostaDTO> resposta = handler.tratarIntegridade(
                violacao("fk_entrada_estoque_produto", "23503")
        );

        assertEquals(HttpStatus.CONFLICT, resposta.getStatusCode());
        assertEquals(
                List.of(
                        "O produto não está disponível ou possui compras registradas. Atualize os dados e tente novamente."
                ),
                resposta.getBody().erros()
        );
    }

    @Test
    void deveRetornar400ParaRegraDeDominioViolada() {
        ResponseEntity<ErroRespostaDTO> resposta = handler.tratarRegraDeDominio(
                new IllegalArgumentException("Preço inválido.")
        );

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals(List.of("Preço inválido."), resposta.getBody().erros());
    }

    private static DataIntegrityViolationException violacao(String restricao, String sqlState) {
        ConstraintViolationException causa = new ConstraintViolationException(
                "Violação simulada.",
                new SQLException("Falha simulada.", sqlState),
                restricao
        );

        return new DataIntegrityViolationException("Falha na operação.", causa);
    }
}
