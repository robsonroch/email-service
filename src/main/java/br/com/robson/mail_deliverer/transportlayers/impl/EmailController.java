package br.com.robson.mail_deliverer.transportlayers.impl;

import br.com.robson.mail_deliverer.interactors.EmailService;
import br.com.robson.mail_deliverer.transportelayers.api.EmailsApi;
import br.com.robson.mail_deliverer.transportelayers.model.EmailConfirmacaoComHtmlRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/emails")
@RequiredArgsConstructor
public class EmailController implements EmailsApi{

    private final EmailService emailService;

    @Override
    public ResponseEntity<Void> emailsConfirmacaoPersonalizadaPost(String destino, String nomeUsuario, String sistemaOrigem, String textoHtml) {
        emailService.enviarEmailConfirmacao(destino, nomeUsuario, sistemaOrigem, textoHtml);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> emailsConfirmacaoPost(String destino, String nomeUsuario, String sistemaOrigem) {
        emailService.enviarEmailConfirmacao(destino, nomeUsuario, sistemaOrigem);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> emailsComAnexoPost(String destino, String assunto, String corpoHtml, MultipartFile anexo, String nomeArquivo) {
        byte[] conteudo = null;
        try {
            conteudo = anexo.getBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        emailService.enviarEmailComAnexo(destino, assunto, corpoHtml, conteudo, nomeArquivo);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> emailsComCopiaPost(String destino, String copia, String assunto, String corpoHtml) {
        emailService.enviarEmailComCopia(destino, copia, assunto, corpoHtml);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> emailsConfirmacaoHtmlPost(EmailConfirmacaoComHtmlRequest request) {

        emailService.enviarEmailConfirmacao(
                request.getDestino(),
                request.getNomeUsuario(),
                request.getSistemaOrigem(),
                request.getConteudoHtml()
        );

        return ResponseEntity.ok().build();
    }
}
