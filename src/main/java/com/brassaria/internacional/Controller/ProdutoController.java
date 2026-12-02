package com.brassaria.internacional.Controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.brassaria.internacional.Service.ProdutoService;
import com.brassaria.internacional.Model.ProdutoExibicao;

//@RestController define um controlador cujos métodos retornam dados para as requisições HTTP, normalmente em JSON.
@RestController
//@RequestMapping("/api/produtos") estabelece o endereço utilizado para acessar esse controlador.
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    //@GetMapping determina que o método listar() responderá às solicitações HTTP do tipo GET.
    @GetMapping
    public List<ProdutoExibicao> listar() {
    	return service.listarProdutos();
    }

    //Método temporário para testar a API
    @GetMapping("/teste")
    public String testar() {
        return "API funcionando!";
    }
}

//Portanto, ao acessar: http://localhost:8080/api/produtos
//o Spring deverá consultar o banco de dados e retornar os produtos cadastrados em formato JSON.