package com.challenge.rental_cars_spring_api.core.queries.dtos; // <<< Pacote corrigido

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AluguelListagemDTO {

    private LocalDate dataAluguel;
    private String modeloCarro;
    private Integer kmCarro;
    private String nomeCliente;
    private String telefoneCliente;
    private LocalDate dataDevolucao;
    private BigDecimal valor;
    private String pago;
}