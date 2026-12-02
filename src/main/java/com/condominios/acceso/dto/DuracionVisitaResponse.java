package com.condominios.acceso.dto;

import com.condominios.acceso.entity.DuracionVisita;

public record DuracionVisitaResponse(Long id, String nombre, int horas, boolean entradasIlimitadas, String descripcion) {

    public static DuracionVisitaResponse from(DuracionVisita d) {
        String descripcion = d.getHoras() + (d.getHoras() == 1 ? " hora" : " horas")
                + (d.isEntradasIlimitadas() ? ", entra y sale las veces que quiera" : ", una sola entrada");
        return new DuracionVisitaResponse(d.getId(), d.getNombre(), d.getHoras(), d.isEntradasIlimitadas(), descripcion);
    }
}
