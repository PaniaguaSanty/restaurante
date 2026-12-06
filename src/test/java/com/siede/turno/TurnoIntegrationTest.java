package com.siede.turno;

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
class TurnoIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void altaYListadoOrdenadoPorOrden() {
        Long idMayor = postAndGetId("/api/turnos", turno("T-" + suffix(), 50), "turnoId");
        Long idMenor = postAndGetId("/api/turnos", turno("T-" + suffix(), 10), "turnoId");

        ResponseEntity<List> listado = restTemplate.getForEntity("/api/turnos", List.class);
        assertThat(listado.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<?> items = listado.getBody();

        assertThat(listadoContainsName(items, "MEDIODIA")).isTrue();
        assertThat(listadoContainsName(items, "NOCHE")).isTrue();
        assertThat(indexOfId(items, idMenor)).isLessThan(indexOfId(items, idMayor));
    }

    @Test
    void nombreDuplicadoIgnorandoMayusculasDevuelveConflicto() {
        String nombre = "T-" + suffix();
        postAndGetId("/api/turnos", turno(nombre, 1), "turnoId");

        ResponseEntity<Map> duplicado = restTemplate.postForEntity(
                "/api/turnos", turno(nombre.toLowerCase(), 2), Map.class);
        assertThat(duplicado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void altaInvalidaDevuelveBadRequest() {
        assertThat(restTemplate.postForEntity("/api/turnos",
                turno("", 1), Map.class).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        Map<String, Object> ordenInvalido = new HashMap<>();
        ordenInvalido.put("nombre", "T-" + suffix());
        ordenInvalido.put("orden", -1);
        assertThat(restTemplate.postForEntity("/api/turnos",
                ordenInvalido, Map.class).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void modificacionYInexistente() {
        Long id = postAndGetId("/api/turnos", turno("T-" + suffix(), 5), "turnoId");
        String nuevoNombre = "T-" + suffix();

        ResponseEntity<Map> respuesta = restTemplate.exchange(
                "/api/turnos/" + id, HttpMethod.PUT, new HttpEntity<>(turno(nuevoNombre, 7)), Map.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody().get("nombre")).isEqualTo(nuevoNombre);
        assertThat(((Number) respuesta.getBody().get("orden")).intValue()).isEqualTo(7);

        assertThat(restTemplate.getForEntity("/api/turnos/999999999", Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void eliminacionYEliminacionInexistente() {
        Long id = postAndGetId("/api/turnos", turno("T-" + suffix(), 1), "turnoId");

        ResponseEntity<Void> eliminado = restTemplate.exchange(
                "/api/turnos/" + id, HttpMethod.DELETE, null, Void.class);
        assertThat(eliminado.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(restTemplate.getForEntity("/api/turnos/" + id, Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(restTemplate.exchange("/api/turnos/999999999", HttpMethod.DELETE,
                null, Void.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void eliminacionConReservasDevuelveConflicto() {
        Long turnoId = postAndGetId("/api/turnos", turno("T-" + suffix(), 1), "turnoId");
        crearReserva(turnoId);

        ResponseEntity<Void> respuesta = restTemplate.exchange(
                "/api/turnos/" + turnoId, HttpMethod.DELETE, null, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    private void crearReserva(Long turnoId) {
        Long clienteId = postAndGetId("/api/clientes", cliente("Cliente " + suffix()), "clienteId");
        Long mesaId = postAndGetId("/api/mesas", mesa(), "mesaId");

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

    private Map<String, Object> turno(String nombre, int orden) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("orden", orden);
        return body;
    }

    private Map<String, Object> cliente(String nombre) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        return body;
    }

    private Map<String, Object> mesa() {
        Map<String, Object> body = new HashMap<>();
        body.put("capacidad", 4);
        body.put("numero", 1 + (int) (Math.random() * 900000));
        body.put("ubicacion", "Salon");
        return body;
    }

    private boolean listadoContainsName(List<?> items, String nombre) {
        return items.stream()
                .map(item -> (Map<?, ?>) item)
                .anyMatch(item -> nombre.equals(item.get("nombre")));
    }

    private int indexOfId(List<?> items, Long id) {
        for (int i = 0; i < items.size(); i++) {
            Map<?, ?> item = (Map<?, ?>) items.get(i);
            if (((Number) item.get("turnoId")).longValue() == id) {
                return i;
            }
        }
        return -1;
    }

    private String suffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
