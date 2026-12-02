
package com.brassaria.internacional.Controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.brassaria.internacional.Model.EventoExibicao;
import com.brassaria.internacional.Service.EventoService;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoService service;

    // Construtor
    public EventoController(EventoService service) {
        this.service = service;
    }

    // Consulta todos os eventos
    @GetMapping
    public List<EventoExibicao> listar() {
        return service.listarEventos();
    }

    // Endpoint para testar o Controller
    @GetMapping("/teste")
    public String testar() {
        return "API de eventos funcionando!";
    }
}
