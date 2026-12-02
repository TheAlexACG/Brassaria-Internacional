package com.brassaria.internacional.Controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.brassaria.internacional.Model.AdminDTO;
import com.brassaria.internacional.Service.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/produtos")
    public List<AdminDTO.ProdutoSaida> produtos() {
        return service.listarProdutos();
    }

    @PostMapping("/produtos")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDTO.ProdutoSaida criarProduto(@RequestBody AdminDTO.ProdutoEntrada e) {
        return service.criarProduto(e);
    }

    @PutMapping("/produtos/{id}")
    public AdminDTO.ProdutoSaida atualizarProduto(@PathVariable Long id,
            @RequestBody AdminDTO.ProdutoEntrada e) {
        return service.atualizarProduto(id, e);
    }

    @DeleteMapping("/produtos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirProduto(@PathVariable Long id) {
        service.excluirProduto(id);
    }

    @GetMapping("/eventos")
    public List<AdminDTO.EventoSaida> eventos() {
        return service.listarEventos();
    }

    @PostMapping("/eventos")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDTO.EventoSaida criarEvento(@RequestBody AdminDTO.EventoEntrada e) {
        return service.criarEvento(e);
    }

    @PutMapping("/eventos/{id}")
    public AdminDTO.EventoSaida atualizarEvento(@PathVariable Integer id,
            @RequestBody AdminDTO.EventoEntrada e) {
        return service.atualizarEvento(id, e);
    }

    @DeleteMapping("/eventos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirEvento(@PathVariable Integer id) {
        service.excluirEvento(id);
    }
}
