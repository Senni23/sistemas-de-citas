package com.clinica.citas.infrastructure.email;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** El correo se prueba contra un servidor falso en este equipo: no se envia nada real. */
class CorreoDeRecuperacionTest {

    @Test
    @DisplayName("El enlace apunta a la raiz del sitio, aunque la direccion termine en barra")
    void enlace_apuntaALaRaiz() {
        assertThat(MensajeDeRecuperacion.enlace("https://ejemplo.com/", "abc"))
                .isEqualTo("https://ejemplo.com/?restablecer=abc");
    }

    @Test
    @DisplayName("Por Brevo se envia la clave en la cabecera api-key, el destinatario y el enlace")
    void brevo_enviaLaPeticionEsperada() throws IOException {
        AtomicReference<String> clave = new AtomicReference<>();
        AtomicReference<String> cuerpo = new AtomicReference<>();
        try (ServerSocket servidor = servidor(201, clave, cuerpo)) {
            notificador(servidor).enviarEnlace("paciente@example.com", "token-1");
        }

        assertThat(clave.get()).isEqualTo("clave-de-prueba");
        assertThat(cuerpo.get())
                .contains("\"email\":\"paciente@example.com\"")
                .contains("\"email\":\"remitente@example.com\"")
                .contains("?restablecer=token-1");
    }

    @Test
    @DisplayName("Si Brevo rechaza el envio se informa el error")
    void brevo_rechazo_lanzaError() throws IOException {
        try (ServerSocket servidor = servidor(401, new AtomicReference<>(), new AtomicReference<>())) {
            assertThatThrownBy(() -> notificador(servidor).enviarEnlace("paciente@example.com", "token-1"))
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("401");
        }
    }

    @Test
    @DisplayName("En segundo plano, un fallo de envio no rompe la solicitud del usuario")
    void segundoPlano_noPropagaElFallo() {
        NotificadorEnSegundoPlano notificador = new NotificadorEnSegundoPlano((destinatario, token) -> {
            throw new IllegalStateException("puerto bloqueado");
        }, Runnable::run);

        assertThatCode(() -> notificador.enviarEnlace("paciente@example.com", "t")).doesNotThrowAnyException();
    }

    private BrevoNotificadorDeRecuperacion notificador(ServerSocket servidor) {
        return new BrevoNotificadorDeRecuperacion("http://localhost:" + servidor.getLocalPort() + "/correo",
                "clave-de-prueba", "remitente@example.com", "https://ejemplo.com");
    }

    /** Servidor minimo: atiende una peticion, guarda lo recibido y responde con el estado pedido. */
    private ServerSocket servidor(int estado, AtomicReference<String> clave, AtomicReference<String> cuerpo) throws IOException {
        ServerSocket servidor = new ServerSocket(0);
        Thread atencion = new Thread(() -> {
            try (Socket cliente = servidor.accept()) {
                // El mensaje de prueba solo tiene letras ASCII, asi que un caracter equivale a un byte.
                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(cliente.getInputStream(), StandardCharsets.ISO_8859_1));
                int largo = 0;
                for (String linea = entrada.readLine(); linea != null && !linea.isEmpty(); linea = entrada.readLine()) {
                    String[] partes = linea.split(":", 2);
                    if (partes[0].equalsIgnoreCase("api-key")) {
                        clave.set(partes[1].trim());
                    } else if (partes[0].equalsIgnoreCase("Content-Length")) {
                        largo = Integer.parseInt(partes[1].trim());
                    }
                }
                char[] datos = new char[largo];
                for (int leidos = 0, n; leidos < largo && (n = entrada.read(datos, leidos, largo - leidos)) != -1; ) {
                    leidos += n;
                }
                cuerpo.set(new String(datos));
                String fin = "\r\n";
                cliente.getOutputStream().write(("HTTP/1.1 " + estado + " X" + fin + "Content-Length: 0" + fin
                        + "Connection: close" + fin + fin).getBytes(StandardCharsets.UTF_8));
                cliente.getOutputStream().flush();
            } catch (IOException ex) {
                // el servidor se cerro al terminar la prueba
            }
        });
        atencion.setDaemon(true);
        atencion.start();
        return servidor;
    }
}
