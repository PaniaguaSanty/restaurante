package com.siede.mesa;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.siede.AbstractIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@AutoConfigureTestRestTemplate
class MesaIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void altaValidaConEstadoInicialDisponible() {
        Long id = postAndGetId("/api/mesas", mesa(4, null), "mesaId");

        ResponseEntity<Map> detalle = restTemplate.getForEntity("/api/mesas/" + id, Map.class);
        assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(detalle.getBody().get("estado")).isEqualTo("DISPONIBLE");
        assertThat(((Number) detalle.getBody().get("capacidad")).intValue()).isEqualTo(4);
    }

    @Test
    void altaInvalidaDevuelveBadRequest() {
        assertThat(restTemplate.postForEntity("/api/mesas", mesa(0, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        Map<String, Object> numeroInvalido = new HashMap<>();
        numeroInvalido.put("capacidad", 4);
        numeroInvalido.put("numero", 0);
        assertThat(restTemplate.postForEntity("/api/mesas", numeroInvalido, Map.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void estadoInvalidoDevuelveBadRequest() {
        assertThat(restTemplate.postForEntity("/api/mesas", mesa(4, "VOLANDO"), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void consultaPorIdYPorFiltroDeEstado() {
        Long id = postAndGetId("/api/mesas", mesa(6, "OCUPADA"), "mesaId");

        ResponseEntity<List> filtrado = restTemplate.getForEntity("/api/mesas?estado=OCUPADA", List.class);
        assertThat(filtrado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listadoContainsId(filtrado.getBody(), "mesaId", id)).isTrue();

        ResponseEntity<Map> estadoInvalido = restTemplate.getForEntity("/api/mesas?estado=VOLANDO", Map.class);
        assertThat(estadoInvalido.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(restTemplate.getForEntity("/api/mesas/999999999", Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void modificacionActualizaDatos() {
        Long id = postAndGetId("/api/mesas", mesa(2, null), "mesaId");

        ResponseEntity<Map> respuesta = restTemplate.exchange(
                "/api/mesas/" + id, HttpMethod.PUT, new HttpEntity<>(mesa(8, "RESERVADA")), Map.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(((Number) respuesta.getBody().get("capacidad")).intValue()).isEqualTo(8);
        assertThat(respuesta.getBody().get("estado")).isEqualTo("RESERVADA");
    }

    @Test
    void eliminacionYEliminacionInexistente() {
        Long id = postAndGetId("/api/mesas", mesa(2, null), "mesaId");

        ResponseEntity<Void> eliminado = restTemplate.exchange(
                "/api/mesas/" + id, HttpMethod.DELETE, null, Void.class);
        assertThat(eliminado.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(restTemplate.getForEntity("/api/mesas/" + id, Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(restTemplate.exchange("/api/mesas/999999999", HttpMethod.DELETE,
                null, Void.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void eliminacionConReservasDevuelveConflicto() {
        Long mesaId = postAndGetId("/api/mesas", mesa(4, null), "mesaId");
        crearReserva(mesaId);

        ResponseEntity<Void> respuesta = restTemplate.exchange(
                "/api/mesas/" + mesaId, HttpMethod.DELETE, null, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    private void crearReserva(Long mesaId) {
        Long clienteId = postAndGetId("/api/clientes", cliente("Cliente " + suffix()), "clienteId");
        Long turnoId = postAndGetId("/api/turnos", turno("T-" + suffix()), "turnoId");

        Map<String, Object> reserva = new HashMap<>();
        reserva.put("clienteId", clienteId);
        reserva.put("mesaId", mesaId);
        reserva.put("turnoId", turnoId);
        reserva.put("cantidadPersonas", 2);
        reserva.put("fechaReserva", LocalDate.now().plusDays(3).toString());

        ResponseEntity<Map> creada = restTemplate.postForEntity("/api/reservas", reserva, Map.class);
        assertThat(creada.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    private Long postAndGetId(String url, Map<String, Object> body, String idField) {
        ResponseEntity<Map> response = restTemplate.postForEntity(url, body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return ((Number) response.getBody().get(idField)).longValue();
    }

    private Map<String, Object> mesa(int capacidad, String estado) {
        Map<String, Object> body = new HashMap<>();
        body.put("capacidad", capacidad);
        body.put("numero", 1 + (int) (Math.random() * 900000));
        body.put("ubicacion", "Salon");
        if (estado != null) {
            body.put("estado", estado);
        }
        return body;
    }

    private Map<String, Object> cliente(String nombre) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        return body;
    }

    private Map<String, Object> turno(String nombre) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("orden", 1 + (int) (Math.random() * 900));
        return body;
    }

    private boolean listadoContainsId(List<?> items, String field, Long id) {
        return items.stream()
                .map(item -> (Map<?, ?>) item)
                .anyMatch(item -> ((Number) item.get(field)).longValue() == id);
    }

    private String suffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
