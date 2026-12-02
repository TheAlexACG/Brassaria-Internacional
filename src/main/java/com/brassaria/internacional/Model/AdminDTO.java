package com.brassaria.internacional.Model;

import java.math.BigDecimal;
import java.time.LocalDate;

// DTOs: a página administrativa recebe somente os dados necessários.
public final class AdminDTO {
    private AdminDTO() { }

    public record ProdutoEntrada(
        String nome,
        String categoria,
        BigDecimal preco,
        Integer estoque,
        Integer eventoId
    ) { }

    public record ProdutoSaida(
        Long id,
        String nome,
        String categoria,
        BigDecimal preco,
        Integer estoque,
        Integer eventoId
    ) { }

    public record EventoEntrada(
        String nome,
        String descricao,
        LocalDate dataInicio,
        LocalDate dataTermino,
        Boolean recorrenciaAnual,
        BigDecimal descontoPercentual,
        Boolean promocaoGeral
    ) { }

    public record EventoSaida(
        Integer id,
        String nome,
        String descricao,
        LocalDate dataInicio,
        LocalDate dataTermino,
        Boolean recorrenciaAnual,
        BigDecimal descontoPercentual,
        Boolean promocaoGeral
    ) { }
}
