package com.prode.dto.ranking;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RankingItemResponse {

    private int posicion;

    private String nombre;

    private String email;

    private int puntos;

    private int plenos;
}
