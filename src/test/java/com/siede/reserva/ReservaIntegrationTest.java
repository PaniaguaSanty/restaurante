package com.siede.reserva;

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
class ReservaIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void creacionValidaDevuelvePendienteYReferencias() {
        Long clienteId = crearCliente();
        Long mesaId = crearMesa(4);
        String turnoNombre = "T-" + suffix();
        Long turnoId = crearTurno(turnoNombre);
        String fecha = LocalDate.now().plusDays(5).toString();

        ResponseEntity<Map> creada = restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turnoId, 2, fecha, "Junto a ventana"), Map.class);

        assertThat(creada.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Map<?, ?> body = creada.getBody();
        assertThat(body.get("estado")).isEqualTo("PENDIENTE");
        assertThat(asLong(body, "clienteId")).isEqualTo(clienteId);
        assertThat(asLong(body, "mesaId")).isEqualTo(mesaId);
        assertThat(asLong(body, "turnoId")).isEqualTo(turnoId);
        assertThat(body.get("turnoNombre")).isEqualTo(turnoNombre);
        assertThat(((Number) body.get("cantidadPersonas")).intValue()).isEqualTo(2);
        assertThat(body.get("fechaReserva")).isEqualTo(fecha);
        assertThat(body.get("fechaCreacion")).isEqualTo(LocalDate.now().toString());
        assertThat(body.get("observacion")).isEqualTo("Junto a ventana");

        Long id = asLong(body, "reservaId");
        ResponseEntity<Map> detalle = restTemplate.getForEntity("/api/reservas/" + id, Map.class);
        assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(asLong(detalle.getBody(), "reservaId")).isEqualTo(id);
    }

    @Test
    void referenciasInexistentesDevuelvenNotFound() {
        Long clienteId = crearCliente();
        Long mesaId = crearMesa(4);
        Long turnoId = crearTurno("T-" + suffix());
        String fecha = LocalDate.now().plusDays(4).toString();

        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(999999999L, mesaId, turnoId, 2, fecha, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, 999999999L, turnoId, 2, fecha, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, 999999999L, 2, fecha, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(restTemplate.getForEntity("/api/reservas/999999999", Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void capacidadExcedidaDevuelveUnprocessableEntity() {
        ResponseEntity<Map> respuesta = restTemplate.postForEntity("/api/reservas",
                reserva(crearCliente(), crearMesa(4), crearTurno("T-" + suffix()), 5,
                        LocalDate.now().plusDays(4).toString(), null), Map.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void validacionesDeEntradaDevuelvenBadRequest() {
        Long clienteId = crearCliente();
        Long mesaId = crearMesa(10);
        Long turnoId = crearTurno("T-" + suffix());
        String fecha = LocalDate.now().plusDays(4).toString();

        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turnoId, 0, fecha, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turnoId, 2, fecha, "x".repeat(101)), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turnoId, 2, LocalDate.now().minusDays(1).toString(), null), Map.class)
                .getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turnoId, 2, null, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void listadoConFiltrosPorClienteMesaYEstado() {
        Long clienteA = crearCliente();
        Long clienteB = crearCliente();
        Long mesaA = crearMesa(4);
        Long mesaB = crearMesa(4);
        String fechaA = LocalDate.now().plusDays(6).toString();
        String fechaB = LocalDate.now().plusDays(7).toString();

        Long reservaA = crearReserva(clienteA, mesaA, crearTurno("T-" + suffix()), 2, fechaA);
        Long reservaB = crearReserva(clienteB, mesaB, crearTurno("T-" + suffix()), 2, fechaB);

        assertThat(getList("/api/reservas?clienteId=" + clienteA)).satisfies(items -> {
            assertThat(listadoContainsId(items, reservaA)).isTrue();
            assertThat(listadoContainsId(items, reservaB)).isFalse();
        });
        assertThat(getList("/api/reservas?mesaId=" + mesaA)).satisfies(items -> {
            assertThat(listadoContainsId(items, reservaA)).isTrue();
            assertThat(listadoContainsId(items, reservaB)).isFalse();
        });
        assertThat(listadoContainsId(getList("/api/reservas?estado=PENDIENTE"), reservaA)).isTrue();

        assertThat(patchEstado(reservaA, "CANCELADA").getStatusCode()).isEqualTo(HttpStatus.OK);
        List<?> canceladas = getList("/api/reservas?estado=CANCELADA");
        assertThat(listadoContainsId(canceladas, reservaA)).isTrue();
        assertThat(listadoContainsId(canceladas, reservaB)).isFalse();
    }

    @Test
    void modificacionValidaYClienteFechaCreacionInmutables() {
        Long clienteId = crearCliente();
        Long mesaOriginal = crearMesa(6);
        Long turnoOriginal = crearTurno("T-" + suffix());
        String fechaOriginal = LocalDate.now().plusDays(5).toString();
        Long id = crearReserva(clienteId, mesaOriginal, turnoOriginal, 2, fechaOriginal);

        Long mesaNueva = crearMesa(6);
        Long turnoNuevo = crearTurno("T-" + suffix());
        String fechaNueva = LocalDate.now().plusDays(8).toString();

        Map<String, Object> cambios = reserva(clienteId, mesaNueva, turnoNuevo, 3, fechaNueva, "Reprogramada");
        ResponseEntity<Map> respuesta = restTemplate.exchange(
                "/api/reservas/" + id, HttpMethod.PUT, new HttpEntity<>(cambios), Map.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        Map<?, ?> body = respuesta.getBody();
        assertThat(asLong(body, "clienteId")).isEqualTo(clienteId);
        assertThat(body.get("fechaCreacion")).isEqualTo(LocalDate.now().toString());
        assertThat(asLong(body, "mesaId")).isEqualTo(mesaNueva);
        assertThat(asLong(body, "turnoId")).isEqualTo(turnoNuevo);
        assertThat(((Number) body.get("cantidadPersonas")).intValue()).isEqualTo(3);
        assertThat(body.get("fechaReserva")).isEqualTo(fechaNueva);
        assertThat(body.get("observacion")).isEqualTo("Reprogramada");
    }

    @Test
    void modificacionQueExcedeCapacidadDevuelveUnprocessableEntity() {
        Long id = crearReserva(crearCliente(), crearMesa(4), crearTurno("T-" + suffix()), 2,
                LocalDate.now().plusDays(5).toString());
        Map<?, ?> actual = restTemplate.getForEntity("/api/reservas/" + id, Map.class).getBody();

        Map<String, Object> cambios = reserva(
                asLong(actual, "clienteId"), asLong(actual, "mesaId"), asLong(actual, "turnoId"), 5,
                (String) actual.get("fechaReserva"), null);
        ResponseEntity<Map> respuesta = restTemplate.exchange(
                "/api/reservas/" + id, HttpMethod.PUT, new HttpEntity<>(cambios), Map.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void modificacionDeReservaTerminalDevuelveUnprocessableEntity() {
        Long id = crearReserva(crearCliente(), crearMesa(4), crearTurno("T-" + suffix()), 2,
                LocalDate.now().plusDays(5).toString());
        assertThat(patchEstado(id, "CANCELADA").getStatusCode()).isEqualTo(HttpStatus.OK);
        Map<?, ?> actual = restTemplate.getForEntity("/api/reservas/" + id, Map.class).getBody();

        Map<String, Object> cambios = reserva(
                asLong(actual, "clienteId"), asLong(actual, "mesaId"), asLong(actual, "turnoId"), 3,
                (String) actual.get("fechaReserva"), null);
        ResponseEntity<Map> respuesta = restTemplate.exchange(
                "/api/reservas/" + id, HttpMethod.PUT, new HttpEntity<>(cambios), Map.class);

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void transicionesDeEstadoValidasEInvalidas() {
        Long id = crearReserva(crearCliente(), crearMesa(4), crearTurno("T-" + suffix()), 2,
                LocalDate.now().plusDays(5).toString());
        assertThat(patchEstado(id, "CONFIRMADA").getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(patchEstado(id, "COMPLETADA").getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(patchEstado(id, "CANCELADA").getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);

        Long directa = crearReserva(crearCliente(), crearMesa(4), crearTurno("T-" + suffix()), 2,
                LocalDate.now().plusDays(5).toString());
        assertThat(patchEstado(directa, "COMPLETADA").getStatusCode())
                .isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);

        Long cancelada = crearReserva(crearCliente(), crearMesa(4), crearTurno("T-" + suffix()), 2,
                LocalDate.now().plusDays(5).toString());
        assertThat(patchEstado(cancelada, "CANCELADA").getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(patchEstado(cancelada, "CONFIRMADA").getStatusCode())
                .isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void estadoDeEntradaInvalidoDevuelveBadRequest() {
        Long id = crearReserva(crearCliente(), crearMesa(4), crearTurno("T-" + suffix()), 2,
                LocalDate.now().plusDays(5).toString());

        Map<String, Object> vacio = new HashMap<>();
        assertThat(restTemplate.exchange("/api/reservas/" + id + "/estado", HttpMethod.PATCH,
                new HttpEntity<>(vacio), Map.class).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(patchEstado(id, "VOLANDO").getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void cupoOcupadoPorMesaFechaTurnoYLiberacionAlCancelar() {
        Long clienteId = crearCliente();
        Long mesaId = crearMesa(4);
        Long turno1 = crearTurno("T-" + suffix());
        Long turno2 = crearTurno("T-" + suffix());
        String fecha = LocalDate.now().plusDays(9).toString();

        Long primera = crearReserva(clienteId, mesaId, turno1, 2, fecha);
        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turno1, 2, fecha, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turno2, 2, fecha, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turno1, 2, LocalDate.now().plusDays(10).toString(), null), Map.class)
                .getStatusCode()).isEqualTo(HttpStatus.CREATED);

        assertThat(patchEstado(primera, "CANCELADA").getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turno1, 2, fecha, null), Map.class).getStatusCode())
                .isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void reprogramacionACupoOcupadoDevuelveConflicto() {
        Long clienteId = crearCliente();
        Long mesaId = crearMesa(4);
        Long turno1 = crearTurno("T-" + suffix());
        Long turno2 = crearTurno("T-" + suffix());
        Long turno3 = crearTurno("T-" + suffix());
        String fecha = LocalDate.now().plusDays(11).toString();

        crearReserva(clienteId, mesaId, turno1, 2, fecha);
        Long reservaB = crearReserva(clienteId, mesaId, turno2, 2, fecha);

        ResponseEntity<Map> conflicto = restTemplate.exchange("/api/reservas/" + reservaB, HttpMethod.PUT,
                new HttpEntity<>(reserva(clienteId, mesaId, turno1, 2, fecha, null)), Map.class);
        assertThat(conflicto.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Map> libre = restTemplate.exchange("/api/reservas/" + reservaB, HttpMethod.PUT,
                new HttpEntity<>(reserva(clienteId, mesaId, turno3, 2, fecha, null)), Map.class);
        assertThat(libre.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(asLong(libre.getBody(), "turnoId")).isEqualTo(turno3);
    }

    @Test
    void integridadReferencialImpideBorrarEntidadesConReservas() {
        Long clienteId = crearCliente();
        Long mesaId = crearMesa(4);
        Long turnoId = crearTurno("T-" + suffix());
        Long reservaId = crearReserva(clienteId, mesaId, turnoId, 2, LocalDate.now().plusDays(12).toString());

        assertThat(restTemplate.exchange("/api/clientes/" + clienteId, HttpMethod.DELETE,
                null, Void.class).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(restTemplate.exchange("/api/mesas/" + mesaId, HttpMethod.DELETE,
                null, Void.class).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(restTemplate.exchange("/api/turnos/" + turnoId, HttpMethod.DELETE,
                null, Void.class).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        assertThat(restTemplate.getForEntity("/api/reservas/" + reservaId, Map.class).getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    private Long crearCliente() {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", "Cliente " + suffix());
        return postAndGetId("/api/clientes", body, "clienteId");
    }

    private Long crearMesa(int capacidad) {
        Map<String, Object> body = new HashMap<>();
        body.put("capacidad", capacidad);
        body.put("numero", 1 + (int) (Math.random() * 900000));
        body.put("ubicacion", "Salon");
        return postAndGetId("/api/mesas", body, "mesaId");
    }

    private Long crearTurno(String nombre) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("orden", 1 + (int) (Math.random() * 900));
        return postAndGetId("/api/turnos", body, "turnoId");
    }

    private Long crearReserva(Long clienteId, Long mesaId, Long turnoId, int cantidad, String fecha) {
        ResponseEntity<Map> respuesta = restTemplate.postForEntity("/api/reservas",
                reserva(clienteId, mesaId, turnoId, cantidad, fecha, null), Map.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return asLong(respuesta.getBody(), "reservaId");
    }

    private ResponseEntity<Map> patchEstado(Long id, String estado) {
        Map<String, Object> body = new HashMap<>();
        body.put("estado", estado);
        return restTemplate.exchange("/api/reservas/" + id + "/estado", HttpMethod.PATCH,
                new HttpEntity<>(body), Map.class);
    }

    private List<?> getList(String url) {
        ResponseEntity<List> respuesta = restTemplate.getForEntity(url, List.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        return respuesta.getBody();
    }

    private Long postAndGetId(String url, Map<String, Object> body, String idField) {
        ResponseEntity<Map> response = restTemplate.postForEntity(url, body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return asLong(response.getBody(), idField);
    }

    private Map<String, Object> reserva(Long clienteId, Long mesaId, Long turnoId, int cantidad,
            String fecha, String observacion) {
        Map<String, Object> body = new HashMap<>();
        body.put("clienteId", clienteId);
        body.put("mesaId", mesaId);
        body.put("turnoId", turnoId);
        body.put("cantidadPersonas", cantidad);
        body.put("fechaReserva", fecha);
        body.put("observacion", observacion);
        return body;
    }

    private long asLong(Map<?, ?> body, String field) {
        return ((Number) body.get(field)).longValue();
    }

    private boolean listadoContainsId(List<?> items, Long id) {
        return items.stream()
                .map(item -> (Map<?, ?>) item)
                .anyMatch(item -> ((Number) item.get("reservaId")).longValue() == id);
    }

    private String suffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
