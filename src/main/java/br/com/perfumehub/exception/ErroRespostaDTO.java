package br.com.perfumehub.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Corpo padrão de erro da API.
 *
 * @param erros  mensagens prontas para exibição.
 * @param campos erros de validação associados ao campo de origem
 *               (omitido quando não se aplica).
 */
public record ErroRespostaDTO(
        List<String> erros,

        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        List<CampoErroDTO> campos
) {

    public ErroRespostaDTO(List<String> erros) {
        this(erros, List.of());
    }

    public static ErroRespostaDTO de(String mensagem) {
        return new ErroRespostaDTO(List.of(mensagem));
    }
}
