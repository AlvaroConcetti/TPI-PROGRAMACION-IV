package com.prode.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.prode.common.BaseResponse;
import com.prode.dto.grupo.GrupoRequest;
import com.prode.dto.grupo.GrupoResponse;
import com.prode.dto.grupo.UnirseRequest;
import com.prode.dto.ranking.RankingItemResponse;
import com.prode.service.interfaces.IGrupoService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/grupos")
@RequiredArgsConstructor
@Tag(name = "Grupos", description = "Grupos privados / peñas (RF8)")
public class GrupoController {

    private final IGrupoService grupoService;

    @PostMapping
    public ResponseEntity<BaseResponse<GrupoResponse>> crear(
            Authentication authentication, @Valid @RequestBody GrupoRequest dto) {
        GrupoResponse grupo = grupoService.crear(authentication.getName(), dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.ok(grupo, "Grupo creado correctamente"));
    }

    @PostMapping("/unirse")
    public ResponseEntity<BaseResponse<GrupoResponse>> unirse(
            Authentication authentication, @Valid @RequestBody UnirseRequest dto) {
        GrupoResponse grupo = grupoService.unirse(authentication.getName(), dto.getCodigo());
        return ResponseEntity.ok(BaseResponse.ok(grupo, "Te uniste al grupo correctamente"));
    }

    @GetMapping("/mi-grupo")
    public ResponseEntity<BaseResponse<GrupoResponse>> miGrupo(Authentication authentication) {
        return ResponseEntity.ok(
                BaseResponse.ok(grupoService.miGrupo(authentication.getName()), "Mi grupo"));
    }

    @PostMapping("/salir")
    public ResponseEntity<BaseResponse<Object>> salir(Authentication authentication) {
        grupoService.salir(authentication.getName());
        return ResponseEntity.ok(BaseResponse.ok(null, "Saliste del grupo correctamente"));
    }

    @GetMapping("/ranking")
    public ResponseEntity<BaseResponse<List<RankingItemResponse>>> ranking(Authentication authentication) {
        List<RankingItemResponse> tabla = grupoService.rankingDeMiGrupo(authentication.getName());
        return ResponseEntity.ok(BaseResponse.ok(tabla, "Ranking del grupo obtenido"));
    }
}
