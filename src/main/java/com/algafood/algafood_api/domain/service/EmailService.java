package com.algafood.algafood_api.domain.service;

import com.algafood.algafood_api.domain.model.Pedido;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;
import freemarker.template.Configuration;
import freemarker.template.Template;

import java.util.HashMap;
import java.util.Map;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final Configuration freemarkerConfig;

    public EmailService(JavaMailSender mailSender, Configuration freemarkerConfig) {
        this.mailSender = mailSender;
        this.freemarkerConfig = freemarkerConfig;
    }

    public void enviarEmailConfirmacao(Pedido pedido) {
        try {
            // Modelo de dados para o template
            Map<String, Object> model = new HashMap<>();
            model.put("pedido", pedido);

            // Carrega e processa o template FTL
            Template template = freemarkerConfig.getTemplate("pedido-confirmado.ftl");
            String corpo = FreeMarkerTemplateUtils.processTemplateIntoString(template, model);

            // Monta a mensagem
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            helper.setTo(pedido.getCliente().getEmail());
            helper.setSubject("Pedido confirmado #" + pedido.getCodigo());
            helper.setText(corpo, true); // true = HTML

            // Envia
            mailSender.send(mimeMessage);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao enviar e-mail de confirmação", e);
        }
    }

    public void enviarEmailCancelamento(Pedido pedido) {
        try {
            // Modelo de dados para o template
            Map<String, Object> model = new HashMap<>();
            model.put("pedido", pedido);

            // Carrega e processa o template FTL
            Template template = freemarkerConfig.getTemplate("pedido-cancelado.ftl");
            String corpo = FreeMarkerTemplateUtils.processTemplateIntoString(template, model);

            // Monta a mensagem
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

            helper.setTo(pedido.getCliente().getEmail());
            helper.setSubject("Pedido cancelado #" + pedido.getCodigo());
            helper.setText(corpo, true); // true = HTML

            // Envia
            mailSender.send(mimeMessage);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao enviar e-mail de cancelamento", e);
        }
    }
}
