package com.prode.service.interfaces;

import java.util.List;

import com.prode.dto.ranking.RankingItemResponse;

public interface IRankingService {

    // Tabla general de todos los jugadores (RF7.1).
    List<RankingItemResponse> global();

    // Tabla filtrada a los miembros de un grupo (RF8.4).
    List<RankingItemResponse> grupo(Long grupoId);
}
