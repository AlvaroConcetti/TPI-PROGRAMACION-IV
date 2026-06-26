package com.prode.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.prode.common.BaseResponse;
import com.prode.dto.equipo.EquipoRequest;
import com.prode.dto.equipo.EquipoResponse;
import com.prode.service.interfaces.IEquipoService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/equipos")
@RequiredArgsConstructor
@Tag(name = "Equipos", description = "Gestión de equipos (RF2)")
public class EquipoController {

    private final IEquipoService equipoService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<EquipoResponse>> crear(@Valid @RequestBody EquipoRequest dto) {
        EquipoResponse creado = equipoService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.ok(creado, "Equipo creado correctamente"));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<EquipoResponse>>> listar(
            @RequestParam(required = false) String nombre) {
        List<EquipoResponse> equipos = equipoService.listar(nombre);
        return ResponseEntity.ok(BaseResponse.ok(equipos, "Equipos obtenidos correctamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<EquipoResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(
                BaseResponse.ok(equipoService.obtenerPorId(id), "Equipo obtenido correctamente"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<EquipoResponse>> actualizar(
            @PathVariable Long id, @Valid @RequestBody EquipoRequest dto) {
        return ResponseEntity.ok(
                BaseResponse.ok(equipoService.actualizar(id, dto), "Equipo actualizado correctamente"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        equipoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
