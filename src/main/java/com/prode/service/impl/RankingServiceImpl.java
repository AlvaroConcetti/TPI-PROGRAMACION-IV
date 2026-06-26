package com.prode.service.impl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prode.common.enums.Rol;
import com.prode.dto.ranking.RankingItemResponse;
import com.prode.model.Usuario;
import com.prode.repository.PronosticoRepository;
import com.prode.repository.UsuarioRepository;
import com.prode.service.interfaces.IRankingService;

import lombok.RequiredArgsConstructor;

// Arma la tabla de posiciones ordenando por puntos y aplicando los desempates
// (mas plenos, y ante igualdad el pronostico mas antiguo) (RF7.2).
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RankingServiceImpl implements IRankingService {

    private final UsuarioRepository usuarioRepository;
    private final PronosticoRepository pronosticoRepository;

    @Override
    public List<RankingItemResponse> global() {
        return construir(usuarioRepository.findByRol(Rol.USER));
    }

    @Override
    public List<RankingItemResponse> grupo(Long grupoId) {
        return construir(usuarioRepository.findByGrupoId(grupoId));
    }

    private List<RankingItemResponse> construir(List<Usuario> usuarios) {
        Map<Long, Instant> primerPronostico = primerPronosticoPorUsuario();

        List<Usuario> ordenados = usuarios.stream()
                .sorted(Comparator
                        .comparingInt(Usuario::getPuntosTotales).reversed()
                        .thenComparing(Comparator.comparingInt(Usuario::getPlenosAcertados).reversed())
                        .thenComparing(u -> primerPronostico.getOrDefault(u.getId(), Instant.MAX)))
                .toList();

        List<RankingItemResponse> tabla = new ArrayList<>();
        int posicion = 1;
        for (Usuario u : ordenados) {
            tabla.add(RankingItemResponse.builder()
                    .posicion(posicion++)
                    .nombre(u.getNombre())
                    .email(u.getEmail())
                    .puntos(u.getPuntosTotales())
                    .plenos(u.getPlenosAcertados())
                    .build());
        }
        return tabla;
    }

    private Map<Long, Instant> primerPronosticoPorUsuario() {
        Map<Long, Instant> mapa = new HashMap<>();
        for (Object[] fila : pronosticoRepository.minFechaCreacionPorUsuario()) {
            mapa.put((Long) fila[0], (Instant) fila[1]);
        }
        return mapa;
    }
}
