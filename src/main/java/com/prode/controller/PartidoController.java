package com.prode.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.prode.common.BaseResponse;
import com.prode.dto.partido.CambiarEstadoRequest;
import com.prode.dto.partido.PartidoRequest;
import com.prode.dto.partido.PartidoResponse;
import com.prode.dto.partido.PartidoUpdateRequest;
import com.prode.dto.partido.ResultadoRequest;
import com.prode.service.interfaces.IPartidoService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/partidos")
@RequiredArgsConstructor
@Tag(name = "Partidos", description = "Gestión de partidos (RF4)")
public class PartidoController {

    private final IPartidoService partidoService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<PartidoResponse>> crear(@Valid @RequestBody PartidoRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.ok(partidoService.crear(dto), "Partido creado correctamente"));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<PartidoResponse>>> listar(
            @RequestParam(required = false) Long fechaId) {
        return ResponseEntity.ok(
                BaseResponse.ok(partidoService.listar(fechaId), "Partidos obtenidos correctamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<PartidoResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(
                BaseResponse.ok(partidoService.obtenerPorId(id), "Partido obtenido correctamente"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<PartidoResponse>> actualizar(
            @PathVariable Long id, @Valid @RequestBody PartidoUpdateRequest dto) {
        return ResponseEntity.ok(
                BaseResponse.ok(partidoService.actualizar(id, dto), "Partido actualizado correctamente"));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<PartidoResponse>> cambiarEstado(
            @PathVariable Long id, @Valid @RequestBody CambiarEstadoRequest dto) {
        return ResponseEntity.ok(
                BaseResponse.ok(partidoService.cambiarEstado(id, dto.getEstado()),
                        "Estado del partido actualizado correctamente"));
    }

    @PostMapping("/{id}/resultado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<PartidoResponse>> cargarResultado(
            @PathVariable Long id, @Valid @RequestBody ResultadoRequest dto) {
        return ResponseEntity.ok(
                BaseResponse.ok(partidoService.cargarResultado(id, dto),
                        "Resultado cargado y puntos calculados correctamente"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        partidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
