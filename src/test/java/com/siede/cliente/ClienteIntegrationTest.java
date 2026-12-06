package com.siede.cliente;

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
class ClienteIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void altaListadoYBusquedaPorId() {
        String nombre = "Cliente " + suffix();
        Long id = postAndGetId("/api/clientes",
                cliente(nombre, "1144556677", "cliente" + suffix() + "@mail.com"), "clienteId");

        ResponseEntity<Map> detalle = restTemplate.getForEntity("/api/clientes/" + id, Map.class);
        assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(detalle.getBody().get("nombre")).isEqualTo(nombre);

        ResponseEntity<List> listado = restTemplate.getForEntity("/api/clientes", List.class);
        assertThat(listado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listadoContainsId(listado.getBody(), "clienteId", id)).isTrue();
    }

    @Test
    void altaInvalidaDevuelveBadRequest() {
        assertThat(restTemplate.postForEntity("/api/clientes",
                cliente("", null, "ok@mail.com"), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(restTemplate.postForEntity("/api/clientes",
                cliente("Nombre", null, "no-es-email"), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(restTemplate.postForEntity("/api/clientes",
                cliente("x".repeat(101), null, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void modificacionActualizaDatos() {
        Long id = postAndGetId("/api/clientes",
                cliente("Original " + suffix(), "114", "orig@mail.com"), "clienteId");
        Map<String, Object> cambios = cliente("Modificado " + suffix(), "115", "mod@mail.com");

        ResponseEntity<Map> respuesta = restTemplate.exchange(
                "/api/clientes/" + id, HttpMethod.PUT, new HttpEntity<>(cambios), Map.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody().get("telefono")).isEqualTo("115");
        assertThat(respuesta.getBody().get("email")).isEqualTo("mod@mail.com");
    }

    @Test
    void eliminacionYEliminacionInexistente() {
        Long id = postAndGetId("/api/clientes",
                cliente("Eliminar " + suffix(), null, null), "clienteId");

        ResponseEntity<Void> eliminado = restTemplate.exchange(
                "/api/clientes/" + id, HttpMethod.DELETE, null, Void.class);
        assertThat(eliminado.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(restTemplate.getForEntity("/api/clientes/" + id, Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(restTemplate.exchange("/api/clientes/999999999", HttpMethod.DELETE,
                null, Void.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void eliminacionConReservasDevuelveConflicto() {
        Long clienteId = postAndGetId("/api/clientes",
                cliente("ConReserva " + suffix(), null, null), "clienteId");
        crearReserva(clienteId);

        ResponseEntity<Void> respuesta = restTemplate.exchange(
                "/api/clientes/" + clienteId, HttpMethod.DELETE, null, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    private void crearReserva(Long clienteId) {
        Long mesaId = postAndGetId("/api/mesas", mesa(4), "mesaId");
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

    private Map<String, Object> cliente(String nombre, String telefono, String email) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("telefono", telefono);
        body.put("email", email);
        return body;
    }

    private Map<String, Object> mesa(int capacidad) {
        Map<String, Object> body = new HashMap<>();
        body.put("capacidad", capacidad);
        body.put("numero", 1 + (int) (Math.random() * 900000));
        body.put("ubicacion", "Salon");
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
