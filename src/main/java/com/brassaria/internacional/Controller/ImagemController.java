
package com.brassaria.internacional.Controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.brassaria.internacional.Service.ImagemService;

@RestController
@RequestMapping("/api/admin/imagens")
public class ImagemController {

    private final ImagemService service;

    public ImagemController(ImagemService service) {
        this.service = service;
    }

    // Recebe imagem de bebida
    @PostMapping(
        value = "/produtos/{id}",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, String> enviarProduto(
            @PathVariable Long id,
            @RequestParam("arquivo") MultipartFile arquivo) {

        String url = service.salvarProduto(id, arquivo);

        return Map.of(
            "mensagem", "Imagem salva com sucesso.",
            "imagemUrl", url
        );
    }

    // Recebe imagem de evento
    @PostMapping(
        value = "/eventos/{id}",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, String> enviarEvento(
            @PathVariable Integer id,
            @RequestParam("arquivo") MultipartFile arquivo) {

        String url = service.salvarEvento(id, arquivo);

        return Map.of(
            "mensagem", "Imagem salva com sucesso.",
            "imagemUrl", url
        );
    }
}
