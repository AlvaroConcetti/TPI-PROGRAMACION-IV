package com.prode.service.interfaces;

import java.util.List;

import com.prode.dto.grupo.GrupoRequest;
import com.prode.dto.grupo.GrupoResponse;
import com.prode.dto.ranking.RankingItemResponse;

public interface IGrupoService {

    // Crea un grupo y mete al creador adentro (RF8.1 / RF8.2).
    GrupoResponse crear(String emailUsuario, GrupoRequest dto);

    // Une al usuario a un grupo segun su codigo de invitacion (RF8.3).
    GrupoResponse unirse(String emailUsuario, String codigo);

    // Grupo actual del usuario, o null si no pertenece a ninguno.
    GrupoResponse miGrupo(String emailUsuario);

    // Saca al usuario de su grupo (y borra el grupo si queda vacío).
    void salir(String emailUsuario);

    // Tabla de posiciones del grupo del usuario (RF8.4).
    List<RankingItemResponse> rankingDeMiGrupo(String emailUsuario);
}
