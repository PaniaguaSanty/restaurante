package com.siede.comanda.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.siede.comanda.dto.ComandaCreateRequestDTO;
import com.siede.comanda.dto.ComandaItemRequestDTO;
import com.siede.comanda.dto.ComandaItemUpdateRequestDTO;
import com.siede.comanda.dto.ComandaResponseDTO;
import com.siede.comanda.dto.ComandaUpdateRequestDTO;
import com.siede.comanda.entity.Comanda;
import com.siede.comanda.entity.ComandaProducto;
import com.siede.comanda.mapper.ComandaMapper;
import com.siede.comanda.repository.ComandaRepository;
import com.siede.empleado.entity.Empleado;
import com.siede.empleado.repository.EmpleadoRepository;
import com.siede.pedido.entity.Pedido;
import com.siede.pedido.enums.EstadoPedido;
import com.siede.pedido.repository.PedidoRepository;
import com.siede.producto.entity.Producto;
import com.siede.producto.repository.ProductoRepository;
import com.siede.shared.enums.Estado;
import com.siede.shared.exception.BusinessException;
import com.siede.shared.exception.ConflictException;
import com.siede.shared.exception.ResourceNotFoundException;
import com.siede.shared.exception.ValidationException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComandaService {

    private final ComandaRepository repository;
    private final PedidoRepository pedidoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final ProductoRepository productoRepository;
    private final ComandaMapper mapper;

    @Transactional
    public ComandaResponseDTO create(Long pedidoId, ComandaCreateRequestDTO dto) {
        if (dto.items() == null || dto.items().isEmpty()) {
            throw new ValidationException("La comanda debe tener al menos un producto");
        }
        Pedido pedido = getPedido(pedidoId);
        validarPedidoAbierto(pedido);
        Empleado mozo = getMozo(dto.empleadoId());
        validarProductosUnicos(dto.items());
        Comanda comanda = new Comanda();
        comanda.setPedido(pedido);
        comanda.setMozo(mozo);
        comanda.setNota(dto.nota());
        comanda.setPrioridad(dto.prioridad() != null ? dto.prioridad() : 0);
        for (ComandaItemRequestDTO item : dto.items()) {
            Producto producto = getProducto(item.productoId());
            ComandaProducto itemEntity = new ComandaProducto();
            itemEntity.setProducto(producto);
            itemEntity.setCantidad(item.cantidad());
            itemEntity.setPrecioUnitario(producto.getPrecio());
            comanda.addItem(itemEntity);
        }
        return mapper.toResponse(repository.save(comanda));
    }

    @Transactional(readOnly = true)
    public List<ComandaResponseDTO> findAll(Long empleadoId, Long pedidoId) {
        return repository.findWithFilters(empleadoId, pedidoId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ComandaResponseDTO> findByPedido(Long pedidoId) {
        getPedido(pedidoId);
        return repository.findByPedido_IdOrderByIdAsc(pedidoId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ComandaResponseDTO findById(Long id) {
        return mapper.toResponse(getById(id));
    }

    @Transactional
    public ComandaResponseDTO update(Long id, ComandaUpdateRequestDTO dto) {
        Comanda comanda = getById(id);
        validarPedidoAbierto(comanda.getPedido());
        comanda.setNota(dto.nota());
        if (dto.prioridad() != null) {
            comanda.setPrioridad(dto.prioridad());
        }
        return mapper.toResponse(repository.save(comanda));
    }

    @Transactional
    public void delete(Long id) {
        Comanda comanda = getById(id);
        validarPedidoAbierto(comanda.getPedido());
        repository.delete(comanda);
    }

    @Transactional
    public ComandaResponseDTO addItem(Long comandaId, ComandaItemRequestDTO dto) {
        Comanda comanda = getById(comandaId);
        validarPedidoAbierto(comanda.getPedido());
        boolean existe = comanda.getItems()
                .stream()
                .anyMatch(item -> item.getProducto().getId().equals(dto.productoId()));
        if (existe) {
            throw new ConflictException("La comanda ya contiene el producto con id " + dto.productoId());
        }
        Producto producto = getProducto(dto.productoId());
        ComandaProducto item = new ComandaProducto();
        item.setProducto(producto);
        item.setCantidad(dto.cantidad());
        item.setPrecioUnitario(producto.getPrecio());
        comanda.addItem(item);
        return mapper.toResponse(repository.save(comanda));
    }

    @Transactional
    public ComandaResponseDTO updateItem(Long comandaId, Long productoId, ComandaItemUpdateRequestDTO dto) {
        Comanda comanda = getById(comandaId);
        validarPedidoAbierto(comanda.getPedido());
        ComandaProducto item = getItem(comanda, productoId);
        item.setCantidad(dto.cantidad());
        return mapper.toResponse(repository.save(comanda));
    }

    @Transactional
    public void deleteItem(Long comandaId, Long productoId) {
        Comanda comanda = getById(comandaId);
        validarPedidoAbierto(comanda.getPedido());
        ComandaProducto item = getItem(comanda, productoId);
        if (comanda.getItems().size() <= 1) {
            throw new ConflictException("La comanda debe tener al menos un producto");
        }
        comanda.removeItem(item);
        repository.save(comanda);
    }

    private void validarProductosUnicos(List<ComandaItemRequestDTO> items) {
        Set<Long> productoIds = new HashSet<>();
        for (ComandaItemRequestDTO item : items) {
            if (!productoIds.add(item.productoId())) {
                throw new ConflictException("La comanda no puede repetir el mismo producto");
            }
        }
    }

    private ComandaProducto getItem(Comanda comanda, Long productoId) {
        return comanda.getItems()
                .stream()
                .filter(item -> item.getProducto().getId().equals(productoId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El producto con id " + productoId + " no pertenece a la comanda"));
    }

    private void validarPedidoAbierto(Pedido pedido) {
        if (pedido.getEstado() != EstadoPedido.ABIERTO) {
            throw new ConflictException("Solo se pueden modificar comandas de pedidos en estado ABIERTO");
        }
    }

    private Pedido getPedido(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido con id " + id + " no encontrado"));
    }

    private Empleado getMozo(Long id) {
        Empleado empleado = empleadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado con id " + id + " no encontrado"));
        boolean esMozo = empleado.getEmpleadoRoles()
                .stream()
                .anyMatch(empleadoRol -> "MOZO".equalsIgnoreCase(empleadoRol.getRol().getNombre()));
        if (empleado.getEstado() != Estado.ACTIVO || !esMozo) {
            throw new BusinessException("El empleado con id " + id + " no es un mozo activo");
        }
        return empleado;
    }

    private Producto getProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto con id " + id + " no encontrado"));
        if (!Boolean.TRUE.equals(producto.getDisponible())) {
            throw new BusinessException("El producto con id " + id + " no esta disponible");
        }
        return producto;
    }

    private Comanda getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda con id " + id + " no encontrada"));
    }
}
