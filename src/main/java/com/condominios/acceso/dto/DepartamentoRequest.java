package com.condominios.acceso.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record DepartamentoRequest(
        @NotBlank String numero,
        String torre,
        /** Maximo de residentes (1 a 10). Si no se manda, 4. */
        @Min(1) @Max(10) Integer capacidad) {
}
