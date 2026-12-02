package com.brassaria.internacional.Service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.brassaria.internacional.Model.AdminDTO;
import com.brassaria.internacional.Model.Evento;
import com.brassaria.internacional.Model.Produto;
import com.brassaria.internacional.Repositorio.EventoRepositorio;
import com.brassaria.internacional.Repositorio.ProdutoRepositorio;

@Service
public class AdminService {

    private final ProdutoRepositorio produtos;
    private final EventoRepositorio eventos;

    public AdminService(ProdutoRepositorio produtos, EventoRepositorio eventos) {
        this.produtos = produtos;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<AdminDTO.ProdutoSaida> listarProdutos() {
        return produtos.findAll().stream().map(this::paraProdutoSaida).toList();
    }

    @Transactional(readOnly = true)
    public List<AdminDTO.EventoSaida> listarEventos() {
        return eventos.findAll().stream().map(this::paraEventoSaida).toList();
    }

    @Transactional
    public AdminDTO.ProdutoSaida criarProduto(AdminDTO.ProdutoEntrada entrada) {
        Produto produto = new Produto();
        preencherProduto(produto, entrada);
        return paraProdutoSaida(produtos.save(produto));
    }

    @Transactional
    public AdminDTO.ProdutoSaida atualizarProduto(Long id, AdminDTO.ProdutoEntrada entrada) {
        Produto produto = produtos.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado")
        );
        preencherProduto(produto, entrada);
        return paraProdutoSaida(produtos.save(produto));
    }

    @Transactional
    public void excluirProduto(Long id) {
        if (!produtos.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
        }
        produtos.deleteById(id);
    }

    @Transactional
    public AdminDTO.EventoSaida criarEvento(AdminDTO.EventoEntrada entrada) {
        Evento evento = new Evento();
        preencherEvento(evento, entrada);
        return paraEventoSaida(eventos.save(evento));
    }

    @Transactional
    public AdminDTO.EventoSaida atualizarEvento(Integer id, AdminDTO.EventoEntrada entrada) {
        Evento evento = eventos.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado")
        );
        preencherEvento(evento, entrada);
        return paraEventoSaida(eventos.save(evento));
    }

    @Transactional
    public void excluirEvento(Integer id) {
        Evento evento = eventos.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado")
        );

        // Protege a integridade referencial: o evento pode estar ligado a bebidas.
        boolean associado = produtos.findAll().stream()
            .anyMatch(p -> p.getEvento() != null && id.equals(p.getEvento().getId()));
        if (associado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Este evento está associado a bebidas. Desvincule-as antes de excluir.");
        }
        eventos.delete(evento);
    }

    private void preencherProduto(Produto produto, AdminDTO.ProdutoEntrada e) {
        produto.setNome(textoObrigatorio(e.nome(), "Nome", 100));
        produto.setCategoria(textoObrigatorio(e.categoria(), "Categoria", 100));
        if (e.preco() == null || e.preco().compareTo(BigDecimal.ZERO) <= 0) {
            throw erro("O preço precisa ser maior que zero.");
        }
        if (e.estoque() == null || e.estoque() < 0) {
            throw erro("O estoque não pode ser negativo.");
        }
        produto.setPreco(e.preco());
        produto.setEstoque(e.estoque());
        produto.setEvento(e.eventoId() == null ? null : eventos.findById(e.eventoId())
            .orElseThrow(() -> erro("Evento associado não existe.")));
    }

    private void preencherEvento(Evento evento, AdminDTO.EventoEntrada e) {
        evento.setNome(textoObrigatorio(e.nome(), "Nome", 100));
        evento.setDescricao(textoObrigatorio(e.descricao(), "Descrição", 10000));

        if (e.dataInicio() == null || e.dataTermino() == null ||
            e.dataTermino().isBefore(e.dataInicio())) {
            throw erro("Informe datas válidas, com término igual ou posterior ao início.");
        }
        BigDecimal desconto = e.descontoPercentual();
        if (desconto == null || desconto.compareTo(BigDecimal.ZERO) < 0 ||
            desconto.compareTo(new BigDecimal("100")) > 0) {
            throw erro("O desconto deve estar entre 0 e 100%.");
        }

        evento.setDataInicio(e.dataInicio());
        evento.setDataTermino(e.dataTermino());
        evento.setRecorrenciaAnual(Boolean.TRUE.equals(e.recorrenciaAnual()));
        evento.setDescontoPercentual(desconto);
        evento.setPromocaoGeral(Boolean.TRUE.equals(e.promocaoGeral()));
    }

    private String textoObrigatorio(String valor, String campo, int limite) {
        if (valor == null || valor.isBlank() || valor.trim().length() > limite) {
            throw erro(campo + " é obrigatório e deve ter no máximo " + limite + " caracteres.");
        }
        return valor.trim();
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    private AdminDTO.ProdutoSaida paraProdutoSaida(Produto p) {
        Integer eventoId = p.getEvento() == null ? null : p.getEvento().getId();
        return new AdminDTO.ProdutoSaida(p.getId(), p.getNome(), p.getCategoria(),
            p.getPreco(), p.getEstoque(), eventoId);
    }

    private AdminDTO.EventoSaida paraEventoSaida(Evento e) {
        return new AdminDTO.EventoSaida(e.getId(), e.getNome(), e.getDescricao(),
            e.getDataInicio(), e.getDataTermino(), e.getRecorrenciaAnual(),
            e.getDescontoPercentual(), e.getPromocaoGeral());
    }
}
