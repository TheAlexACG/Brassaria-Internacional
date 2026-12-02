
package com.brassaria.internacional.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brassaria.internacional.Model.Evento;
import com.brassaria.internacional.Model.EventoExibicao;
import com.brassaria.internacional.Model.Produto;
import com.brassaria.internacional.Model.ProdutoExibicao;
import com.brassaria.internacional.Repositorio.EventoRepositorio;
import com.brassaria.internacional.Repositorio.ProdutoRepositorio;

@Service
public class ProdutoService {

    private final ProdutoRepositorio repositorio;
    private final EventoRepositorio eventoRepositorio;
    private final EventoService eventoService;

    public ProdutoService(
            ProdutoRepositorio repositorio,
            EventoRepositorio eventoRepositorio,
            EventoService eventoService) {

        this.repositorio = repositorio;
        this.eventoRepositorio = eventoRepositorio;
        this.eventoService = eventoService;
    }

    @Transactional(readOnly = true)
    public List<ProdutoExibicao> listarProdutos() {

        // Identifica quais eventos estão ativos
        Set<Integer> idsAtivos =
            eventoService.listarEventos()
                .stream()
                .filter(e -> "ATIVO".equals(e.situacao()))
                .map(EventoExibicao::id)
                .collect(Collectors.toSet());

        // Recupera as regras das promoções ativas
        List<Evento> eventosAtivos =
            eventoRepositorio.findAll()
                .stream()
                .filter(e -> idsAtivos.contains(e.getId()))
                .toList();

        // Calcula os preços para cada produto
        return repositorio.findAll()
            .stream()
            .map(produto ->
                prepararProduto(produto, eventosAtivos))
            .toList();
    }

    private ProdutoExibicao prepararProduto(
            Produto produto,
            List<Evento> eventosAtivos) {

        BigDecimal maiorDesconto = BigDecimal.ZERO;
        String nomePromocao = null;

        Integer idEventoProduto =
            produto.getEvento() == null
                ? null
                : produto.getEvento().getId();

        for (Evento evento : eventosAtivos) {

            boolean promocaoGeral =
                Boolean.TRUE.equals(
                    evento.getPromocaoGeral()
                );

            boolean produtoParticipa =
                idEventoProduto != null
                && idEventoProduto.equals(evento.getId());

            if (!promocaoGeral && !produtoParticipa) {
                continue;
            }

            BigDecimal desconto =
                evento.getDescontoPercentual();

            if (desconto != null &&
                desconto.compareTo(maiorDesconto) > 0) {

                maiorDesconto = desconto;
                nomePromocao = evento.getNome();
            }
        }

        // Exemplo: 20% transforma o fator em 0.80
        BigDecimal fator =
            BigDecimal.ONE.subtract(
                maiorDesconto.movePointLeft(2)
            );

        BigDecimal precoFinal =
            produto.getPreco()
                .multiply(fator)
                .setScale(2, RoundingMode.HALF_UP);

        return new ProdutoExibicao(
            produto.getId(),
            produto.getNome(),
            produto.getCategoria(),
            produto.getPreco(),
            precoFinal,
            maiorDesconto,
            nomePromocao,
            produto.getEstoque()
        );
    }
}
