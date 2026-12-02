package br.com.perfumehub.estoque;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.util.List;

public record EntradaEstoqueLoteDTO(

        @NotNull(message = "A data da compra é obrigatória.")
        @PastOrPresent(message = "A data da compra não pode estar no futuro.")
        LocalDate dataCompra,

        @NotEmpty(message = "A compra deve conter pelo menos um item.")
        List<
                @NotNull(message = "O item da compra não pode ser nulo.")
                @Valid EntradaEstoqueItemDTO
        > itens
) {
}
