package com.clinica.citas.infrastructure.email;

import com.clinica.citas.application.identidad.NotificadorDeRecuperacion;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Envia el correo con la API web de Brevo (HTTPS). Se usa cuando existe BREVO_API_KEY, porque algunos
 * hostings gratuitos (como Render) bloquean los puertos SMTP.
 */
public class BrevoNotificadorDeRecuperacion implements NotificadorDeRecuperacion {

    private static final int ESPERA_MAXIMA_MS = 15_000;

    private final ObjectMapper json = new ObjectMapper();
    private final URI url;
    private final String apiKey;
    private final String remitente;
    private final String frontendUrl;

    public BrevoNotificadorDeRecuperacion(String url, String apiKey, String remitente, String frontendUrl) {
        this.url = URI.create(url);
        this.apiKey = apiKey;
        this.remitente = remitente;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void enviarEnlace(String destinatario, String token) {
        try {
            byte[] cuerpo = json.writeValueAsBytes(Map.of(
                    "sender", Map.of("name", "MEDICENTER", "email", remitente),
                    "to", List.of(Map.of("email", destinatario)),
                    "subject", MensajeDeRecuperacion.ASUNTO,
                    "textContent", MensajeDeRecuperacion.texto(MensajeDeRecuperacion.enlace(frontendUrl, token))));
            // HttpURLConnection usa conexiones simples, que funcionan tambien en equipos Windows donde
            // el cliente HTTP nuevo de Java falla con "Unable to establish loopback connection".
            HttpURLConnection conexion = (HttpURLConnection) url.toURL().openConnection();
            conexion.setRequestMethod("POST");
            conexion.setConnectTimeout(ESPERA_MAXIMA_MS);
            conexion.setReadTimeout(ESPERA_MAXIMA_MS);
            conexion.setDoOutput(true);
            conexion.setRequestProperty("api-key", apiKey);
            conexion.setRequestProperty("Content-Type", "application/json");
            conexion.setRequestProperty("Accept", "application/json");
            try (OutputStream salida = conexion.getOutputStream()) {
                salida.write(cuerpo);
            }
            int estado = conexion.getResponseCode();
            if (estado / 100 != 2) {
                throw new IllegalStateException("Brevo rechazo el correo (" + estado + "): " + leer(conexion.getErrorStream()));
            }
            conexion.disconnect();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo conectar con Brevo: " + ex.getMessage(), ex);
        }
    }

    private static String leer(InputStream flujo) throws IOException {
        if (flujo == null) {
            return "";
        }
        try (flujo) {
            return new String(flujo.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
