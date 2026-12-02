
package com.brassaria.internacional.Model;

import java.time.LocalDate;

/*No Java 21, podemos utilizar record para representar objetos que transportam informações.
Ele gera automaticamente um construtor, métodos de acesso e outros métodos úteis.
É especialmente interessante para enviar informações da nossa API ao frontend.*/
public record EventoExibicao(
    Integer id,
    String nome,
    String descricao,
    LocalDate dataInicio,
    LocalDate dataTermino,
    String situacao
) {
}
