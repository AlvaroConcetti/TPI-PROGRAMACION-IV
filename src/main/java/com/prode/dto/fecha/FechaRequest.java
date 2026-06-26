package com.prode.dto.fecha;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FechaRequest {

    @NotBlank(message = "El nombre de la fecha es requerido")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    private String nombre;
}
