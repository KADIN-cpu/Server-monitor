package com.kadin.servermonitor.notifier;

import com.kadin.servermonitor.model.Server;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Envia alertas por e-mail via SMTP (Gmail por padrao).
 * Ativo apenas quando monitor.mail.enabled=true e os destinatarios estao definidos.
 * Use uma "senha de app" do Google, nunca a senha real da conta.
 */
@Component
@Slf4j
public class EmailNotifier implements Notifier {

    private final JavaMailSender mailSender;

    @Value("${monitor.mail.enabled:false}")
    private boolean enabled;

    @Value("${monitor.mail.from:}")
    private String from;

    @Value("${monitor.mail.to:}")
    private String to;

    public EmailNotifier(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void notify(Server server, String message) {
        if (!enabled || to == null || to.isBlank()) {
            return;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            if (from != null && !from.isBlank()) {
                mail.setFrom(from);
            }
            mail.setTo(to.split(","));
            mail.setSubject("[Server Monitor] " + server.getName());
            mail.setText(message);
            mailSender.send(mail);
            log.info("Alerta enviado por e-mail para {}", to);
        } catch (Exception e) {
            log.warn("Falha ao enviar e-mail: {}", e.getMessage());
        }
    }
}
