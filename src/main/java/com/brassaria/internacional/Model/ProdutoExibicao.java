
package com.brassaria.internacional.Model;

import java.math.BigDecimal;

public record ProdutoExibicao(
    Long id,
    String nome,
    String categoria,
    BigDecimal preco,
    BigDecimal precoFinal,
    BigDecimal descontoPercentual,
    String promocao,
    Integer estoque
) {
}
