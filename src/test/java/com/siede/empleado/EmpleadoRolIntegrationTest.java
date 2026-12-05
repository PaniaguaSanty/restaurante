package com.siede.empleado;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.siede.AbstractIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@AutoConfigureTestRestTemplate
class EmpleadoRolIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void altaListadoYBusquedaPorId() {
        String dni = uniqueDni();
        Long empleadoId = postAndGetId("/api/empleados", empleado(dni, "Juan Perez"), "empleadoId");

        ResponseEntity<Map> detalle = restTemplate.getForEntity("/api/empleados/" + empleadoId, Map.class);
        assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(detalle.getBody().get("dni")).isEqualTo(dni);
        assertThat(detalle.getBody().get("estado")).isEqualTo("ACTIVO");
        assertThat(detalle.getBody().get("roles")).isInstanceOf(List.class);

        ResponseEntity<List> listado = restTemplate.getForEntity("/api/empleados", List.class);
        assertThat(listado.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listContains(listado.getBody(), "dni", dni)).isTrue();
    }

    @Test
    void dniDuplicadoDevuelveConflicto() {
        String dni = uniqueDni();
        postAndGetId("/api/empleados", empleado(dni, "Empleado Uno"), "empleadoId");

        ResponseEntity<Map> duplicado = restTemplate.postForEntity("/api/empleados",
                empleado(dni, "Empleado Dos"), Map.class);
        assertThat(duplicado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void altaRolYNombreDuplicadoIgnorandoMayusculas() {
        String nombre = uniqueNombreRol();
        postAndGetId("/api/roles", rol(nombre, "Rol de prueba"), "rolId");

        ResponseEntity<Map> duplicado = restTemplate.postForEntity("/api/roles",
                rol(nombre.toLowerCase(), "Rol de prueba"), Map.class);
        assertThat(duplicado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void rolesInicialesDisponibles() {
        ResponseEntity<List> respuesta = restTemplate.getForEntity("/api/roles", List.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);

        List<?> roles = respuesta.getBody();
        List<String> nombres = roles.stream()
                .map(item -> (String) ((Map<?, ?>) item).get("nombre"))
                .toList();
        assertThat(nombres).contains("ADMIN", "MOZO", "COCINERO", "CAJA");
    }

    @Test
    void asignarRolYConsultarEmpleadoConRoles() {
        Long empleadoId = createEmpleado();
        Long rolId = createRol();

        ResponseEntity<Map> asignado = restTemplate.postForEntity(
                "/api/empleados/" + empleadoId + "/roles/" + rolId, Map.of(), Map.class);
        assertThat(asignado.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        List<?> roles = (List<?>) asignado.getBody().get("roles");
        assertThat(roles).hasSize(1);
        assertThat(((Number) ((Map<?, ?>) roles.get(0)).get("rolId")).longValue()).isEqualTo(rolId);

        ResponseEntity<Map> detalle = restTemplate.getForEntity("/api/empleados/" + empleadoId, Map.class);
        assertThat(detalle.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) detalle.getBody().get("roles")).hasSize(1);
    }

    @Test
    void quitarAsignacionDeRol() {
        Long empleadoId = createEmpleado();
        Long rolId = createRol();
        restTemplate.postForEntity("/api/empleados/" + empleadoId + "/roles/" + rolId, Map.of(), Map.class);

        ResponseEntity<Void> eliminado = restTemplate.exchange(
                "/api/empleados/" + empleadoId + "/roles/" + rolId, HttpMethod.DELETE, null, Void.class);
        assertThat(eliminado.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<Map> detalle = restTemplate.getForEntity("/api/empleados/" + empleadoId, Map.class);
        assertThat((List<?>) detalle.getBody().get("roles")).isEmpty();
    }

    @Test
    void referenciasInexistentesDevuelvenNoEncontrado() {
        Long rolId = createRol();
        ResponseEntity<Map> empleadoInexistente = restTemplate.postForEntity(
                "/api/empleados/999999999/roles/" + rolId, Map.of(), Map.class);
        assertThat(empleadoInexistente.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        Long empleadoId = createEmpleado();
        ResponseEntity<Map> rolInexistente = restTemplate.postForEntity(
                "/api/empleados/" + empleadoId + "/roles/999999999", Map.of(), Map.class);
        assertThat(rolInexistente.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ResponseEntity<Map> empleadoNoEncontrado = restTemplate.getForEntity(
                "/api/empleados/999999999", Map.class);
        assertThat(empleadoNoEncontrado.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void asignacionDuplicadaDevuelveConflicto() {
        Long empleadoId = createEmpleado();
        Long rolId = createRol();
        String url = "/api/empleados/" + empleadoId + "/roles/" + rolId;

        ResponseEntity<Map> primera = restTemplate.postForEntity(url, Map.of(), Map.class);
        assertThat(primera.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<Map> duplicada = restTemplate.postForEntity(url, Map.of(), Map.class);
        assertThat(duplicada.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void borrarRolAsignadoDevuelveConflicto() {
        Long empleadoId = createEmpleado();
        Long rolId = createRol();
        restTemplate.postForEntity("/api/empleados/" + empleadoId + "/roles/" + rolId, Map.of(), Map.class);

        ResponseEntity<Void> eliminado = restTemplate.exchange(
                "/api/roles/" + rolId, HttpMethod.DELETE, null, Void.class);
        assertThat(eliminado.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void eliminarEmpleadoBorraAsignacionesSinBorrarRol() {
        Long empleadoId = createEmpleado();
        Long rolId = createRol();
        restTemplate.postForEntity("/api/empleados/" + empleadoId + "/roles/" + rolId, Map.of(), Map.class);

        ResponseEntity<Void> eliminado = restTemplate.exchange(
                "/api/empleados/" + empleadoId, HttpMethod.DELETE, null, Void.class);
        assertThat(eliminado.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<Map> empleado = restTemplate.getForEntity("/api/empleados/" + empleadoId, Map.class);
        assertThat(empleado.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ResponseEntity<Map> rol = restTemplate.getForEntity("/api/roles/" + rolId, Map.class);
        assertThat(rol.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private Long createEmpleado() {
        return postAndGetId("/api/empleados",
                empleado(uniqueDni(), "Empleado " + suffix()), "empleadoId");
    }

    private Long createRol() {
        return postAndGetId("/api/roles",
                rol(uniqueNombreRol(), "Rol de prueba"), "rolId");
    }

    private Long postAndGetId(String url, Map<String, Object> body, String idField) {
        ResponseEntity<Map> response = restTemplate.postForEntity(url, body, Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return ((Number) response.getBody().get(idField)).longValue();
    }

    private Map<String, Object> empleado(String dni, String nombreCompleto) {
        Map<String, Object> body = new HashMap<>();
        body.put("dni", dni);
        body.put("nombreCompleto", nombreCompleto);
        body.put("fechaIngreso", "2026-01-15");
        body.put("estado", "ACTIVO");
        return body;
    }

    private Map<String, Object> rol(String nombre, String descripcion) {
        Map<String, Object> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("descripcion", descripcion);
        return body;
    }

    private boolean listContains(List<?> items, String field, Object value) {
        return items.stream()
                .map(item -> (Map<?, ?>) item)
                .anyMatch(item -> value.equals(item.get(field)));
    }

    private String uniqueDni() {
        return "DNI-" + suffix();
    }

    private String uniqueNombreRol() {
        return "ROL-" + suffix();
    }

    private String suffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
