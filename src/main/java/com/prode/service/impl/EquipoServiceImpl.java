package com.prode.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prode.common.exception.ConflictException;
import com.prode.common.exception.NotFoundException;
import com.prode.dto.equipo.EquipoRequest;
import com.prode.dto.equipo.EquipoResponse;
import com.prode.mapper.EquipoMapper;
import com.prode.model.Equipo;
import com.prode.repository.EquipoRepository;
import com.prode.repository.PartidoRepository;
import com.prode.service.interfaces.IEquipoService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class EquipoServiceImpl implements IEquipoService {

    private final EquipoRepository equipoRepository;
    private final PartidoRepository partidoRepository;

    @Override
    public EquipoResponse crear(EquipoRequest dto) {
        String nombre = dto.getNombre().trim();
        if (equipoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe un equipo con el nombre '" + nombre + "'");
        }
        Equipo guardado = equipoRepository.save(EquipoMapper.toEntity(dto));
        return EquipoMapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipoResponse> listar(String nombre) {
        List<Equipo> equipos = (nombre == null || nombre.isBlank())
                ? equipoRepository.findAllByOrderByNombreAsc()
                : equipoRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(nombre.trim());
        return equipos.stream()
                .map(EquipoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EquipoResponse obtenerPorId(Long id) {
        return EquipoMapper.toResponse(buscarEntidad(id));
    }

    @Override
    public EquipoResponse actualizar(Long id, EquipoRequest dto) {
        Equipo equipo = buscarEntidad(id);
        String nombre = dto.getNombre().trim();
        if (!nombre.equalsIgnoreCase(equipo.getNombre()) && equipoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe un equipo con el nombre '" + nombre + "'");
        }
        equipo.setNombre(nombre);
        return EquipoMapper.toResponse(equipoRepository.save(equipo));
    }

    @Override
    public void eliminar(Long id) {
        Equipo equipo = buscarEntidad(id);
        if (partidoRepository.existsByEquipoLocalIdOrEquipoVisitanteId(id, id)) {
            throw new ConflictException(
                    "No se puede eliminar el equipo: está asociado a uno o más partidos");
        }
        equipoRepository.delete(equipo);
    }

    private Equipo buscarEntidad(Long id) {
        return equipoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con id " + id));
    }
}
