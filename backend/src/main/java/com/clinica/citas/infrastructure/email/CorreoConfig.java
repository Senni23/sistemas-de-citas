package com.clinica.citas.infrastructure.email;

import com.clinica.citas.application.identidad.NotificadorDeRecuperacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Elige como se envia el correo de recuperacion segun la configuracion del servidor. */
@Configuration
public class CorreoConfig {

    private static final Logger log = LoggerFactory.getLogger(CorreoConfig.class);

    @Bean(destroyMethod = "shutdown")
    public ExecutorService ejecutorDeCorreo() {
        return Executors.newFixedThreadPool(2);
    }

    @Bean
    public NotificadorDeRecuperacion notificadorDeRecuperacion(
            JavaMailSender mailSender, ExecutorService ejecutorDeCorreo,
            @Value("${app.frontend-url}") String frontendUrl,
            @Value("${app.mail.brevo-api-key:}") String brevoApiKey,
            @Value("${app.mail.brevo-url:https://api.brevo.com/v3/smtp/email}") String brevoUrl,
            @Value("${app.mail.remitente:}") String remitente,
            @Value("${spring.mail.username:}") String usuarioSmtp) {
        NotificadorDeRecuperacion envio;
        if (!brevoApiKey.isBlank()) {
            String de = remitente.isBlank() ? usuarioSmtp : remitente;
            if (de.isBlank()) {
                log.warn("Correo: hay BREVO_API_KEY pero falta MAIL_FROM (el correo remitente verificado en Brevo)");
            }
            log.info("Correo de recuperacion: por la API de Brevo; enlaces hacia {}", frontendUrl);
            envio = new BrevoNotificadorDeRecuperacion(brevoUrl, brevoApiKey.trim(), de, frontendUrl);
        } else {
            if (usuarioSmtp.isBlank()) {
                log.warn("Correo SIN configurar: define MAIL_USERNAME y MAIL_APP_PASSWORD, o BREVO_API_KEY y MAIL_FROM");
            }
            log.info("Correo de recuperacion: por SMTP; enlaces hacia {}", frontendUrl);
            envio = new SmtpNotificadorDeRecuperacion(mailSender, frontendUrl);
        }
        return new NotificadorEnSegundoPlano(envio, ejecutorDeCorreo);
    }
}
