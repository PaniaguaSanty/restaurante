package com.siede.comanda;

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
class ComandaIntegrationTest extends PedidoComandaTestSupport {

    @Test
    void crearComandaConItems() {
        Long mesaId = crearMesa();
        Long productoId = crearProducto(true, new BigDecimal("1500.00"));
        Long mozoId = crearMozo();
        Long pedidoId = crearPedido(mesaId);

        Map<String, Object> body = new HashMap<>();
        body.put("empleadoId", mozoId);
        body.put("nota", "Sin cebolla");
        body.put("items", List.of(item(productoId, 2)));

        ResponseEntity<Map> creada = restTemplate.postForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", body, Map.class);

        assertThat(creada.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(creada.getBody().get("comandaId")).isNotNull();
        assertThat(((Number) creada.getBody().get("pedidoId")).longValue()).isEqualTo(pedidoId);
        assertThat(((Number) creada.getBody().get("empleadoId")).longValue()).isEqualTo(mozoId);
        assertThat(creada.getBody().get("nota")).isEqualTo("Sin cebolla");
        assertThat(((Number) creada.getBody().get("prioridad")).intValue()).isZero();
        assertThat((List<?>) creada.getBody().get("items")).hasSize(1);
        assertThat(((Number) creada.getBody().get("total")).doubleValue()).isEqualTo(3000.00);

        Map<?, ?> itemCreado = (Map<?, ?>) ((List<?>) creada.getBody().get("items")).get(0);
        assertThat(((Number) itemCreado.get("precioUnitario")).doubleValue()).isEqualTo(1500.00);
        assertThat(((Number) itemCreado.get("subtotal")).doubleValue()).isEqualTo(3000.00);
    }

    @Test
    void crearComandaValidaItemsPedidoYMozo() {
        Long mesaId = crearMesa();
        Long productoId = crearProducto(true);
        Long pedidoId = crearPedido(mesaId);

        Map<String, Object> sinItems = new HashMap<>();
        sinItems.put("empleadoId", crearMozo());
        sinItems.put("items", List.of());
        ResponseEntity<Map> vacia = restTemplate.postForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", sinItems, Map.class);
        assertThat(vacia.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        Map<String, Object> mozoInexistente = new HashMap<>();
        mozoInexistente.put("empleadoId", 999999999L);
        mozoInexistente.put("items", List.of(item(productoId, 1)));
        ResponseEntity<Map> sinMozo = restTemplate.postForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", mozoInexistente, Map.class);
        assertThat(sinMozo.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        Long mozoInactivoId = crearEmpleadoInactivoConRolMozo();
        Map<String, Object> mozoInactivo = new HashMap<>();
        mozoInactivo.put("empleadoId", mozoInactivoId);
        mozoInactivo.put("items", List.of(item(productoId, 1)));
        ResponseEntity<Map> inactivo = restTemplate.postForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", mozoInactivo, Map.class);
        assertThat(inactivo.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);

        Long empleadoSinRolId = crearEmpleado("ACTIVO");
        Map<String, Object> empleadoSinRol = new HashMap<>();
        empleadoSinRol.put("empleadoId", empleadoSinRolId);
        empleadoSinRol.put("items", List.of(item(productoId, 1)));
        ResponseEntity<Map> sinRol = restTemplate.postForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", empleadoSinRol, Map.class);
        assertThat(sinRol.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);

        cambiarEstado(pedidoId, "CERRADO");
        Map<String, Object> pedidoCerrado = new HashMap<>();
        pedidoCerrado.put("empleadoId", crearMozo());
        pedidoCerrado.put("items", List.of(item(productoId, 1)));
        ResponseEntity<Map> cerrado = restTemplate.postForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", pedidoCerrado, Map.class);
        assertThat(cerrado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void crearComandaValidaProducto() {
        Long mesaId = crearMesa();
        Long mozoId = crearMozo();
        Long pedidoId = crearPedido(mesaId);
        Long productoNoDisponible = crearProducto(false);

        Map<String, Object> noDisponible = new HashMap<>();
        noDisponible.put("empleadoId", mozoId);
        noDisponible.put("items", List.of(item(productoNoDisponible, 1)));
        ResponseEntity<Map> respuestaNoDisponible = restTemplate.postForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", noDisponible, Map.class);
        assertThat(respuestaNoDisponible.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);

        Map<String, Object> inexistente = new HashMap<>();
        inexistente.put("empleadoId", mozoId);
        inexistente.put("items", List.of(item(999999999L, 1)));
        ResponseEntity<Map> respuestaInexistente = restTemplate.postForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", inexistente, Map.class);
        assertThat(respuestaInexistente.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void noPermiteProductoDuplicadoEnComanda() {
        Long mesaId = crearMesa();
        Long productoId = crearProducto(true);
        Long mozoId = crearMozo();
        Long pedidoId = crearPedido(mesaId);

        Map<String, Object> body = new HashMap<>();
        body.put("empleadoId", mozoId);
        body.put("items", List.of(item(productoId, 1), item(productoId, 2)));
        ResponseEntity<Map> duplicado = restTemplate.postForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", body, Map.class);
        assertThat(duplicado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        Long comandaId = crearComanda(pedidoId, mozoId, productoId, 1);
        ResponseEntity<Map> agregarDuplicado = restTemplate.postForEntity(
                "/api/comandas/" + comandaId + "/items", item(productoId, 1), Map.class);
        assertThat(agregarDuplicado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void gestionarItemsDeComanda() {
        Long mesaId = crearMesa();
        Long producto1Id = crearProducto(true, new BigDecimal("1000.00"));
        Long producto2Id = crearProducto(true, new BigDecimal("2000.00"));
        Long mozoId = crearMozo();
        Long pedidoId = crearPedido(mesaId);
        Long comandaId = crearComanda(pedidoId, mozoId, producto1Id, 1);

        ResponseEntity<Map> agregado = restTemplate.postForEntity(
                "/api/comandas/" + comandaId + "/items", item(producto2Id, 3), Map.class);
        assertThat(agregado.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat((List<?>) agregado.getBody().get("items")).hasSize(2);
        assertThat(((Number) agregado.getBody().get("total")).doubleValue()).isEqualTo(7000.00);

        ResponseEntity<Map> actualizado = restTemplate.exchange(
                "/api/comandas/" + comandaId + "/items/" + producto1Id,
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("cantidad", 2)),
                Map.class);
        assertThat(actualizado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(((Number) actualizado.getBody().get("total")).doubleValue()).isEqualTo(8000.00);

        ResponseEntity<Void> eliminado = restTemplate.exchange(
                "/api/comandas/" + comandaId + "/items/" + producto2Id,
                HttpMethod.DELETE,
                null,
                Void.class);
        assertThat(eliminado.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<Map> detalle = restTemplate.getForEntity(
                "/api/comandas/" + comandaId, Map.class);
        assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) detalle.getBody().get("items")).hasSize(1);
        assertThat(((Number) detalle.getBody().get("total")).doubleValue()).isEqualTo(2000.00);

        ResponseEntity<Void> ultimoItem = restTemplate.exchange(
                "/api/comandas/" + comandaId + "/items/" + producto1Id,
                HttpMethod.DELETE,
                null,
                Void.class);
        assertThat(ultimoItem.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void listarComandasPorPedidoYEmpleado() {
        Long mesaId = crearMesa();
        Long productoId = crearProducto(true);
        Long mozo1Id = crearMozo();
        Long mozo2Id = crearMozo();
        Long pedidoId = crearPedido(mesaId);
        Long comanda1Id = crearComanda(pedidoId, mozo1Id, productoId, 1);
        crearComanda(pedidoId, mozo2Id, productoId, 2);

        ResponseEntity<List> porPedido = restTemplate.getForEntity(
                "/api/pedidos/" + pedidoId + "/comandas", List.class);
        assertThat(porPedido.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(porPedido.getBody()).hasSize(2);

        ResponseEntity<List> porEmpleado = restTemplate.getForEntity(
                "/api/comandas?empleadoId=" + mozo1Id, List.class);
        assertThat(porEmpleado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(porEmpleado.getBody()).hasSize(1);
        assertThat(listContainsComanda(porEmpleado.getBody(), comanda1Id)).isTrue();

        ResponseEntity<Map> detalle = restTemplate.getForEntity(
                "/api/comandas/" + comanda1Id, Map.class);
        assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) detalle.getBody().get("items")).hasSize(1);
    }

    @Test
    void actualizarComandaSoloConPedidoAbierto() {
        Long mesaId = crearMesa();
        Long productoId = crearProducto(true);
        Long mozoId = crearMozo();
        Long pedidoId = crearPedido(mesaId);
        Long comandaId = crearComanda(pedidoId, mozoId, productoId, 1);

        Map<String, Object> body = new HashMap<>();
        body.put("nota", "Mesa cuatro");
        body.put("prioridad", 2);
        ResponseEntity<Map> actualizada = restTemplate.exchange(
                "/api/comandas/" + comandaId, HttpMethod.PUT, new HttpEntity<>(body), Map.class);
        assertThat(actualizada.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(actualizada.getBody().get("nota")).isEqualTo("Mesa cuatro");
        assertThat(((Number) actualizada.getBody().get("prioridad")).intValue()).isEqualTo(2);

        cambiarEstado(pedidoId, "CERRADO");

        ResponseEntity<Map> update = restTemplate.exchange(
                "/api/comandas/" + comandaId, HttpMethod.PUT, new HttpEntity<>(body), Map.class);
        assertThat(update.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Void> delete = restTemplate.exchange(
                "/api/comandas/" + comandaId, HttpMethod.DELETE, null, Void.class);
        assertThat(delete.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Map> addItem = restTemplate.postForEntity(
                "/api/comandas/" + comandaId + "/items", item(productoId, 1), Map.class);
        assertThat(addItem.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Map> updateItem = restTemplate.exchange(
                "/api/comandas/" + comandaId + "/items/" + productoId,
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("cantidad", 2)),
                Map.class);
        assertThat(updateItem.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Void> deleteItem = restTemplate.exchange(
                "/api/comandas/" + comandaId + "/items/" + productoId,
                HttpMethod.DELETE,
                null,
                Void.class);
        assertThat(deleteItem.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void eliminarComandaAbierta() {
        Long mesaId = crearMesa();
        Long productoId = crearProducto(true);
        Long mozoId = crearMozo();
        Long pedidoId = crearPedido(mesaId);
        Long comandaId = crearComanda(pedidoId, mozoId, productoId, 1);

        ResponseEntity<Void> eliminada = restTemplate.exchange(
                "/api/comandas/" + comandaId, HttpMethod.DELETE, null, Void.class);
        assertThat(eliminada.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<Map> detalle = restTemplate.getForEntity(
                "/api/comandas/" + comandaId, Map.class);
        assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void integridadReferencialConProductoYEmpleado() {
        Long mesaId = crearMesa();
        Long productoId = crearProducto(true);
        Long mozoId = crearMozo();
        Long pedidoId = crearPedido(mesaId);
        crearComanda(pedidoId, mozoId, productoId, 1);

        ResponseEntity<Void> productoEliminado = restTemplate.exchange(
                "/api/productos/" + productoId, HttpMethod.DELETE, null, Void.class);
        assertThat(productoEliminado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Void> empleadoEliminado = restTemplate.exchange(
                "/api/empleados/" + mozoId, HttpMethod.DELETE, null, Void.class);
        assertThat(empleadoEliminado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    private ResponseEntity<Map> cambiarEstado(Long pedidoId, String estado) {
        return restTemplate.exchange(
                "/api/pedidos/" + pedidoId + "/estado",
                HttpMethod.PATCH,
                new HttpEntity<>(Map.of("estado", estado)),
                Map.class);
    }

    private boolean listContainsComanda(List<?> items, Long comandaId) {
        return items.stream()
                .map(item -> (Map<?, ?>) item)
                .anyMatch(item -> comandaId.equals(((Number) item.get("comandaId")).longValue()));
    }
}
