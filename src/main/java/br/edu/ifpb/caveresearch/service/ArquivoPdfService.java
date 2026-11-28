package br.edu.ifpb.caveresearch.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ArquivoPdfService {
    private static final long TAMANHO_MAXIMO = 5 * 1024 * 1024;

    public byte[] ler(MultipartFile arquivo) {
        if (arquivo.isEmpty() || !"application/pdf".equalsIgnoreCase(arquivo.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um arquivo PDF nao vazio");
        }
        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Arquivo excede 5 MB");
        }
        try {
            byte[] conteudo = arquivo.getBytes();
            byte[] assinatura = "%PDF-".getBytes(StandardCharsets.US_ASCII);
            if (conteudo.length < assinatura.length || !java.util.Arrays.equals(
                    java.util.Arrays.copyOf(conteudo, assinatura.length), assinatura)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arquivo PDF invalido");
            }
            return conteudo;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nao foi possivel ler o arquivo");
        }
    }
}
