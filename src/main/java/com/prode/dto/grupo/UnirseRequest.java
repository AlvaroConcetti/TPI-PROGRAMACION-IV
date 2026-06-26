package com.prode.dto.grupo;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UnirseRequest {

    @NotBlank(message = "El código de invitación es requerido")
    private String codigo;
}
