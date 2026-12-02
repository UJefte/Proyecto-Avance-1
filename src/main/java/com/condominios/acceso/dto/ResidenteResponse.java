package com.condominios.acceso.dto;

import com.condominios.acceso.entity.Residente;

public record ResidenteResponse(Long id, String nombre, String correo, Long departamentoId, String departamento) {

    public static ResidenteResponse from(Residente r) {
        String etiqueta = r.getDepartamento().etiqueta();
        return new ResidenteResponse(r.getId(), r.getNombre(), r.getCorreo(), r.getDepartamento().getId(), etiqueta);
    }
}
