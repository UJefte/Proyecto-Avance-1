package com.condominios.acceso.dto;

import com.condominios.acceso.entity.Departamento;

public record DepartamentoResponse(Long id, String numero, String torre, String etiqueta,
                                   int capacidad, long ocupados, boolean lleno) {

    public static DepartamentoResponse from(Departamento d, long ocupados) {
        return new DepartamentoResponse(d.getId(), d.getNumero(), d.getTorre(), d.etiqueta(),
                d.capacidadReal(), ocupados, ocupados >= d.capacidadReal());
    }
}
