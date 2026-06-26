package com.prode.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prode.common.enums.EstadoFecha;
import com.prode.common.enums.EstadoPartido;
import com.prode.common.exception.BadRequestException;
import com.prode.common.exception.ConflictException;
import com.prode.common.exception.NotFoundException;
import com.prode.dto.fecha.FechaRequest;
import com.prode.dto.fecha.FechaResponse;
import com.prode.mapper.FechaMapper;
import com.prode.model.Fecha;
import com.prode.model.Partido;
import com.prode.repository.FechaRepository;
import com.prode.repository.PartidoRepository;
import com.prode.service.interfaces.IFechaService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FechaServiceImpl implements IFechaService {

    private final FechaRepository fechaRepository;
    private final PartidoRepository partidoRepository;

    @Override
    public FechaResponse crear(FechaRequest dto) {
        String nombre = dto.getNombre().trim();
        if (fechaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe una fecha con el nombre '" + nombre + "'");
        }
        Fecha fecha = Fecha.builder()
                .nombre(nombre)
                .estado(EstadoFecha.PROGRAMADA)
                .build();
        Fecha guardada = fechaRepository.save(fecha);
        return FechaMapper.toResponse(guardada, 0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FechaResponse> listar(String estado) {
        List<Fecha> fechas = (estado == null || estado.isBlank())
                ? fechaRepository.findAllByOrderByIdAsc()
                : fechaRepository.findByEstadoOrderByIdAsc(parsearEstado(estado));
        return fechas.stream()
                .map(f -> FechaMapper.toResponse(f, partidoRepository.findByFechaId(f.getId()).size()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FechaResponse obtenerPorId(Long id) {
        Fecha fecha = buscarEntidad(id);
        return FechaMapper.toResponse(fecha, partidoRepository.findByFechaId(id).size());
    }

    @Override
    public FechaResponse actualizar(Long id, FechaRequest dto) {
        Fecha fecha = buscarEntidad(id);
        validarEditable(fecha);

        String nombre = dto.getNombre().trim();
        if (!nombre.equalsIgnoreCase(fecha.getNombre()) && fechaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe una fecha con el nombre '" + nombre + "'");
        }
        fecha.setNombre(nombre);
        Fecha guardada = fechaRepository.save(fecha);
        return FechaMapper.toResponse(guardada, 0);
    }

    @Override
    public void eliminar(Long id) {
        Fecha fecha = buscarEntidad(id);
        validarEditable(fecha);
        fechaRepository.delete(fecha);
    }

    @Override
    public void recalcularEstado(Long fechaId) {
        Fecha fecha = buscarEntidad(fechaId);
        List<Partido> partidos = partidoRepository.findByFechaId(fechaId);
        EstadoFecha nuevoEstado = calcularEstado(partidos);
        if (fecha.getEstado() != nuevoEstado) {
            fecha.setEstado(nuevoEstado);
            fechaRepository.save(fecha);
        }
    }

    // Estado de la jornada segun sus partidos: todos por jugarse o sin partidos
    // = Programada; todos finalizados = Finalizada; cualquier mezcla = En juego.
    private EstadoFecha calcularEstado(List<Partido> partidos) {
        if (partidos.isEmpty()) {
            return EstadoFecha.PROGRAMADA;
        }
        boolean todosFinalizados = partidos.stream()
                .allMatch(p -> p.getEstado() == EstadoPartido.FINALIZADO);
        if (todosFinalizados) {
            return EstadoFecha.FINALIZADA;
        }
        boolean todosPorJugarse = partidos.stream()
                .allMatch(p -> p.getEstado() == EstadoPartido.POR_JUGARSE);
        if (todosPorJugarse) {
            return EstadoFecha.PROGRAMADA;
        }
        return EstadoFecha.EN_JUEGO;
    }

    private void validarEditable(Fecha fecha) {
        if (fecha.getEstado() != EstadoFecha.PROGRAMADA) {
            throw new ConflictException("Solo se puede modificar o eliminar una fecha en estado PROGRAMADA");
        }
        if (partidoRepository.existsByFechaId(fecha.getId())) {
            throw new ConflictException("No se puede modificar o eliminar una fecha que tiene partidos asociados");
        }
    }

    private EstadoFecha parsearEstado(String estado) {
        try {
            return EstadoFecha.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Estado de fecha inválido: " + estado);
        }
    }

    private Fecha buscarEntidad(Long id) {
        return fechaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Fecha no encontrada con id " + id));
    }
}
