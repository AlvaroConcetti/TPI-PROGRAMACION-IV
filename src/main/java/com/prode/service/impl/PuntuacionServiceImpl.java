package com.prode.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prode.common.enums.Tendencia;
import com.prode.model.Partido;
import com.prode.model.Pronostico;
import com.prode.model.Usuario;
import com.prode.repository.PronosticoRepository;
import com.prode.repository.UsuarioRepository;
import com.prode.service.interfaces.IPuntuacionService;

import lombok.RequiredArgsConstructor;

// Motor de puntos: compara cada pronostico con el resultado real y actualiza
// los acumulados del usuario.
@Service
@RequiredArgsConstructor
@Transactional
public class PuntuacionServiceImpl implements IPuntuacionService {

    private static final int PUNTOS_EXACTO = 3;
    private static final int PUNTOS_PARCIAL = 1;
    private static final int PUNTOS_SIN_ACIERTO = 0;

    private final PronosticoRepository pronosticoRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    public void procesarPartido(Partido partido) {
        int golesLocalReal = partido.getGolesLocalReal();
        int golesVisitanteReal = partido.getGolesVisitanteReal();

        List<Pronostico> pronosticos = pronosticoRepository.findByPartidoId(partido.getId());
        for (Pronostico pronostico : pronosticos) {
            int puntos = calcularPuntos(
                    pronostico.getGolesLocalPred(), pronostico.getGolesVisitantePred(),
                    golesLocalReal, golesVisitanteReal);

            pronostico.setPuntosObtenidos(puntos);
            pronosticoRepository.save(pronostico);

            // Acumulados denormalizados que alimentan el ranking.
            Usuario usuario = pronostico.getUsuario();
            usuario.setPuntosTotales(usuario.getPuntosTotales() + puntos);
            if (puntos == PUNTOS_EXACTO) {
                usuario.setPlenosAcertados(usuario.getPlenosAcertados() + 1);
            }
            usuarioRepository.save(usuario);
        }
    }

    // 3 pts si acierta el marcador exacto; 1 pt si acierta la tendencia (mismo
    // ganador o empate) o el marcador espejado (ej. 3-1 vs 1-3); 0 si no acierta.
    @Override
    public int calcularPuntos(int golesLocalPred, int golesVisitantePred,
                              int golesLocalReal, int golesVisitanteReal) {

        if (golesLocalPred == golesLocalReal && golesVisitantePred == golesVisitanteReal) {
            return PUNTOS_EXACTO;
        }

        Tendencia tendenciaPred = Tendencia.desde(golesLocalPred, golesVisitantePred);
        Tendencia tendenciaReal = Tendencia.desde(golesLocalReal, golesVisitanteReal);
        if (tendenciaPred == tendenciaReal) {
            return PUNTOS_PARCIAL;
        }

        if (golesLocalPred == golesVisitanteReal && golesVisitantePred == golesLocalReal) {
            return PUNTOS_PARCIAL;
        }

        return PUNTOS_SIN_ACIERTO;
    }
}
