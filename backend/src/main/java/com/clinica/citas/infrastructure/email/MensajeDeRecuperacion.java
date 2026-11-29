package com.clinica.citas.infrastructure.email;

/** El texto del correo de recuperacion, comun a las dos formas de envio. */
final class MensajeDeRecuperacion {

    static final String ASUNTO = "MEDICENTER - Recupera tu contrasena";

    private MensajeDeRecuperacion() {
    }

    /**
     * El enlace apunta a la raiz del sitio, que siempre existe en un hosting estatico; la aplicacion lee el
     * parametro y abre la pantalla de nueva contrasena. Apuntar a /restablecer-password daba error 404.
     */
    static String enlace(String frontendUrl, String token) {
        return frontendUrl.trim().replaceAll("/+$", "") + "/?restablecer=" + token;
    }

    static String texto(String enlace) {
        return "Hola,\n\n"
                + "Recibimos una solicitud para restablecer la contrasena de tu cuenta en MEDICENTER.\n\n"
                + "Para crear una nueva contrasena, ingresa al siguiente enlace (valido por 1 hora):\n"
                + enlace + "\n\n"
                + "Si tu no solicitaste este cambio, puedes ignorar este correo.\n\n"
                + "Atentamente,\nMEDICENTER";
    }
}
