package com.siede;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public abstract class PedidoComandaTestSupport extends AbstractIntegrationTest {

    @Autowired
    protected TestRestTemplate restTemplate;

    protected Long crearCategoria() {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", "Categoria-" + suffix());
        body.put("descripcion", "Categoria de prueba");
        return postAndGetId("/api/categorias", body, "categoriaId");
    }

    protected Long crearInventario() {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", "Inventario-" + suffix());
        body.put("descripcion", "Inventario de prueba");
        body.put("ubicacion", "Sector prueba");
        return postAndGetId("/api/inventarios", body, "inventarioId");
    }

    protected Long crearProducto(boolean disponible) {
        return crearProducto(disponible, new BigDecimal("1500.00"));
    }

    protected Long crearProducto(boolean disponible, BigDecimal precio) {
        Long categoriaId = crearCategoria();
        Long inventarioId = crearInventario();
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", "Producto-" + suffix());
        body.put("disponible", disponible);
        body.put("precio", precio);
        body.put("categoriaId", categoriaId);
        body.put("inventarioId", inventarioId);
        return postAndGetId("/api/productos", body, "productoId");
    }

    protected Long crearMesa() {
        Map<String, Object> body = new HashMap<>();
        body.put("capacidad", 4);
        body.put("numero", 1);
        body.put("ubicacion", "Prueba");
        return postAndGetId("/api/mesas", body, "mesaId");
    }

    protected Long crearCliente() {
        String suffix = suffix();
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", "Cliente-" + suffix);
        body.put("email", "cliente-" + suffix + "@test.com");
        return postAndGetId("/api/clientes", body, "clienteId");
    }

    protected Long crearEmpleado(String estado) {
        String suffix = suffix();
        Map<String, Object> body = new HashMap<>();
        body.put("dni", "DNI-" + suffix);
        body.put("nombreCompleto", "Empleado " + suffix);
        body.put("fechaIngreso", "2026-01-15");
        body.put("estado", estado);
        return postAndGetId("/api/empleados", body, "empleadoId");
    }

    protected Long crearMozo() {
        Long empleadoId = crearEmpleado("ACTIVO");
        asignarRolMozo(empleadoId);
        return empleadoId;
    }

    protected Long crearEmpleadoInactivoConRolMozo() {
        Long empleadoId = crearEmpleado("INACTIVO");
        asignarRolMozo(empleadoId);
        return empleadoId;
    }

    protected void asignarRolMozo(Long empleadoId) {
        Long rolId = getMozoRolId();
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/empleados/" + empleadoId + "/roles/" + rolId, Map.of(), Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    protected Long getMozoRolId() {
        ResponseEntity<List> response = restTemplate.getForEntity("/api/roles", List.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        for (Object item : response.getBody()) {
            Map<?, ?> rol = (Map<?, ?>) item;
            if ("MOZO".equals(rol.get("nombre"))) {
                return ((Number) rol.get("rolId")).longValue();
            }
        }
        throw new IllegalStateException("No se encontro el rol MOZO");
    }

    protected Long crearPedido(Long mesaId) {
        return crearPedido(mesaId, null);
    }

    protected Long crearPedido(Long mesaId, Long clienteId) {
        Map<String, Object> body = new HashMap<>();
        body.put("mesaId", mesaId);
        if (clienteId != null) {
            body.put("clienteId", clienteId);
        }
        return postAndGetId("/api/pedidos", body, "pedidoId");
    }

    protected Long crearComanda(Long pedidoId, Long empleadoId, Long productoId, int cantidad) {
        return crearComanda(pedidoId, empleadoId, List.of(item(productoId, cantidad)));
    }

    protected Long crearComanda(Long pedidoId, Long empleadoId, List<Map<String, Object>> items) {
        Map<String, Object> body = new HashMap<>();
        body.put("empleadoId", empleadoId);
        body.put("items", items);
        return postAndGetId("/api/pedidos/" + pedidoId + "/comandas", body, "comandaId");
    }

    protected Map<String, Object> item(Long productoId, int cantidad) {
        Map<String, Object> item = new HashMap<>();
        item.put("productoId", productoId);
        item.put("cantidad", cantidad);
        return item;
    }

    protected Long postAndGetId(String url, Map<String, Object> body, String idField) {
        ResponseEntity<Map> response = restTemplate.postForEntity(url, body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return ((Number) response.getBody().get(idField)).longValue();
    }

    protected String suffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
