package com.clinica.citas.infrastructure.email;

import com.clinica.citas.application.identidad.NotificadorDeRecuperacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executor;

/**
 * Envia el correo aparte, para que la pantalla responda al instante (y tarde lo mismo exista o no la cuenta).
 * Si el envio falla queda registrado como ERROR en la consola del servidor.
 */
public class NotificadorEnSegundoPlano implements NotificadorDeRecuperacion {

    private static final Logger log = LoggerFactory.getLogger(NotificadorEnSegundoPlano.class);

    private final NotificadorDeRecuperacion envio;
    private final Executor ejecutor;

    public NotificadorEnSegundoPlano(NotificadorDeRecuperacion envio, Executor ejecutor) {
        this.envio = envio;
        this.ejecutor = ejecutor;
    }

    @Override
    public void enviarEnlace(String destinatario, String token) {
        ejecutor.execute(() -> {
            try {
                envio.enviarEnlace(destinatario, token);
                log.info("Correo de recuperacion enviado a {}", destinatario);
            } catch (Exception ex) {
                log.error("NO se pudo enviar el correo de recuperacion a {}: {}", destinatario, ex.getMessage());
            }
        });
    }
}
