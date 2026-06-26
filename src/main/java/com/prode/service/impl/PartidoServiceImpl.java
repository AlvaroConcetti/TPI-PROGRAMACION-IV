package com.prode.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prode.common.enums.Desenlace;
import com.prode.common.enums.EstadoPartido;
import com.prode.common.enums.Tendencia;
import com.prode.common.exception.BadRequestException;
import com.prode.common.exception.ConflictException;
import com.prode.common.exception.NotFoundException;
import com.prode.dto.partido.PartidoRequest;
import com.prode.dto.partido.PartidoResponse;
import com.prode.dto.partido.PartidoUpdateRequest;
import com.prode.dto.partido.ResultadoRequest;
import com.prode.mapper.PartidoMapper;
import com.prode.model.Equipo;
import com.prode.model.Fecha;
import com.prode.model.Partido;
import com.prode.repository.EquipoRepository;
import com.prode.repository.FechaRepository;
import com.prode.repository.PartidoRepository;
import com.prode.repository.PronosticoRepository;
import com.prode.service.interfaces.IFechaService;
import com.prode.service.interfaces.IPartidoService;
import com.prode.service.interfaces.IPuntuacionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PartidoServiceImpl implements IPartidoService {

    // Avances de estado permitidos a mano. Finalizar no esta aca: pasa al
    // cargar el resultado.
    private static final Map<EstadoPartido, EstadoPartido> TRANSICIONES = Map.of(
            EstadoPartido.POR_JUGARSE, EstadoPartido.EN_JUEGO,
            EstadoPartido.EN_JUEGO, EstadoPartido.TIEMPO_EXTRA,
            EstadoPartido.TIEMPO_EXTRA, EstadoPartido.PENALES);

    // Estados en vivo en los que se puede cargar el resultado.
    private static final Set<EstadoPartido> ESTADOS_CARGA_RESULTADO = Set.of(
            EstadoPartido.EN_JUEGO, EstadoPartido.TIEMPO_EXTRA, EstadoPartido.PENALES);

    private final PartidoRepository partidoRepository;
    private final FechaRepository fechaRepository;
    private final EquipoRepository equipoRepository;
    private final PronosticoRepository pronosticoRepository;
    private final IFechaService fechaService;
    private final IPuntuacionService puntuacionService;

    @Override
    public PartidoResponse crear(PartidoRequest dto) {
        Fecha fecha = buscarFecha(dto.getFechaId());
        validarEquiposDistintos(dto.getEquipoLocalId(), dto.getEquipoVisitanteId());
        Equipo local = buscarEquipo(dto.getEquipoLocalId(), "local");
        Equipo visitante = buscarEquipo(dto.getEquipoVisitanteId(), "visitante");

        Partido guardado = partidoRepository.save(PartidoMapper.toEntity(dto, fecha, local, visitante));
        fechaService.recalcularEstado(fecha.getId());
        return PartidoMapper.toResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartidoResponse> listar(Long fechaId) {
        List<Partido> partidos = (fechaId == null)
                ? partidoRepository.findAllByOrderByFechaHoraInicioAsc()
                : partidoRepository.findByFechaIdOrderByFechaHoraInicioAsc(fechaId);
        return partidos.stream().map(PartidoMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PartidoResponse obtenerPorId(Long id) {
        return PartidoMapper.toResponse(buscarEntidad(id));
    }

    @Override
    public PartidoResponse actualizar(Long id, PartidoUpdateRequest dto) {
        Partido partido = buscarEntidad(id);
        if (partido.getEstado() != EstadoPartido.POR_JUGARSE) {
            throw new ConflictException("Solo se puede modificar un partido en estado POR_JUGARSE");
        }

        Long localId = dto.getEquipoLocalId() != null
                ? dto.getEquipoLocalId() : partido.getEquipoLocal().getId();
        Long visitanteId = dto.getEquipoVisitanteId() != null
                ? dto.getEquipoVisitanteId() : partido.getEquipoVisitante().getId();
        validarEquiposDistintos(localId, visitanteId);

        Long fechaAnteriorId = partido.getFecha().getId();
        if (dto.getFechaId() != null) {
            partido.setFecha(buscarFecha(dto.getFechaId()));
        }
        if (dto.getEquipoLocalId() != null) {
            partido.setEquipoLocal(buscarEquipo(dto.getEquipoLocalId(), "local"));
        }
        if (dto.getEquipoVisitanteId() != null) {
            partido.setEquipoVisitante(buscarEquipo(dto.getEquipoVisitanteId(), "visitante"));
        }
        if (dto.getFechaHoraInicio() != null) {
            partido.setFechaHoraInicio(dto.getFechaHoraInicio());
        }

        Partido guardado = partidoRepository.save(partido);

        if (!fechaAnteriorId.equals(guardado.getFecha().getId())) {
            fechaService.recalcularEstado(fechaAnteriorId);
            fechaService.recalcularEstado(guardado.getFecha().getId());
        }
        return PartidoMapper.toResponse(guardado);
    }

    @Override
    public PartidoResponse cambiarEstado(Long id, String estado) {
        Partido partido = buscarEntidad(id);
        EstadoPartido nuevo = parsearEstado(estado);

        if (nuevo == EstadoPartido.FINALIZADO) {
            throw new BadRequestException(
                    "Un partido se finaliza al cargar su resultado, no manualmente");
        }
        EstadoPartido actual = partido.getEstado();
        if (TRANSICIONES.get(actual) != nuevo) {
            throw new ConflictException(
                    "Transición de estado no permitida: " + actual + " → " + nuevo);
        }

        partido.setEstado(nuevo);
        Partido guardado = partidoRepository.save(partido);

        fechaService.recalcularEstado(partido.getFecha().getId());
        return PartidoMapper.toResponse(guardado);
    }

    @Override
    public void eliminar(Long id) {
        Partido partido = buscarEntidad(id);
        if (partido.getEstado() != EstadoPartido.POR_JUGARSE) {
            throw new ConflictException("Solo se puede eliminar un partido en estado POR_JUGARSE");
        }
        if (pronosticoRepository.existsByPartidoId(id)) {
            throw new ConflictException("No se puede eliminar el partido: tiene pronósticos registrados");
        }
        Long fechaId = partido.getFecha().getId();
        partidoRepository.delete(partido);
        fechaService.recalcularEstado(fechaId);
    }

    @Override
    public PartidoResponse cargarResultado(Long id, ResultadoRequest dto) {
        Partido partido = buscarEntidad(id);
        if (!ESTADOS_CARGA_RESULTADO.contains(partido.getEstado())) {
            throw new BadRequestException(
                    "Solo se puede cargar el resultado de un partido En juego, Tiempo Extra o Penales");
        }

        // Marcador de los 90': es el unico que puntua el Prode.
        partido.setGolesLocalReal(dto.getGolesLocalReal());
        partido.setGolesVisitanteReal(dto.getGolesVisitanteReal());
        partido.setResultadoReal(Tendencia.desde(dto.getGolesLocalReal(), dto.getGolesVisitanteReal()));

        // Si se definio en TE o penales, guardamos el desempate (solo informativo).
        Desenlace desenlace = switch (partido.getEstado()) {
            case TIEMPO_EXTRA -> Desenlace.TIEMPO_EXTRA;
            case PENALES -> Desenlace.PENALES;
            default -> Desenlace.NORMAL;
        };
        partido.setDesenlace(desenlace);
        if (desenlace != Desenlace.NORMAL) {
            partido.setGolesLocalDesempate(dto.getGolesLocalDesempate());
            partido.setGolesVisitanteDesempate(dto.getGolesVisitanteDesempate());
        }

        // Finalizar dispara el reparto de puntos y recalcula la fecha.
        partido.setEstado(EstadoPartido.FINALIZADO);
        Partido guardado = partidoRepository.save(partido);

        puntuacionService.procesarPartido(guardado);
        fechaService.recalcularEstado(guardado.getFecha().getId());

        return PartidoMapper.toResponse(guardado);
    }

    private void validarEquiposDistintos(Long localId, Long visitanteId) {
        if (localId.equals(visitanteId)) {
            throw new BadRequestException("El equipo local y el visitante deben ser distintos");
        }
    }

    private EstadoPartido parsearEstado(String estado) {
        try {
            return EstadoPartido.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Estado de partido inválido: " + estado);
        }
    }

    private Fecha buscarFecha(Long id) {
        return fechaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Fecha no encontrada con id " + id));
    }

    private Equipo buscarEquipo(Long id, String rol) {
        return equipoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Equipo " + rol + " no encontrado con id " + id));
    }

    private Partido buscarEntidad(Long id) {
        return partidoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Partido no encontrado con id " + id));
    }
}
