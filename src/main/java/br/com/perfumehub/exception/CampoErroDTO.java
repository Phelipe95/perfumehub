package br.com.perfumehub.exception;

public record CampoErroDTO(
        String campo,
        String mensagem
) {
}
