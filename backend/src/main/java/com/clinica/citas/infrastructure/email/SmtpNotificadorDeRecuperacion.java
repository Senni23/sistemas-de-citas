package com.clinica.citas.infrastructure.email;

import com.clinica.citas.application.identidad.NotificadorDeRecuperacion;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

/** Envia el correo por SMTP (Gmail). Sirve en local y en servidores que permiten los puertos de correo. */
public class SmtpNotificadorDeRecuperacion implements NotificadorDeRecuperacion {

    private final JavaMailSender mailSender;
    private final String frontendUrl;

    public SmtpNotificadorDeRecuperacion(JavaMailSender mailSender, String frontendUrl) {
        this.mailSender = mailSender;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void enviarEnlace(String destinatario, String token) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(destinatario);
        mensaje.setSubject(MensajeDeRecuperacion.ASUNTO);
        mensaje.setText(MensajeDeRecuperacion.texto(MensajeDeRecuperacion.enlace(frontendUrl, token)));
        mailSender.send(mensaje);
    }
}
