package com.siede.pedido;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.siede.PedidoComandaTestSupport;

import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@AutoConfigureTestRestTemplate
class PedidoIntegrationTest extends PedidoComandaTestSupport {

    @Test
    void crearPedidoConMesaYClienteOpcional() {
        Long mesaId = crearMesa();
        Long clienteId = crearCliente();

        Map<String, Object> body = new HashMap<>();
        body.put("mesaId", mesaId);
        body.put("clienteId", clienteId);
        ResponseEntity<Map> creado = restTemplate.postForEntity("/api/pedidos", body, Map.class);

        assertThat(creado.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(creado.getBody().get("estado")).isEqualTo("ABIERTO");
        assertThat(((Number) creado.getBody().get("mesaId")).longValue()).isEqualTo(mesaId);
        assertThat(((Number) creado.getBody().get("clienteId")).longValue()).isEqualTo(clienteId);
        assertThat(creado.getBody().get("horaInicio")).isNotNull();
        assertThat(creado.getBody().get("fechaCreacion")).isNotNull();
        assertThat(((Number) creado.getBody().get("total")).doubleValue()).isZero();

        Long pedidoSinClienteId = crearPedido(mesaId);
        ResponseEntity<Map> sinCliente = restTemplate.getForEntity(
                "/api/pedidos/" + pedidoSinClienteId, Map.class);
        assertThat(sinCliente.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(sinCliente.getBody().get("clienteId")).isNull();
    }

    @Test
    void crearPedidoConReferenciasInexistentes() {
        Map<String, Object> body = new HashMap<>();
        body.put("mesaId", 999999999L);

        ResponseEntity<Map> mesaInexistente = restTemplate.postForEntity("/api/pedidos", body, Map.class);
        assertThat(mesaInexistente.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        Long mesaId = crearMesa();
        body.put("mesaId", mesaId);
        body.put("clienteId", 999999999L);

        ResponseEntity<Map> clienteInexistente = restTemplate.postForEntity("/api/pedidos", body, Map.class);
        assertThat(clienteInexistente.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void listarPedidosConFiltros() {
        Long mesa1 = crearMesa();
        Long mesa2 = crearMesa();
        Long cliente = crearCliente();
        Long pedido1 = crearPedido(mesa1, cliente);
        Long pedido2 = crearPedido(mesa2);

        ResponseEntity<List> porMesa = restTemplate.getForEntity(
                "/api/pedidos?mesaId=" + mesa1, List.class);
        assertThat(porMesa.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listContainsPedido(porMesa.getBody(), pedido1)).isTrue();
        assertThat(listContainsPedido(porMesa.getBody(), pedido2)).isFalse();

        ResponseEntity<List> porCliente = restTemplate.getForEntity(
                "/api/pedidos?clienteId=" + cliente, List.class);
        assertThat(porCliente.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listContainsPedido(porCliente.getBody(), pedido1)).isTrue();
        assertThat(listContainsPedido(porCliente.getBody(), pedido2)).isFalse();

        ResponseEntity<List> abiertos = restTemplate.getForEntity(
                "/api/pedidos?estado=ABIERTO", List.class);
        assertThat(abiertos.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listContainsPedido(abiertos.getBody(), pedido1)).isTrue();
        assertThat(listContainsPedido(abiertos.getBody(), pedido2)).isTrue();
    }

    @Test
    void actualizarPedidoAbiertoYRechazarCerrado() {
        Long mesa1 = crearMesa();
        Long mesa2 = crearMesa();
        Long cliente1 = crearCliente();
        Long cliente2 = crearCliente();
        Long pedidoId = crearPedido(mesa1, cliente1);

        Map<String, Object> body = new HashMap<>();
        body.put("mesaId", mesa2);
        body.put("clienteId", cliente2);
        ResponseEntity<Map> actualizado = restTemplate.exchange(
                "/api/pedidos/" + pedidoId, HttpMethod.PUT, new HttpEntity<>(body), Map.class);

        assertThat(actualizado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(((Number) actualizado.getBody().get("mesaId")).longValue()).isEqualTo(mesa2);
        assertThat(((Number) actualizado.getBody().get("clienteId")).longValue()).isEqualTo(cliente2);

        cambiarEstado(pedidoId, "CERRADO");
        ResponseEntity<Map> rechazado = restTemplate.exchange(
                "/api/pedidos/" + pedidoId, HttpMethod.PUT, new HttpEntity<>(body), Map.class);
        assertThat(rechazado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void cambiarEstadoPedido() {
        Long mesaId = crearMesa();
        Long pedidoId = crearPedido(mesaId);

        ResponseEntity<Map> cerrado = cambiarEstado(pedidoId, "CERRADO");
        assertThat(cerrado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(cerrado.getBody().get("estado")).isEqualTo("CERRADO");
        assertThat(cerrado.getBody().get("horaFin")).isNotNull();

        ResponseEntity<Map> reabrir = cambiarEstado(pedidoId, "ABIERTO");
        assertThat(reabrir.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        Long pedido2Id = crearPedido(mesaId);
        ResponseEntity<Map> cancelado = cambiarEstado(pedido2Id, "CANCELADO");
        assertThat(cancelado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(cancelado.getBody().get("horaFin")).isNotNull();

        ResponseEntity<Map> cancelarDeNuevo = cambiarEstado(pedido2Id, "CANCELADO");
        assertThat(cancelarDeNuevo.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void detallePedidoIncluyeComandasYTotal() {
        Long mesaId = crearMesa();
        Long productoId = crearProducto(true, new BigDecimal("1500.00"));
        Long mozoId = crearMozo();
        Long pedidoId = crearPedido(mesaId);
        crearComanda(pedidoId, mozoId, productoId, 2);

        ResponseEntity<Map> detalle = restTemplate.getForEntity(
                "/api/pedidos/" + pedidoId, Map.class);

        assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) detalle.getBody().get("comandas")).hasSize(1);
        assertThat(((Number) detalle.getBody().get("total")).doubleValue()).isEqualTo(3000.00);
    }

    @Test
    void noSePuedeEliminarMesaNiClienteConPedido() {
        Long mesaId = crearMesa();
        Long clienteId = crearCliente();
        crearPedido(mesaId, clienteId);

        ResponseEntity<Void> mesaEliminada = restTemplate.exchange(
                "/api/mesas/" + mesaId, HttpMethod.DELETE, null, Void.class);
        assertThat(mesaEliminada.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Void> clienteEliminado = restTemplate.exchange(
                "/api/clientes/" + clienteId, HttpMethod.DELETE, null, Void.class);
        assertThat(clienteEliminado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void pedidoInexistenteDevuelveNoEncontrado() {
        ResponseEntity<Map> respuesta = restTemplate.getForEntity(
                "/api/pedidos/999999999", Map.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private ResponseEntity<Map> cambiarEstado(Long pedidoId, String estado) {
        return restTemplate.exchange(
                "/api/pedidos/" + pedidoId + "/estado",
                HttpMethod.PATCH,
                new HttpEntity<>(Map.of("estado", estado)),
                Map.class);
    }

    private boolean listContainsPedido(List<?> items, Long pedidoId) {
        return items.stream()
                .map(item -> (Map<?, ?>) item)
                .anyMatch(item -> pedidoId.equals(((Number) item.get("pedidoId")).longValue()));
    }
}
