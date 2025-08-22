package com.challenge.rental_cars_spring_api.core.queries.dtos;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import java.util.List;
import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
public class AluguelListagemResponse {

    private List<AluguelListagemDTO> alugueis;
    private BigDecimal valorTotalNaoPago;
}