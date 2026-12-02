package br.com.perfumehub.exception;

import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    static final String MENSAGEM_ERRO_INTERNO =
            "Ocorreu um erro inesperado. Tente novamente mais tarde.";

    static final String MENSAGEM_CONCORRENCIA =
            "O produto foi alterado por outra operação. Atualize os dados e tente novamente.";

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroRespostaDTO> tratarNaoEncontrado(
            RecursoNaoEncontradoException exception
    ) {
        return responder(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroRespostaDTO> tratarValidacao(
            MethodArgumentNotValidException exception
    ) {
        List<CampoErroDTO> campos = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> new CampoErroDTO(erro.getField(), erro.getDefaultMessage()))
                .toList();

        List<String> mensagens = campos.stream()
                .map(CampoErroDTO::mensagem)
                .toList();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErroRespostaDTO(mensagens, campos));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroRespostaDTO> tratarJsonInvalido(
            HttpMessageNotReadableException exception
    ) {
        return responder(
                HttpStatus.BAD_REQUEST,
                "JSON inválido ou dados incompatíveis com o formato esperado."
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroRespostaDTO> tratarParametroInvalido(
            MethodArgumentTypeMismatchException exception
    ) {
        return responder(
                HttpStatus.BAD_REQUEST,
                "O parâmetro '" + exception.getName() + "' possui um valor inválido."
        );
    }

    /**
     * Regras de domínio violadas nas entidades (última linha de defesa
     * depois do Bean Validation dos DTOs).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroRespostaDTO> tratarRegraDeDominio(
            IllegalArgumentException exception
    ) {
        return responder(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroRespostaDTO> tratarConflito(
            ConflitoException exception
    ) {
        return responder(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErroRespostaDTO> tratarConcorrencia(
            OptimisticLockingFailureException exception
    ) {
        return responder(HttpStatus.CONFLICT, MENSAGEM_CONCORRENCIA);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroRespostaDTO> tratarIntegridade(
            DataIntegrityViolationException exception
    ) {
        String restricao = obterNomeRestricao(exception);

        String mensagem = restricao == null ? null : switch (restricao) {
            case "uk_categoria_nome" ->
                    "Já existe uma categoria com esse nome.";

            case "fk_produto_categoria" ->
                    "A categoria não está disponível ou possui produtos vinculados. Atualize os dados e tente novamente.";

            case "fk_entrada_estoque_produto" ->
                    "O produto não está disponível ou possui compras registradas. Atualize os dados e tente novamente.";

            default -> null;
        };

        if (mensagem == null) {
            return tratarErroInesperado(exception);
        }

        return responder(HttpStatus.CONFLICT, mensagem);
    }

    /**
     * Última barreira: exceções do próprio Spring MVC (rota inexistente,
     * método não suportado etc.) mantêm o status original; o restante é
     * registrado no log e devolvido como 500, sem expor detalhes internos.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroRespostaDTO> tratarErroInesperado(Exception exception) {
        if (exception instanceof ErrorResponse errorResponse) {
            HttpStatusCode status = errorResponse.getStatusCode();

            return ResponseEntity
                    .status(status)
                    .body(ErroRespostaDTO.de(mensagemPorStatus(status)));
        }

        log.error("Erro inesperado ao processar a requisição.", exception);

        return responder(HttpStatus.INTERNAL_SERVER_ERROR, MENSAGEM_ERRO_INTERNO);
    }

    private static String mensagemPorStatus(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> "Recurso não encontrado.";
            case 405 -> "Método HTTP não suportado para este recurso.";
            case 415 -> "Tipo de conteúdo não suportado. Envie JSON.";
            default -> status.is4xxClientError()
                    ? "Requisição inválida."
                    : MENSAGEM_ERRO_INTERNO;
        };
    }

    private static ResponseEntity<ErroRespostaDTO> responder(
            HttpStatus status,
            String mensagem
    ) {
        return ResponseEntity.status(status).body(ErroRespostaDTO.de(mensagem));
    }

    private static String obterNomeRestricao(Throwable exception) {
        Throwable causa = exception;

        while (causa != null) {
            if (causa instanceof ConstraintViolationException violacao) {
                return violacao.getConstraintName();
            }

            causa = causa.getCause();
        }

        return null;
    }
}
