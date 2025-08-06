package br.com.robson.mail_deliverer.interactors;

import br.com.robson.mail_deliverer.config.properties.SmtpProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

import org.apache.commons.lang3.tuple.Pair;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamSource;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    private final SmtpProperties smtpProperties;

    public void enviarEmailConfirmacao(String destino, String nomeUsuario, String sitemaOrigem) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(destino);
            helper.setSubject("Bem-vindo ao " + sitemaOrigem +"!");
            helper.setFrom(smtpProperties.getUsername());
            helper.setText(
                    """
                    <p>Olá <strong>%s</strong>,</p>
                    <p>Seu cadastro foi realizado com sucesso.</p>
                    <p>Agora você pode acessar o sistema com seu e-mail: <strong>%s</strong></p>
                    <p><em>Equipe Robsson SSO</em></p>
                    """.formatted(nomeUsuario, destino),
                    true
            );

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erro ao enviar e-mail para " + destino, e);
        }
    }

    public void enviarEmailConfirmacao(String destino, String nomeUsuario, String sitemaOrigem, String text) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(destino);
            helper.setSubject("Bem-vindo ao " + sitemaOrigem +"!");
            helper.setFrom(smtpProperties.getUsername());
            helper.setText(
                    text.formatted(nomeUsuario, destino),
                    true
            );

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erro ao enviar e-mail para " + destino, e);
        }
    }

    public void enviarEmailComAnexo(String destino, String assunto, String corpoHtml, byte[] anexo, String nomeArquivo) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(destino);
            helper.setSubject(assunto);
            helper.setFrom(smtpProperties.getUsername());
            helper.setText(corpoHtml, true);

            InputStreamSource attachment = new ByteArrayResource(anexo);
            helper.addAttachment(nomeArquivo, attachment);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erro ao enviar e-mail com anexo para " + destino, e);
        }
    }

    public void enviarEmailComCopia(String destino, String copia, String assunto, String corpoHtml) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(destino);
            helper.setCc(copia);
            helper.setSubject(assunto);
            helper.setFrom(smtpProperties.getUsername());
            helper.setText(corpoHtml, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erro ao enviar e-mail com cópia para " + destino + " e " + copia, e);
        }
    }

    public void enviarEmailConfirmacao(String destino, String nomeUsuario, String sistemaOrigem, List<Map<String, Object>> conteudoHtml) {
        try {
            String corpoHtml = montarTextoComElementoHtml(conteudoHtml);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(destino);
            helper.setSubject("Bem-vindo ao " + sistemaOrigem + "!");
            helper.setFrom(smtpProperties.getUsername());
            helper.setText(corpoHtml, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erro ao enviar e-mail com HTML dinâmico para " + destino, e);
        }
    }

    public String montarTextoComElementoHtml(List<Map<String, Object>> elementos) {
        StringBuilder html = new StringBuilder();
        for (Map<String, Object> elemento : elementos) {
            html.append(construirHtmlRecursivo(elemento));
        }
        return html.toString();
    }

    @SuppressWarnings("unchecked")
    private String construirHtmlRecursivo(Map<String, Object> elemento) {
        String tag = (String) elemento.get("tag");
        Object conteudo = elemento.get("conteudo");

        StringBuilder resultado = new StringBuilder();
        resultado.append("<").append(tag).append(">");

        if (conteudo instanceof String str) {
            resultado.append(str);
        } else if (conteudo instanceof Map<?, ?> innerMap) {
            resultado.append(construirHtmlRecursivo((Map<String, Object>) innerMap));
        } else if (conteudo instanceof List<?> lista) {
            for (Object obj : lista) {
                if (obj instanceof Map<?, ?> itemMap) {
                    resultado.append(construirHtmlRecursivo((Map<String, Object>) itemMap));
                } else {
                    resultado.append(obj);
                }
            }
        } else {
            resultado.append(String.valueOf(conteudo)); // fallback
        }

        resultado.append("</").append(tag).append(">");
        return resultado.toString();
    }

}
