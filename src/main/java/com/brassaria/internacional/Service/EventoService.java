
package com.brassaria.internacional.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.brassaria.internacional.Model.Evento;
import com.brassaria.internacional.Model.EventoExibicao;
import com.brassaria.internacional.Repositorio.EventoRepositorio;

@Service
public class EventoService {

    private final EventoRepositorio repositorio;

    public EventoService(EventoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    // Consulta e organiza os eventos
    public List<EventoExibicao> listarEventos() {

        LocalDate hoje = LocalDate.now(
            ZoneId.of("America/Sao_Paulo")
        );

        /*Aqui estamos utilizando a Stream API do Java.
		Ela permite processar uma coleção de objetos de maneira organizada.
		findAll() consulta os eventos no banco. stream() inicia o processamento da lista. 
		map() transforma cada Evento em EventoExibicao. sorted() organiza os resultados e toList() devolve a lista final.*/
        return repositorio.findAll()
            .stream()
            .map(evento -> prepararEvento(evento, hoje))
            .sorted(
                Comparator.comparingInt(
                    (EventoExibicao e) ->
                        prioridade(e.situacao())
                ).thenComparing(
                    EventoExibicao::dataInicio
                )
            )
            .toList();
    }

    // Calcula as datas e a situação do evento
    private EventoExibicao prepararEvento(
            Evento evento, LocalDate hoje) {

        LocalDate inicio = evento.getDataInicio();
        LocalDate termino = evento.getDataTermino();

        if (Boolean.TRUE.equals(
                evento.getRecorrenciaAnual())) {

            int anos = Math.max(
                0,
                hoje.getYear() - inicio.getYear()
            );

            LocalDate inicioAtual =
                inicio.plusYears(anos);

            LocalDate terminoAtual =
                termino.plusYears(anos);

            // Verifica se a edição anterior
            // ainda está acontecendo
            if (anos > 0) {

                LocalDate inicioAnterior =
                    inicio.plusYears(anos - 1);

                LocalDate terminoAnterior =
                    termino.plusYears(anos - 1);

                if (!hoje.isBefore(inicioAnterior)
                        && !hoje.isAfter(terminoAnterior)) {

                    inicioAtual = inicioAnterior;
                    terminoAtual = terminoAnterior;
                }
            }

            inicio = inicioAtual;
            termino = terminoAtual;
        }

        String situacao;

        if (hoje.isBefore(inicio)) {
            situacao = "EM_BREVE";

        } else if (hoje.isAfter(termino)) {
            situacao = "ENCERRADO";

        } else {
            situacao = "ATIVO";
        }

        String nome = evento.getNome();

        // Calcula automaticamente o aniversário
        if (nome.equalsIgnoreCase(
                "Aniversário da Brassaria")
                || nome.equalsIgnoreCase(
                "780 Anos da Brassaria")) {

            int idade = inicio.getYear() - 1246;

            nome = idade + " Anos da Brassaria";
        }

        return new EventoExibicao(
            evento.getId(),
            nome,
            evento.getDescricao(),
            inicio,
            termino,
            situacao
        );
    }

    // Determina a ordem de apresentação
    private int prioridade(String situacao) {

        return switch (situacao) {
            case "ATIVO" -> 0;
            case "EM_BREVE" -> 1;
            default -> 2;
        };
    }
}
