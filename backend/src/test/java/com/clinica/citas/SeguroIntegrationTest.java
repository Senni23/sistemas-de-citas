package com.clinica.citas;

import com.clinica.citas.domain.catalogo.ServicioRepository;
import com.clinica.citas.domain.medicos.Medico;
import com.clinica.citas.domain.medicos.MedicoRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** El seguro mensual de punta a punta: pago, cobertura de citas, vista de administracion y comisiones. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext
class SeguroIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private MedicoRepository medicos;
    @Autowired
    private ServicioRepository servicios;

    private record Respuesta(int estado, JsonNode cuerpo) {
    }

    private Respuesta pedir(MockHttpServletRequestBuilder peticion, String token, String cuerpo) throws Exception {
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        if (cuerpo != null) {
            peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
        }
        var r = mockMvc.perform(peticion).andReturn().getResponse();
        String texto = r.getContentAsString();
        return new Respuesta(r.getStatus(), texto.isBlank() ? null : json.readTree(texto));
    }

    private JsonNode registrar(String dni, String correo) throws Exception {
        Respuesta r = pedir(post("/api/auth/registro"), null, "{\"nombres\":\"Seguro\",\"apellidos\":\"Prueba\",\"dni\":\"" + dni
                + "\",\"telefono\":\"900000000\",\"email\":\"" + correo + "\",\"direccion\":\"Lima\",\"password\":\"clave123\"}");
        assertThat(r.estado()).isEqualTo(201);
        return r.cuerpo();
    }

    private long servicioId(String nombre) {
        return servicios.listar().stream().filter(s -> s.nombre().equals(nombre)).findFirst().orElseThrow().id().valor();
    }

    private Respuesta agendar(JsonNode paciente, Medico medico, String servicio, LocalDate fecha, String hora) throws Exception {
        return pedir(post("/api/citas"), paciente.get("token").asText(), "{\"paciente\":{\"id\":" + paciente.get("entidadId")
                + "},\"medico\":{\"id\":" + medico.id().valor() + "},\"servicio\":{\"id\":" + servicioId(servicio)
                + "},\"fecha\":\"" + fecha + "\",\"hora\":\"" + hora + "\"}");
    }

    @Test
    @DisplayName("Con seguro: la primera consulta y el primer hemograma del mes salen gratis; lo demas se cobra")
    void flujoCompletoDelSeguro() throws Exception {
        String admin = pedir(post("/api/auth/login"), null, "{\"username\":\"admin\",\"password\":\"123456\"}")
                .cuerpo().get("token").asText();
        JsonNode paciente = registrar("70112233", "seguro.uno@example.com");
        String token = paciente.get("token").asText();
        Medico medico = medicos.listar().get(0);
        LocalDate manana = LocalDate.now().plusDays(1);

        // Sin seguro todavia
        assertThat(pedir(get("/api/seguro/mio"), token, null).cuerpo().get("activo").asBoolean()).isFalse();

        Respuesta pago = pedir(post("/api/seguro/afiliaciones"), token, "{\"metodoPago\":\"TARJETA_SIMULADA\"}");
        assertThat(pago.estado()).isEqualTo(201);
        assertThat(pago.cuerpo().get("monto").asDouble()).isEqualTo(100.0);

        JsonNode primera = agendar(paciente, medico, "Consulta de Medicina General", manana, "09:00").cuerpo();
        assertThat(primera.get("montoPagado").asDouble()).isZero();
        assertThat(primera.get("pagado").asBoolean()).isTrue();
        assertThat(primera.get("beneficioSeguro").asText()).isEqualTo("CONSULTA_MEDICINA_GENERAL");

        JsonNode segunda = agendar(paciente, medico, "Consulta de Medicina General", manana, "09:30").cuerpo();
        assertThat(segunda.get("pagado").asBoolean()).isFalse();
        assertThat(segunda.get("beneficioSeguro").isNull()).isTrue();

        JsonNode analisis = agendar(paciente, medico, "Hemograma", manana, "10:00").cuerpo();
        assertThat(analisis.get("beneficioSeguro").asText()).isEqualTo("ANALISIS_DE_SANGRE");

        JsonNode mio = pedir(get("/api/seguro/mio"), token, null).cuerpo();
        assertThat(mio.get("consultaDisponible").asBoolean()).isFalse();
        assertThat(mio.get("analisisDisponible").asBoolean()).isFalse();

        // Cancelar la consulta cubierta libera el beneficio y la segunda cita puede usarlo al pagar
        assertThat(pedir(patch("/api/citas/" + primera.get("id") + "/estado"), token, "{\"estado\":\"CANCELADA\"}").estado()).isEqualTo(200);
        JsonNode pagada = pedir(post("/api/citas/" + segunda.get("id") + "/pagar"), token, "{\"metodoPago\":\"TARJETA_SIMULADA\"}").cuerpo();
        assertThat(pagada.get("beneficioSeguro").asText()).isEqualTo("CONSULTA_MEDICINA_GENERAL");

        // La administracion ve cuantos pacientes tienen seguro
        JsonNode afiliados = pedir(get("/api/seguro/afiliados"), admin, null).cuerpo();
        assertThat(afiliados.get("totalAfiliados").asInt()).isEqualTo(1);
        assertThat(afiliados.get("afiliados").get(0).get("dni").asText()).isEqualTo("70112233");

        // Comisiones: 10 % del seguro pagado
        JsonNode ganancias = pedir(get("/api/finanzas/desarrolladores"), admin, null).cuerpo();
        assertThat(ganancias.get("ventaUsd").asInt()).isEqualTo(2000);
        assertThat(ganancias.get("mantenimientoMensualUsd").asInt()).isEqualTo(100);
        assertThat(ganancias.get("total").get("comisionSeguros").asDouble()).isEqualTo(10.0);
    }

    @Test
    @DisplayName("Una cita pagada genera 5 % de comision")
    void comisionPorCitaPagada() throws Exception {
        String admin = pedir(post("/api/auth/login"), null, "{\"username\":\"admin\",\"password\":\"123456\"}")
                .cuerpo().get("token").asText();
        double antes = pedir(get("/api/finanzas/desarrolladores"), admin, null).cuerpo().get("total").get("comisionCitas").asDouble();
        JsonNode paciente = registrar("70445566", "seguro.dos@example.com");
        JsonNode cita = agendar(paciente, medicos.listar().get(1), "Consulta de Pediatria", LocalDate.now().plusDays(2), "11:00").cuerpo();
        String token = paciente.get("token").asText();
        Respuesta r = pedir(post("/api/citas/" + cita.get("id") + "/pagar"), token, "{}");
        assertThat(r.estado()).isEqualTo(200);

        double despues = pedir(get("/api/finanzas/desarrolladores"), admin, null).cuerpo().get("total").get("comisionCitas").asDouble();
        assertThat(despues - antes).isEqualTo(2.5);
    }

    @Test
    @DisplayName("Permisos: el paciente no ve la lista de afiliados ni las ganancias, y sin sesion no hay acceso")
    void permisos() throws Exception {
        JsonNode paciente = registrar("70778899", "seguro.tres@example.com");
        String token = paciente.get("token").asText();
        String admin = pedir(post("/api/auth/login"), null, "{\"username\":\"admin\",\"password\":\"123456\"}")
                .cuerpo().get("token").asText();

        assertThat(pedir(get("/api/seguro/afiliados"), token, null).estado()).isEqualTo(403);
        assertThat(pedir(get("/api/finanzas/desarrolladores"), token, null).estado()).isEqualTo(403);
        assertThat(pedir(post("/api/seguro/afiliaciones"), admin, "{}").estado()).isEqualTo(403);
        assertThat(pedir(get("/api/seguro/mio"), null, null).estado()).isEqualTo(401);
    }
}
