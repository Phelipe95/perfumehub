package br.com.perfumehub.venda;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record VendaItemCadastroDTO(

        @NotNull(message = "O ID do produto é obrigatório.")
        @Positive(message = "O ID do produto deve ser maior que zero.")
        Long produtoId,

        @NotNull(message = "A quantidade é obrigatória.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        Integer quantidade,

        @NotNull(message = "O preço unitário é obrigatório.")
        @PositiveOrZero(message = "O preço unitário não pode ser negativo.")
        @Digits(
                integer = 8,
                fraction = 2,
                message = "O preço unitário deve ter até 8 dígitos inteiros e 2 casas decimais."
        )
        BigDecimal precoUnitario
) {
}
