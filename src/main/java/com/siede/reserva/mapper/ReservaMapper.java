package com.siede.reserva.mapper;

import java.time.LocalDate;

import com.siede.cliente.entity.Cliente;
import com.siede.mesa.entity.Mesa;
import com.siede.reserva.dto.ReservaCreateRequestDTO;
import com.siede.reserva.dto.ReservaResponseDTO;
import com.siede.reserva.dto.ReservaUpdateRequestDTO;
import com.siede.reserva.entity.Reserva;
import com.siede.turno.entity.Turno;

import org.springframework.stereotype.Component;

@Component
public class ReservaMapper {

    public Reserva toEntity(ReservaCreateRequestDTO dto, Cliente cliente, Mesa mesa, Turno turno,
            LocalDate fechaCreacion) {
        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setMesa(mesa);
        reserva.setTurno(turno);
        reserva.setCantidadPersonas(dto.cantidadPersonas());
        reserva.setFechaReserva(dto.fechaReserva());
        reserva.setObservacion(dto.observacion());
        reserva.setFechaCreacion(fechaCreacion);
        return reserva;
    }

    public void updateEntity(ReservaUpdateRequestDTO dto, Reserva reserva, Mesa mesa, Turno turno) {
        reserva.setMesa(mesa);
        reserva.setTurno(turno);
        reserva.setCantidadPersonas(dto.cantidadPersonas());
        reserva.setFechaReserva(dto.fechaReserva());
        reserva.setObservacion(dto.observacion());
    }

    public ReservaResponseDTO toResponse(Reserva reserva) {
        return new ReservaResponseDTO(
                reserva.getId(),
                reserva.getEstado(),
                reserva.getCantidadPersonas(),
                reserva.getCliente().getId(),
                reserva.getMesa().getId(),
                reserva.getTurno().getId(),
                reserva.getTurno().getNombre(),
                reserva.getFechaCreacion(),
                reserva.getFechaReserva(),
                reserva.getObservacion());
    }
}
