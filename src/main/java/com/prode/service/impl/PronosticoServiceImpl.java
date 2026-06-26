package com.prode.service.impl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prode.common.FechaUtil;
import com.prode.common.ResultadoUtil;
import com.prode.common.enums.EstadoPartido;
import com.prode.common.exception.BadRequestException;
import com.prode.common.exception.ForbiddenException;
import com.prode.common.exception.NotFoundException;
import com.prode.common.exception.UnauthorizedException;
import com.prode.dto.pronostico.PartidoPronosticoView;
import com.prode.dto.pronostico.PronosticoAjenoResponse;
import com.prode.dto.pronostico.PronosticoRequest;
import com.prode.dto.pronostico.PronosticoResponse;
import com.prode.mapper.PronosticoMapper;
import com.prode.model.Partido;
import com.prode.model.Pronostico;
import com.prode.model.Usuario;
import com.prode.repository.PartidoRepository;
import com.prode.repository.PronosticoRepository;
import com.prode.repository.UsuarioRepository;
import com.prode.service.interfaces.IPronosticoService;

import lombok.RequiredArgsConstructor;

// Reglas clave: bloqueo de 30 min antes del inicio (con hora del servidor) y
// privacidad de los pronosticos ajenos hasta que cierra ese plazo.
@Service
@RequiredArgsConstructor
@Transactional
public class PronosticoServiceImpl implements IPronosticoService {

    private final PronosticoRepository pronosticoRepository;
    private final PartidoRepository partidoRepository;
    private final UsuarioRepository usuarioRepository;

    @Value("${app.prediccion.margen-bloqueo-minutos}")
    private long margenBloqueoMinutos;

    @Override
    public PronosticoResponse crearOActualizar(String emailUsuario, PronosticoRequest dto) {
        Usuario usuario = buscarUsuario(emailUsuario);
        Partido partido = partidoRepository.findById(dto.getPartidoId())
                .orElseThrow(() -> new NotFoundException("Partido no encontrado con id " + dto.getPartidoId()));

        if (partido.getEstado() != EstadoPartido.POR_JUGARSE) {
            throw new BadRequestException("El partido no admite pronósticos: no está POR_JUGARSE");
        }
        if (!estaAbiertoParaPronosticar(partido)) {
            throw new BadRequestException(
                    "Pronósticos cerrados: faltan menos de " + margenBloqueoMinutos + " minutos para el inicio");
        }

        // Un solo pronostico por usuario y partido: si ya existe, se modifica.
        Pronostico pronostico = pronosticoRepository
                .findByUsuarioIdAndPartidoId(usuario.getId(), partido.getId())
                .orElseGet(() -> Pronostico.builder().usuario(usuario).partido(partido).build());

        pronostico.setGolesLocalPred(dto.getGolesLocalPred());
        pronostico.setGolesVisitantePred(dto.getGolesVisitantePred());

        return PronosticoMapper.toResponse(pronosticoRepository.save(pronostico));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PronosticoResponse> listarPropios(String emailUsuario, String estado) {
        Usuario usuario = buscarUsuario(emailUsuario);
        List<Pronostico> pronosticos = (estado == null || estado.isBlank())
                ? pronosticoRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuario.getId())
                : pronosticoRepository.findByUsuarioIdAndPartido_EstadoOrderByFechaCreacionDesc(
                        usuario.getId(), parsearEstado(estado));
        return pronosticos.stream().map(PronosticoMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PronosticoAjenoResponse> listarDePartido(Long partidoId) {
        Partido partido = partidoRepository.findById(partidoId)
                .orElseThrow(() -> new NotFoundException("Partido no encontrado con id " + partidoId));

        // Privacidad: solo se ven los ajenos una vez vencido el bloqueo.
        if (estaAbiertoParaPronosticar(partido)) {
            throw new ForbiddenException(
                    "No podés ver los pronósticos de otros usuarios hasta que cierre el período de pronósticos");
        }

        return pronosticoRepository.findByPartidoId(partidoId).stream()
                .map(PronosticoMapper::toAjenoResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartidoPronosticoView> vistaParaPronosticar(String emailUsuario) {
        Usuario usuario = buscarUsuario(emailUsuario);

        Map<Long, Pronostico> misPronosticos = pronosticoRepository
                .findByUsuarioIdOrderByFechaCreacionDesc(usuario.getId()).stream()
                .collect(Collectors.toMap(p -> p.getPartido().getId(), Function.identity(), (a, b) -> a));

        return partidoRepository.findAllByOrderByFechaHoraInicioAsc().stream().map(partido -> {
            Pronostico mio = misPronosticos.get(partido.getId());
            boolean abierto = partido.getEstado() == EstadoPartido.POR_JUGARSE
                    && estaAbiertoParaPronosticar(partido);
            return PartidoPronosticoView.builder()
                    .partidoId(partido.getId())
                    .fechaNombre(partido.getFecha().getNombre())
                    .equipoLocal(partido.getEquipoLocal().getNombre())
                    .equipoVisitante(partido.getEquipoVisitante().getNombre())
                    .fechaHoraInicio(partido.getFechaHoraInicio())
                    .inicio(FechaUtil.formatear(partido.getFechaHoraInicio()))
                    .estadoPartido(partido.getEstado().getEtiqueta())
                    .resultado(ResultadoUtil.texto(partido))
                    .abierto(abierto)
                    .miGolesLocal(mio != null ? mio.getGolesLocalPred() : null)
                    .miGolesVisitante(mio != null ? mio.getGolesVisitantePred() : null)
                    .build();
        }).toList();
    }

    // Abierto si faltan mas de N minutos para el inicio, segun la hora del servidor.
    private boolean estaAbiertoParaPronosticar(Partido partido) {
        Instant limite = partido.getFechaHoraInicio().minus(margenBloqueoMinutos, ChronoUnit.MINUTES);
        return Instant.now().isBefore(limite);
    }

    private EstadoPartido parsearEstado(String estado) {
        try {
            return EstadoPartido.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Estado de partido inválido: " + estado);
        }
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Usuario no autenticado"));
    }
}
