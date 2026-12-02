
package com.brassaria.internacional.Config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${brassaria.upload.diretorio}")
    private String diretorioImagens;

    @Override
    public void addResourceHandlers(
            ResourceHandlerRegistry registry) {

        // Identifica o diretorio configurado
        Path caminho = Path.of(diretorioImagens)
                .toAbsolutePath()
                .normalize();

        try {

            // Cria as pastas caso ainda nao existam
            Files.createDirectories(
                    caminho.resolve("produtos")
            );

            Files.createDirectories(
                    caminho.resolve("eventos")
            );

        } catch (IOException erro) {

            throw new UncheckedIOException(
                "Erro ao preparar pasta de imagens",
                erro
            );
        }

        // Converte o caminho para um endereco de arquivo
        String local = caminho.toUri().toString();

        if (!local.endsWith("/")) {
            local += "/";
        }

        // Disponibiliza as imagens no navegador
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(local);

        System.out.println(
            "Diretorio de imagens: " + caminho
        );
    }
}
