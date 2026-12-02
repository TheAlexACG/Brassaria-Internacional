
package com.brassaria.internacional.Service;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.*;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.brassaria.internacional.Repositorio.ProdutoRepositorio;
import com.brassaria.internacional.Repositorio.EventoRepositorio;

@Service
public class ImagemService {

    private static final long LIMITE = 5L * 1024 * 1024;

    private final Path diretorio;
    private final ProdutoRepositorio produtos;
    private final EventoRepositorio eventos;

    public ImagemService(
            @Value("${brassaria.upload.diretorio}")
            String diretorio,
            ProdutoRepositorio produtos,
            EventoRepositorio eventos) {

        this.diretorio = Path.of(diretorio)
                .toAbsolutePath()
                .normalize();

        this.produtos = produtos;
        this.eventos = eventos;
    }

    // Upload da fotografia de uma bebida
    public String salvarProduto(
            Long id, MultipartFile arquivo) {

        if (!produtos.existsById(id)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Bebida não encontrada."
            );
        }

        return salvar(
            arquivo, "produtos", "produto-" + id + ".png"
        );
    }

    // Upload da imagem de um evento
    public String salvarEvento(
            Integer id, MultipartFile arquivo) {

        if (!eventos.existsById(id)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Evento não encontrado."
            );
        }

        return salvar(
            arquivo, "eventos", "evento-" + id + ".png"
        );
    }

    // Valida e salva o arquivo
    private String salvar(
            MultipartFile arquivo,
            String pasta,
            String nomeArquivo) {

        if (arquivo == null || arquivo.isEmpty()
                || arquivo.getSize() > LIMITE) {
            throw erro("Imagem vazia ou maior que 5 MB.");
        }

        String tipo = arquivo.getContentType();
        String nomeOriginal = arquivo.getOriginalFilename();

        if (!Set.of("image/jpeg", "image/png")
                .contains(tipo == null ? "" : tipo)) {
            throw erro("Envie uma imagem JPG ou PNG.");
        }

        String nome = nomeOriginal == null ? ""
            : nomeOriginal.toLowerCase(Locale.ROOT);

        if (!(nome.endsWith(".jpg")
                || nome.endsWith(".jpeg")
                || nome.endsWith(".png"))) {
            throw erro("Extensão não permitida.");
        }

        Path destino = diretorio
                .resolve(pasta)
                .resolve(nomeArquivo)
                .normalize();

        Path temporario = null;

        try {
            // Decodifica a imagem e valida seu formato real
            BufferedImage imagem = lerImagem(arquivo);

            Files.createDirectories(destino.getParent());

            // Salva primeiro num arquivo temporário
            temporario = Files.createTempFile(
                destino.getParent(), ".imagem-", ".tmp"
            );

            try (OutputStream saida =
                    Files.newOutputStream(temporario)) {

                if (!ImageIO.write(imagem, "png", saida)) {
                    throw new IOException(
                        "Não foi possível converter para PNG."
                    );
                }
            }

            // Substitui a fotografia anterior
            try {
                Files.move(
                    temporario, destino,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                    temporario, destino,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

            return "/uploads/" + pasta + "/" + nomeArquivo;

        } catch (IOException e) {

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Não foi possível salvar a imagem.", e
            );

        } finally {

            if (temporario != null) {
                try {
                    Files.deleteIfExists(temporario);
                } catch (IOException ignored) {
                    // Registro de log pode ser adicionado
                }
            }
        }
    }

    // Verifica se o conteúdo é realmente uma imagem
    private BufferedImage lerImagem(MultipartFile arquivo)
            throws IOException {

        try (InputStream entrada = arquivo.getInputStream();
             ImageInputStream fluxo =
                ImageIO.createImageInputStream(entrada)) {

            if (fluxo == null) {
                throw erro("Arquivo de imagem inválido.");
            }

            Iterator<ImageReader> leitores =
                ImageIO.getImageReaders(fluxo);

            if (!leitores.hasNext()) {
                throw erro("Imagem não reconhecida.");
            }

            ImageReader leitor = leitores.next();

            try {
                leitor.setInput(fluxo, true, true);

                String formato = leitor.getFormatName();

                if (!formato.equalsIgnoreCase("png")
                    && !formato.equalsIgnoreCase("jpeg")) {
                    throw erro("Formato de imagem não permitido.");
                }

                int largura = leitor.getWidth(0);
                int altura = leitor.getHeight(0);

                if (largura <= 0 || altura <= 0
                    || largura > 4096 || altura > 4096
                    || (long) largura * altura > 12000000L) {

                    throw erro("Dimensões da imagem excedidas.");
                }

                BufferedImage original = leitor.read(0);

                if (original == null) {
                    throw erro("Não foi possível ler a imagem.");
                }

                // Recria a imagem sem metadados originais
                BufferedImage limpa = new BufferedImage(
                    original.getWidth(),
                    original.getHeight(),
                    BufferedImage.TYPE_INT_ARGB
                );

                Graphics2D desenho = limpa.createGraphics();
                try {
                    desenho.drawImage(original, 0, 0, null);
                } finally {
                    desenho.dispose();
                }

                return limpa;

            } finally {
                leitor.dispose();
            }
        }
    }

    private ResponseStatusException erro(String mensagem) {
        return new ResponseStatusException(
            HttpStatus.BAD_REQUEST, mensagem
        );
    }
}
