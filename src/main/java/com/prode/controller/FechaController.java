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
import com.prode.dto.fecha.FechaRequest;
import com.prode.dto.fecha.FechaResponse;
import com.prode.service.interfaces.IFechaService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/fechas")
@RequiredArgsConstructor
@Tag(name = "Fechas", description = "Gestión de jornadas (RF3)")
public class FechaController {

    private final IFechaService fechaService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<FechaResponse>> crear(@Valid @RequestBody FechaRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.ok(fechaService.crear(dto), "Fecha creada correctamente"));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<FechaResponse>>> listar(
            @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(
                BaseResponse.ok(fechaService.listar(estado), "Fechas obtenidas correctamente"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<FechaResponse>> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(
                BaseResponse.ok(fechaService.obtenerPorId(id), "Fecha obtenida correctamente"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<FechaResponse>> actualizar(
            @PathVariable Long id, @Valid @RequestBody FechaRequest dto) {
        return ResponseEntity.ok(
                BaseResponse.ok(fechaService.actualizar(id, dto), "Fecha actualizada correctamente"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        fechaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
