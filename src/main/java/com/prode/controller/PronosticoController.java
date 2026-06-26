package com.prode.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.prode.common.BaseResponse;
import com.prode.dto.pronostico.PronosticoAjenoResponse;
import com.prode.dto.pronostico.PronosticoRequest;
import com.prode.dto.pronostico.PronosticoResponse;
import com.prode.service.interfaces.IPronosticoService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pronosticos")
@RequiredArgsConstructor
@Tag(name = "Pronósticos", description = "Carga y consulta de pronósticos (RF5)")
public class PronosticoController {

    private final IPronosticoService pronosticoService;

    @PostMapping
    public ResponseEntity<BaseResponse<PronosticoResponse>> guardar(
            Authentication authentication, @Valid @RequestBody PronosticoRequest dto) {
        PronosticoResponse resp = pronosticoService.crearOActualizar(authentication.getName(), dto);
        return ResponseEntity.ok(BaseResponse.ok(resp, "Pronóstico guardado correctamente"));
    }

    @GetMapping("/mios")
    public ResponseEntity<BaseResponse<List<PronosticoResponse>>> listarPropios(
            Authentication authentication, @RequestParam(required = false) String estado) {
        List<PronosticoResponse> data = pronosticoService.listarPropios(authentication.getName(), estado);
        return ResponseEntity.ok(BaseResponse.ok(data, "Pronósticos obtenidos correctamente"));
    }   

    @GetMapping("/partido/{partidoId}")
    public ResponseEntity<BaseResponse<List<PronosticoAjenoResponse>>> verDePartido(
            @PathVariable Long partidoId) {
        List<PronosticoAjenoResponse> data = pronosticoService.listarDePartido(partidoId);
        return ResponseEntity.ok(BaseResponse.ok(data, "Pronósticos del partido obtenidos correctamente"));
    }
}
